package com.gabriel.habittracker.data

import com.gabriel.habittracker.domain.Day
import com.gabriel.habittracker.domain.Streak
import com.gabriel.habittracker.domain.appDate
import com.gabriel.habittracker.domain.dayOf
import com.gabriel.habittracker.domain.isDone
import com.gabriel.habittracker.domain.monthPercent
import com.gabriel.habittracker.domain.streak
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class HabitStats(val streak: Streak, val monthPercent: Int?)

/**
 * Porta única de leitura e escrita para o app (P2) e os widgets (P3).
 * `afterWrite` roda depois de cada gravação bem-sucedida; o P3 passa `{ updateAll(context) }` (spec 6).
 * Use uma instância por processo (container manual), senão o Mutex não serializa nada.
 */
class HabitRepository(
    private val dao: HabitDao,
    private val clock: () -> Clock = { Clock.systemDefaultZone() },
    private val afterWrite: suspend () -> Unit = {},
) {
    // ponytail: Mutex só serializa dentro do processo; trocar por transação Room se surgir outro processo
    private val mutex = Mutex()

    fun today(): LocalDate = appDate(LocalDateTime.now(clock()))

    suspend fun habits(): List<Habit> = dao.habits()

    suspend fun day(): Day {
        val date = today()
        return dayOf(date, dao.habits(), dao.entriesOn(date), dao.dayOffsOn(date))
    }

    suspend fun stats(habitId: Long): HabitStats? {
        val habit = dao.habit(habitId) ?: return null
        val date = today()
        val done = dao.entriesOf(habitId).filter { habit.isDone(it.amount) }.map { it.date }.toSet()
        val off = dao.dayOffsOf(habitId).map { it.date }.toSet()
        return HabitStats(
            streak(habit, done, off, date),
            monthPercent(habit, done, off, YearMonth.from(date), date),
        )
    }

    /** Cria no fim da lista, com `createdOn` = hoje do app. Devolve o id. */
    suspend fun create(habit: Habit): Long = write {
        dao.insert(habit.copy(id = 0, createdOn = today(), position = dao.nextPosition()))
    }

    suspend fun update(habit: Habit): Unit = write {
        val stored = requireHabit(habit.id)
        dao.update(habit.copy(createdOn = stored.createdOn))
    }

    suspend fun delete(habit: Habit): Unit = write {
        requireHabit(habit.id)
        dao.delete(habit)
    }

    /** Sim/não: marca se pendente, desmarca se feito (app e toque nos widgets 3a/3b/3c). */
    suspend fun toggleDone(habitId: Long): Unit =
        setAmount(habitId, HabitType.SIM_NAO) { if (it > 0) 0 else 1 }

    suspend fun increment(habitId: Long): Unit = setAmount(habitId, HabitType.CONTAGEM) { it + 1 }

    suspend fun decrement(habitId: Long): Unit =
        setAmount(habitId, HabitType.CONTAGEM) { maxOf(0, it - 1) }

    suspend fun reset(habitId: Long): Unit = setAmount(habitId, HabitType.CONTAGEM) { 0 }

    /** "Folga hoje" (spec 3.4): liga ou desliga a folga no dia do app. */
    suspend fun toggleDayOff(habitId: Long): Unit = write {
        requireHabit(habitId)
        val date = today()
        if (dao.deleteDayOff(habitId, date) == 0) dao.insertDayOff(DayOff(habitId, date))
    }

    private suspend fun setAmount(habitId: Long, type: HabitType, next: (Int) -> Int): Unit = write {
        val habit = requireHabit(habitId)
        require(habit.type == type) { "operação de $type em hábito ${habit.type}" }
        val date = today()
        val amount = next(dao.amount(habitId, date) ?: 0)
        if (amount == 0) dao.deleteEntry(habitId, date) else dao.upsert(Entry(habitId, date, amount))
    }

    private suspend fun requireHabit(habitId: Long): Habit =
        requireNotNull(dao.habit(habitId)) { "hábito $habitId não existe" }

    private suspend fun <T> write(block: suspend () -> T): T {
        val result = mutex.withLock { block() }
        afterWrite()
        return result
    }
}

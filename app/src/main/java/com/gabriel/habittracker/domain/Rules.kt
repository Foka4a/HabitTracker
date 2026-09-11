package com.gabriel.habittracker.domain

import com.gabriel.habittracker.data.Habit
import com.gabriel.habittracker.data.HabitType
import java.time.LocalDate
import java.time.LocalDateTime

/** Spec 3.5: o dia do app vira às 04:00; até 03:59 conta para o dia anterior. */
fun appDate(now: LocalDateTime): LocalDate = now.minusHours(4).toLocalDate()

/** Agendado = dia da semana escolhido, a partir do dia de criação. */
fun Habit.isScheduled(date: LocalDate): Boolean =
    date.dayOfWeek in days && !date.isBefore(createdOn)

/** Spec 3.1: sim/não = registrado; contagem = quantidade >= alvo. */
fun Habit.isDone(amount: Int): Boolean = when (type) {
    HabitType.SIM_NAO -> amount >= 1
    HabitType.CONTAGEM -> amount >= target
}

data class Streak(val current: Int, val best: Int)

/**
 * Spec 3.3/3.4. Percorre da criação até hoje. Dia não agendado e folga são ignorados;
 * dia agendado não cumprido zera a sequência, exceto hoje (pendente não quebra).
 * `best` é o recorde, calculado do histórico.
 */
fun streak(habit: Habit, done: Set<LocalDate>, off: Set<LocalDate>, today: LocalDate): Streak {
    // ponytail: O(dias desde a criação), ~365 passos por ano; otimizar só se medir lentidão
    var current = 0
    var best = 0
    var day = habit.createdOn
    while (!day.isAfter(today)) {
        if (habit.isScheduled(day) && day !in off) {
            when {
                day in done -> { current++; best = maxOf(best, current) }
                day != today -> current = 0
            }
        }
        day = day.plusDays(1)
    }
    return Streak(current, best)
}

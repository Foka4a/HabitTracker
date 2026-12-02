package com.gabriel.habittracker.domain

import com.gabriel.habittracker.d
import com.gabriel.habittracker.data.DayOff
import com.gabriel.habittracker.data.Entry
import com.gabriel.habittracker.data.HabitType
import com.gabriel.habittracker.testHabit
import java.time.DayOfWeek
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DayTest {
    private val today = d("2026-09-11") // sexta
    private fun entry(id: Long, amount: Int = 1) = Entry(id, today, amount)

    @Test fun `dia so inclui agendados sem folga e ja criados`() {
        val habits = listOf(
            testHabit(id = 1),
            testHabit(id = 2, days = setOf(DayOfWeek.THURSDAY)), // não agendado hoje
            testHabit(id = 3),                                   // de folga hoje
            testHabit(id = 4, createdOn = d("2026-09-12")),      // criado depois
        )
        val day = dayOf(today, habits, emptyList(), listOf(DayOff(3, today)))
        assertEquals(listOf(1L), day.due.map { it.id })
    }

    @Test fun `registros de outras datas nao entram`() {
        val day = dayOf(today, listOf(testHabit(id = 1)), listOf(Entry(1, d("2026-09-10"), 1)), emptyList())
        assertFalse(day.isDone(day.due.single()))
    }

    @Test fun `progresso 3 de 5`() {
        val habits = (1L..5L).map { testHabit(id = it) }
        val day = dayOf(today, habits, listOf(entry(1), entry(2), entry(3)), emptyList())
        assertEquals(DayProgress(3, 5), dayProgress(day))
        assertEquals("3 de 5", dayProgress(day).label)
    }

    @Test fun `contagem 7 de 8 pendente e 8 de 8 feita`() {
        val a = testHabit(id = 1, type = HabitType.CONTAGEM, target = 8)
        val b = testHabit(id = 2, type = HabitType.CONTAGEM, target = 8)
        val day = dayOf(today, listOf(a, b), listOf(entry(1, 7), entry(2, 8)), emptyList())
        assertFalse(day.isDone(a))
        assertTrue(day.isDone(b))
        assertEquals("1 de 2", dayProgress(day).label)
        assertEquals(listOf(1L), nextQueue(day).map { it.id })
    }

    @Test fun `fila com horario primeiro incluindo atrasados depois sem horario na ordem da lista`() {
        val habits = listOf(
            testHabit(id = 1, time = LocalTime.of(8, 0), position = 0),  // feito
            testHabit(id = 2, time = LocalTime.of(22, 0), position = 1),
            testHabit(id = 3, time = LocalTime.of(7, 0), position = 2),  // atrasado: continua na fila
            testHabit(id = 4, position = 3),
            testHabit(id = 5, position = 4),
            testHabit(id = 6, position = -1),
        )
        val day = dayOf(today, habits, listOf(entry(1)), emptyList())
        assertEquals(listOf(3L, 2L, 6L, 4L, 5L), nextQueue(day).map { it.id })
    }

    @Test fun `fila ordena pelo dia do app, 01h vem depois de 23h`() {
        val habits = listOf(
            testHabit(id = 1, time = LocalTime.of(8, 0)),
            testHabit(id = 2, time = LocalTime.of(23, 0)),
            testHabit(id = 3, time = LocalTime.of(1, 0)),
        )
        val day = dayOf(today, habits, emptyList(), emptyList())
        assertEquals(listOf(1L, 2L, 3L), nextQueue(day).map { it.id })
    }

    @Test fun `tudo feito fila vazia e dia fechado`() {
        val habits = listOf(testHabit(id = 1), testHabit(id = 2))
        val day = dayOf(today, habits, listOf(entry(1), entry(2)), emptyList())
        assertTrue(nextQueue(day).isEmpty())
        assertEquals("2 de 2", dayProgress(day).label)
    }

    @Test fun `sem habitos no dia fila vazia e 0 de 0`() {
        val day = dayOf(today, emptyList(), emptyList(), emptyList())
        assertTrue(nextQueue(day).isEmpty())
        assertEquals("0 de 0", dayProgress(day).label)
    }
}

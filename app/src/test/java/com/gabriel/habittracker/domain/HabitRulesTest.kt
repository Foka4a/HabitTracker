package com.gabriel.habittracker.domain

import com.gabriel.habittracker.MON_WED_FRI
import com.gabriel.habittracker.d
import com.gabriel.habittracker.data.HabitType
import com.gabriel.habittracker.testHabit
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitRulesTest {
    private val water = testHabit(type = HabitType.CONTAGEM, target = 8)

    @Test fun `sim nao cumpre com 1 registro`() {
        assertFalse(testHabit().isDone(0))
        assertTrue(testHabit().isDone(1))
    }

    @Test fun `contagem 7 de 8 nao cumpre`() = assertFalse(water.isDone(7))

    @Test fun `contagem 8 de 8 cumpre`() = assertTrue(water.isDone(8))

    @Test fun `contagem acima do alvo continua cumprida`() = assertTrue(water.isDone(9))

    @Test fun `agendado so nos dias escolhidos`() {
        val h = testHabit(days = MON_WED_FRI)
        assertTrue(h.isScheduled(d("2026-09-11")))  // sexta
        assertFalse(h.isScheduled(d("2026-09-10"))) // quinta
    }

    @Test fun `dia anterior a criacao nao e agendado`() {
        val h = testHabit(days = MON_WED_FRI, createdOn = d("2026-09-10"))
        assertFalse(h.isScheduled(d("2026-09-09"))) // quarta, antes da criação
        assertTrue(h.isScheduled(d("2026-09-11")))
    }

    @Test fun `lembrete sem horario e rejeitado`() {
        assertThrows(IllegalArgumentException::class.java) {
            testHabit().copy(reminderMinutesBefore = 10)
        }
    }

    @Test fun `lembrete com horario e aceito`() {
        val h = testHabit(time = LocalTime.of(22, 0)).copy(reminderMinutesBefore = 10)
        assertEquals(10, h.reminderMinutesBefore)
    }

    @Test fun `alvo zero e rejeitado`() {
        assertThrows(IllegalArgumentException::class.java) {
            testHabit(type = HabitType.CONTAGEM, target = 0)
        }
    }

    @Test fun `nome em branco e rejeitado`() {
        assertThrows(IllegalArgumentException::class.java) { testHabit(name = " ") }
    }

    @Test fun `habito sem dias e rejeitado`() {
        assertThrows(IllegalArgumentException::class.java) { testHabit(days = emptySet()) }
    }
}

package com.gabriel.habittracker.domain

import com.gabriel.habittracker.MON_WED_FRI
import com.gabriel.habittracker.d
import com.gabriel.habittracker.testHabit
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    private val daily = testHabit(createdOn = d("2026-09-01"))
    private val today = d("2026-09-11") // sexta
    private fun dates(vararg s: String): Set<LocalDate> = s.map(::d).toSet()

    @Test fun `sem registros sequencia e recorde zero`() =
        assertEquals(Streak(0, 0), streak(daily, emptySet(), emptySet(), today))

    @Test fun `hoje pendente nao quebra`() = assertEquals(
        Streak(3, 3),
        streak(daily, dates("2026-09-08", "2026-09-09", "2026-09-10"), emptySet(), today),
    )

    @Test fun `hoje cumprido soma`() = assertEquals(
        Streak(4, 4),
        streak(daily, dates("2026-09-08", "2026-09-09", "2026-09-10", "2026-09-11"), emptySet(), today),
    )

    @Test fun `ontem agendado nao cumprido quebra mesmo com hoje pendente`() = assertEquals(
        Streak(0, 2),
        streak(daily, dates("2026-09-08", "2026-09-09"), emptySet(), today),
    )

    @Test fun `dia agendado nao cumprido no meio quebra`() = assertEquals(
        Streak(1, 2),
        streak(daily, dates("2026-09-07", "2026-09-08", "2026-09-10"), emptySet(), today),
    )

    @Test fun `folga no meio nao quebra nem soma`() = assertEquals(
        Streak(3, 3),
        streak(daily, dates("2026-09-07", "2026-09-08", "2026-09-10"), dates("2026-09-09"), today),
    )

    @Test fun `dias nao agendados sao ignorados`() {
        val h = testHabit(days = MON_WED_FRI, createdOn = d("2026-09-01"))
        val done = dates("2026-09-02", "2026-09-04", "2026-09-07", "2026-09-09") // qua, sex, seg, qua
        assertEquals(Streak(4, 4), streak(h, done, emptySet(), d("2026-09-10"))) // hoje = quinta, não agendado
    }

    @Test fun `recorde guarda a maior sequencia antiga`() {
        val done = dates("2026-09-01", "2026-09-02", "2026-09-03", "2026-09-04", "2026-09-05", "2026-09-07", "2026-09-08")
        assertEquals(Streak(2, 5), streak(daily, done, emptySet(), d("2026-09-09"))) // 06 perdido
    }

    @Test fun `dias antes da criacao nao quebram`() {
        val h = testHabit(createdOn = d("2026-09-09"))
        assertEquals(Streak(2, 2), streak(h, dates("2026-09-09", "2026-09-10"), emptySet(), today))
    }
}

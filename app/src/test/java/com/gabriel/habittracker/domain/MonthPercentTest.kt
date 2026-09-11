package com.gabriel.habittracker.domain

import com.gabriel.habittracker.MON_WED_FRI
import com.gabriel.habittracker.d
import com.gabriel.habittracker.testHabit
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthPercentTest {
    private val sep = YearMonth.of(2026, 9)
    private val mwf = testHabit(days = MON_WED_FRI, createdOn = d("2026-09-01"))
    private val today = d("2026-09-11") // sexta, agendada
    private fun dates(vararg s: String): Set<LocalDate> = s.map(::d).toSet()

    // Agendados até ontem: 02 qua, 04 sex, 07 seg, 09 qua (ter/qui/sáb/dom não contam)
    @Test fun `3 de 4 agendados com hoje pendente fora da conta`() = assertEquals(
        75, monthPercent(mwf, dates("2026-09-02", "2026-09-04", "2026-09-07"), emptySet(), sep, today),
    )

    @Test fun `hoje cumprido entra na conta`() = assertEquals(
        80, monthPercent(mwf, dates("2026-09-02", "2026-09-04", "2026-09-07", "2026-09-11"), emptySet(), sep, today),
    )

    @Test fun `folga sai do denominador`() = assertEquals(
        100, monthPercent(mwf, dates("2026-09-02", "2026-09-04", "2026-09-07"), dates("2026-09-09"), sep, today),
    )

    @Test fun `mes passado inteiro arredonda para baixo`() {
        val h = testHabit(createdOn = d("2026-08-01"))
        val done = (1..15).map { LocalDate.of(2026, 8, it) }.toSet()
        assertEquals(48, monthPercent(h, done, emptySet(), YearMonth.of(2026, 8), today)) // 15/31
    }

    @Test fun `sem dia agendado no periodo devolve null`() {
        val h = testHabit(days = MON_WED_FRI, createdOn = today) // só hoje, e pendente
        assertNull(monthPercent(h, emptySet(), emptySet(), sep, today))
    }

    @Test fun `mes anterior a criacao devolve null`() =
        assertNull(monthPercent(mwf, emptySet(), emptySet(), YearMonth.of(2026, 8), today))
}

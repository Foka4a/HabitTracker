package com.gabriel.habittracker.domain

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class AppDayTest {
    private fun at(s: String) = LocalDateTime.parse(s)
    private fun d(s: String) = LocalDate.parse(s)

    @Test fun `03h59 conta para o dia anterior`() =
        assertEquals(d("2026-09-10"), appDate(at("2026-09-11T03:59")))

    @Test fun `04h00 ja e o novo dia`() =
        assertEquals(d("2026-09-11"), appDate(at("2026-09-11T04:00")))

    @Test fun `00h30 conta para o dia anterior`() =
        assertEquals(d("2026-09-10"), appDate(at("2026-09-11T00:30")))

    @Test fun `23h59 e o proprio dia`() =
        assertEquals(d("2026-09-11"), appDate(at("2026-09-11T23:59")))

    @Test fun `madrugada de ano novo conta para 31 de dezembro`() =
        assertEquals(d("2026-12-31"), appDate(at("2027-01-01T03:00")))
}

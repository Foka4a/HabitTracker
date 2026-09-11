package com.gabriel.habittracker.domain

import java.time.LocalDate
import java.time.LocalDateTime

/** Spec 3.5: o dia do app vira às 04:00; até 03:59 conta para o dia anterior. */
fun appDate(now: LocalDateTime): LocalDate = now.minusHours(4).toLocalDate()

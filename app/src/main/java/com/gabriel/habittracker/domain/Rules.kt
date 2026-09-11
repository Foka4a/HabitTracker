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

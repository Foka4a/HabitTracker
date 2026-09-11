package com.gabriel.habittracker.domain

import com.gabriel.habittracker.data.Habit
import com.gabriel.habittracker.data.HabitType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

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

/**
 * Spec 3.4: cumpridos ÷ agendados no mês, sem contar folgas.
 * Período: de max(dia 1, criação) até min(fim do mês, hoje). Hoje só entra se já cumprido.
 */
fun monthPercent(
    habit: Habit, done: Set<LocalDate>, off: Set<LocalDate>, month: YearMonth, today: LocalDate,
): Int? {
    var scheduled = 0
    var hits = 0
    var day = maxOf(month.atDay(1), habit.createdOn)
    val end = minOf(month.atEndOfMonth(), today)
    while (!day.isAfter(end)) {
        if (habit.isScheduled(day) && day !in off && (day != today || day in done)) {
            scheduled++
            if (day in done) hits++
        }
        day = day.plusDays(1)
    }
    return if (scheduled == 0) null else hits * 100 / scheduled
}

package com.gabriel.habittracker

import com.gabriel.habittracker.data.Habit
import com.gabriel.habittracker.data.HabitType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

fun d(s: String): LocalDate = LocalDate.parse(s)

val EVERY_DAY: Set<DayOfWeek> = DayOfWeek.entries.toSet()
val MON_WED_FRI: Set<DayOfWeek> = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)

fun testHabit(
    id: Long = 1,
    days: Set<DayOfWeek> = EVERY_DAY,
    createdOn: LocalDate = d("2026-09-01"),
    time: LocalTime? = null,
    type: HabitType = HabitType.SIM_NAO,
    target: Int = 1,
    position: Int = 0,
    name: String = "Habito $id",
) = Habit(
    id = id, name = name, days = days, createdOn = createdOn, time = time,
    type = type, target = target, position = position,
)

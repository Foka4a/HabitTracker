package com.gabriel.habittracker.data

import androidx.room.TypeConverter
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class Converters {
    @TypeConverter fun dateToEpochDay(date: LocalDate): Long = date.toEpochDay()
    @TypeConverter fun epochDayToDate(value: Long): LocalDate = LocalDate.ofEpochDay(value)

    @TypeConverter fun timeToSeconds(time: LocalTime?): Int? = time?.toSecondOfDay()
    @TypeConverter fun secondsToTime(value: Int?): LocalTime? = value?.let { LocalTime.ofSecondOfDay(it.toLong()) }

    /** Segunda = bit 0 … domingo = bit 6. */
    @TypeConverter fun daysToMask(days: Set<DayOfWeek>): Int =
        days.fold(0) { mask, day -> mask or (1 shl (day.value - 1)) }

    @TypeConverter fun maskToDays(mask: Int): Set<DayOfWeek> =
        DayOfWeek.entries.filter { mask and (1 shl (it.value - 1)) != 0 }.toSet()
}

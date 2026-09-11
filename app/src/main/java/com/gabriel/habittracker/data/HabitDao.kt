package com.gabriel.habittracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import java.time.LocalDate

@Dao
interface HabitDao {
    @Query("SELECT * FROM habit ORDER BY position, id")
    suspend fun habits(): List<Habit>

    @Query("SELECT * FROM habit WHERE id = :id")
    suspend fun habit(id: Long): Habit?

    @Query("SELECT COALESCE(MAX(position) + 1, 0) FROM habit")
    suspend fun nextPosition(): Int

    @Insert
    suspend fun insert(habit: Habit): Long

    @Update
    suspend fun update(habit: Habit)

    @Delete
    suspend fun delete(habit: Habit)

    @Query("SELECT * FROM entry WHERE date = :date")
    suspend fun entriesOn(date: LocalDate): List<Entry>

    @Query("SELECT * FROM entry WHERE habitId = :habitId")
    suspend fun entriesOf(habitId: Long): List<Entry>

    @Query("SELECT amount FROM entry WHERE habitId = :habitId AND date = :date")
    suspend fun amount(habitId: Long, date: LocalDate): Int?

    @Upsert
    suspend fun upsert(entry: Entry)

    @Query("DELETE FROM entry WHERE habitId = :habitId AND date = :date")
    suspend fun deleteEntry(habitId: Long, date: LocalDate)

    @Query("SELECT * FROM day_off WHERE date = :date")
    suspend fun dayOffsOn(date: LocalDate): List<DayOff>

    @Query("SELECT * FROM day_off WHERE habitId = :habitId")
    suspend fun dayOffsOf(habitId: Long): List<DayOff>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDayOff(dayOff: DayOff)

    @Query("DELETE FROM day_off WHERE habitId = :habitId AND date = :date")
    suspend fun deleteDayOff(habitId: Long, date: LocalDate): Int
}

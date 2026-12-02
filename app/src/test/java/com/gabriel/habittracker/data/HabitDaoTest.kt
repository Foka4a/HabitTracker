package com.gabriel.habittracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.gabriel.habittracker.MON_WED_FRI
import com.gabriel.habittracker.d
import com.gabriel.habittracker.testHabit
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HabitDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: HabitDao
    private val day = d("2026-09-11")

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java,
        ).build()
        dao = db.habitDao()
    }

    @After fun tearDown() = db.close()

    @Test fun `habito ida e volta preserva dias horario tipo e lembrete`() = runTest {
        val h = testHabit(
            id = 0, days = MON_WED_FRI, time = LocalTime.of(22, 0),
            type = HabitType.CONTAGEM, target = 8,
        ).copy(goalText = "5 km", reminderMinutesBefore = 10)
        val id = dao.insert(h)
        assertEquals(h.copy(id = id), dao.habit(id))
    }

    @Test fun `upsert substitui a quantidade do dia`() = runTest {
        val id = dao.insert(testHabit(id = 0))
        dao.upsert(Entry(id, day, 1))
        dao.upsert(Entry(id, day, 3))
        assertEquals(3, dao.amount(id, day))
        assertEquals(listOf(Entry(id, day, 3)), dao.entriesOn(day))
        dao.deleteEntry(id, day)
        assertNull(dao.amount(id, day))
    }

    @Test fun `apagar habito apaga registros e folgas`() = runTest {
        val h = testHabit(id = 0)
        val id = dao.insert(h)
        dao.upsert(Entry(id, day, 1))
        dao.insertDayOff(DayOff(id, d("2026-09-10")))
        dao.delete(h.copy(id = id))
        assertTrue(dao.entriesOf(id).isEmpty())
        assertTrue(dao.dayOffsOf(id).isEmpty())
    }

    @Test fun `nextPosition comeca em zero e segue o maximo`() = runTest {
        assertEquals(0, dao.nextPosition())
        dao.insert(testHabit(id = 0, position = 4))
        assertEquals(5, dao.nextPosition())
    }

    @Test fun `folga duplicada e ignorada e deleteDayOff informa se havia`() = runTest {
        val id = dao.insert(testHabit(id = 0))
        dao.insertDayOff(DayOff(id, day))
        dao.insertDayOff(DayOff(id, day))
        assertEquals(listOf(DayOff(id, day)), dao.dayOffsOn(day))
        assertEquals(1, dao.deleteDayOff(id, day))
        assertEquals(0, dao.deleteDayOff(id, day))
    }

    @Test fun `habitos saem na ordem da lista`() = runTest {
        dao.insert(testHabit(id = 0, name = "B", position = 1))
        dao.insert(testHabit(id = 0, name = "A", position = 0))
        assertEquals(listOf("A", "B"), dao.habits().map { it.name })
    }
}

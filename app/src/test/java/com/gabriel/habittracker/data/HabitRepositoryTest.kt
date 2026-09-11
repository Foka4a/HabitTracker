package com.gabriel.habittracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.gabriel.habittracker.d
import com.gabriel.habittracker.domain.Streak
import com.gabriel.habittracker.domain.dayProgress
import com.gabriel.habittracker.testHabit
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HabitRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: HabitDao
    private var writes = 0
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val sep11 = d("2026-09-11")

    private fun repoAt(time: String) = HabitRepository(
        dao, { Clock.fixed(LocalDateTime.parse(time).atZone(zone).toInstant(), zone) },
    ) { writes++ }

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java,
        ).build()
        dao = db.habitDao()
    }

    @After fun tearDown() = db.close()

    @Test fun `marcar as 03h59 conta para o dia anterior e as 04h00 para o novo`() = runTest {
        val id = repoAt("2026-09-12T03:59").create(testHabit())
        repoAt("2026-09-12T03:59").toggleDone(id)
        repoAt("2026-09-12T04:00").toggleDone(id)
        assertEquals(1, dao.amount(id, d("2026-09-11")))
        assertEquals(1, dao.amount(id, d("2026-09-12")))
    }

    @Test fun `today le o clock a cada chamada, nao so na construcao`() = runTest {
        var clock = Clock.fixed(LocalDateTime.parse("2026-09-11T12:00").atZone(zone).toInstant(), zone)
        val repo = HabitRepository(dao, { clock }) { writes++ }
        assertEquals(d("2026-09-11"), repo.today())
        clock = Clock.fixed(LocalDateTime.parse("2026-09-12T12:00").atZone(zone).toInstant(), zone)
        assertEquals(d("2026-09-12"), repo.today())
    }

    @Test fun `update preserva o createdOn gravado, ignorando o do chamador`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit())
        repo.update(dao.habit(id)!!.copy(name = "Novo", createdOn = d("2000-01-01")))
        assertEquals(sep11, dao.habit(id)!!.createdOn)
    }

    @Test fun `create poe no fim da lista com createdOn do dia do app`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val a = repo.create(testHabit(name = "A", createdOn = d("2000-01-01"), position = 9))
        val b = repo.create(testHabit(name = "B"))
        assertEquals(listOf(a to 0, b to 1), repo.habits().map { it.id to it.position })
        assertEquals(sep11, dao.habit(a)!!.createdOn)
    }

    @Test fun `toggleDone marca e desmarca`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit())
        repo.toggleDone(id)
        assertTrue(repo.day().isDone(dao.habit(id)!!))
        repo.toggleDone(id)
        assertNull(dao.amount(id, sep11))
    }

    @Test fun `contagem mais um menos um e zerar`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit(type = HabitType.CONTAGEM, target = 8))
        repeat(3) { repo.increment(id) }
        assertEquals(3, dao.amount(id, sep11))
        repo.decrement(id)
        assertEquals(2, dao.amount(id, sep11))
        repo.reset(id)
        assertNull(dao.amount(id, sep11))
        repo.decrement(id) // em zero continua sem registro
        assertNull(dao.amount(id, sep11))
    }

    @Test fun `contagem 7 de 8 pendente e 8 de 8 cumpre o dia`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit(type = HabitType.CONTAGEM, target = 8))
        val habit = dao.habit(id)!!
        repeat(7) { repo.increment(id) }
        assertFalse(repo.day().isDone(habit))
        assertEquals("0 de 1", dayProgress(repo.day()).label)
        repo.increment(id)
        assertTrue(repo.day().isDone(habit))
        assertEquals("1 de 1", dayProgress(repo.day()).label)
    }

    @Test fun `operacao do tipo errado e rejeitada sem gravar`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit()) // SIM_NAO
        val before = writes
        val error = runCatching { repo.increment(id) }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertNull(dao.amount(id, sep11))
        assertEquals(before, writes)
    }

    @Test fun `folga hoje tira o habito do dia e tocar de novo devolve`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit())
        repo.toggleDayOff(id)
        assertTrue(repo.day().due.isEmpty())
        repo.toggleDayOff(id)
        assertEquals(listOf(id), repo.day().due.map { it.id })
    }

    @Test fun `toggleDayOff update e delete em habito inexistente rejeitam sem gravar`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val ghost = testHabit(id = 999)
        val before = writes

        assertTrue(runCatching { repo.toggleDayOff(999) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { repo.update(ghost) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { repo.delete(ghost) }.exceptionOrNull() is IllegalArgumentException)

        assertTrue(repo.habits().isEmpty())
        assertEquals(before, writes)
    }

    @Test fun `afterWrite roda uma vez por gravacao e nunca em leitura`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit())
        repo.toggleDone(id)
        repo.toggleDayOff(id)
        repo.update(dao.habit(id)!!.copy(name = "Ler"))
        repo.day()
        repo.stats(id)
        assertEquals(4, writes)
    }

    @Test fun `stats junta sequencia recorde e mes`() = runTest {
        val id = repoAt("2026-09-07T12:00").create(testHabit()) // createdOn = 07
        repoAt("2026-09-07T12:00").toggleDone(id)
        repoAt("2026-09-08T12:00").toggleDone(id)
        repoAt("2026-09-10T00:30").toggleDone(id) // conta para 09
        val stats = repoAt("2026-09-10T12:00").stats(id)!! // 10 pendente
        assertEquals(Streak(3, 3), stats.streak)
        assertEquals(100, stats.monthPercent) // 3 de 3; hoje pendente fica fora
    }

    @Test fun `apagar habito some da lista e das estatisticas`() = runTest {
        val repo = repoAt("2026-09-11T12:00")
        val id = repo.create(testHabit())
        repo.toggleDone(id)
        repo.delete(dao.habit(id)!!)
        assertTrue(repo.habits().isEmpty())
        assertNull(repo.stats(id))
    }
}

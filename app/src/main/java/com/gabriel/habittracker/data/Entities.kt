package com.gabriel.habittracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class HabitType { SIM_NAO, CONTAGEM }

/**
 * Hábito (spec 2 e 3). `goalText` é a "meta por vez", só exibida.
 * `reminderMinutesBefore` = antecedência do lembrete; null = lembrete desligado; só vale com `time`.
 * `target` só importa em CONTAGEM. `createdOn` é preenchido pelo repositório.
 */
@Entity(tableName = "habit")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val days: Set<DayOfWeek>,
    val createdOn: LocalDate,
    val time: LocalTime? = null,
    val type: HabitType = HabitType.SIM_NAO,
    val target: Int = 1,
    val goalText: String = "",
    val reminderMinutesBefore: Int? = null,
    val position: Int = 0,
) {
    init {
        require(name.isNotBlank()) { "nome vazio" }
        require(days.isNotEmpty()) { "escolha ao menos um dia" }
        require(target >= 1) { "alvo deve ser >= 1" }
        require(reminderMinutesBefore == null || (time != null && reminderMinutesBefore >= 0)) {
            "lembrete exige horário"
        }
    }
}

/** Registro diário: quantidade do hábito num dia do app (sim/não usa 1). Sem linha = 0. */
@Entity(
    tableName = "entry",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [ForeignKey(
        entity = Habit::class, parentColumns = ["id"], childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE,
    )],
)
data class Entry(val habitId: Long, val date: LocalDate, val amount: Int)

/** Folga de um hábito num dia do app (spec 3.4). */
@Entity(
    tableName = "day_off",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [ForeignKey(
        entity = Habit::class, parentColumns = ["id"], childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE,
    )],
)
data class DayOff(val habitId: Long, val date: LocalDate)

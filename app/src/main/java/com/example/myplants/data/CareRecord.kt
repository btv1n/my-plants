package com.example.myplants.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Названия действий по уходу
const val WATER = "Полив"
const val FERTILIZE = "Подкормка"
const val REPOT = "Пересадка"

// Сколько раз в день можно отметить полив
const val MAX_WATER_PER_DAY = 3

// Таблица журнала ухода
@Entity(tableName = "care_records")
data class CareRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val plantId: Long,      // номер растения, за которым ухаживали
    val action: String,     // действие: WATER, FERTILIZE или REPOT
    val date: Long,         // дата действия
    val time: String        // время действия, например "15:30"
)

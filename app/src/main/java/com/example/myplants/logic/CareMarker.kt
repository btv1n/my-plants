package com.example.myplants.logic

import android.content.Context
import android.widget.Toast
import com.example.myplants.data.CareRecord
import com.example.myplants.data.MAX_WATER_PER_DAY
import com.example.myplants.data.PlantDao
import com.example.myplants.data.WATER
import java.time.LocalDate
import java.time.LocalTime

// Добавляет в журнал запись об уходе
// Возвращает false, если сегодня больше отметить нельзя
suspend fun markCare(context: Context, dao: PlantDao, plantId: Long, action: String): Boolean {
    val today = LocalDate.now().toEpochDay()

    // Полив до 3 раз в день, остальное 1 раз
    val maxCount = if (action == WATER) MAX_WATER_PER_DAY else 1
    if (dao.countRecords(plantId, action, today) >= maxCount) {
        val limitText = if (action == WATER) "$maxCount раза в день" else "$maxCount раз в день"
        val text = "$action: сегодня больше отметить нельзя (максимум $limitText)"
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()
        return false
    }

    dao.addRecord(
        CareRecord(
            plantId = plantId,
            action = action,
            date = today,
            time = formatTime(LocalTime.now())
        )
    )
    return true
}

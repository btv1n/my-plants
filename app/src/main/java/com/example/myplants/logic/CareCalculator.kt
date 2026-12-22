package com.example.myplants.logic

import com.example.myplants.data.CareRecord
import com.example.myplants.data.FERTILIZE
import com.example.myplants.data.Plant
import com.example.myplants.data.REPOT
import com.example.myplants.data.WATER
import java.time.LocalDate
import kotlin.math.roundToInt

// Задача ухода за растением
data class CareTask(
    val plant: Plant,
    val action: String,
    val date: LocalDate
)

// Проверяет, зима ли сейчас (с ноября по февраль)
fun isWinter(date: LocalDate): Boolean {
    return date.monthValue >= 11 || date.monthValue <= 2
}

// Возвращает ближайшее 1 марта
fun getNextMarch(date: LocalDate): LocalDate {
    // В ноябре и декабре берем следующий год
    val year = if (date.monthValue >= 11) date.year + 1 else date.year
    return LocalDate.of(year, 3, 1)
}

// Считает дату следующего полива
// lessInWinter - зимой поливать реже в 1.5 раза
fun getNextWaterDate(lastDate: LocalDate, waterDays: Int, lessInWinter: Boolean): LocalDate {
    var days = waterDays
    if (lessInWinter && isWinter(lastDate)) {
        days = (waterDays * 1.5).roundToInt()
    }
    return lastDate.plusDays(days.toLong())
}

// Считает дату следующей подкормки
fun getNextFertilizeDate(lastDate: LocalDate, fertilizeDays: Int, today: LocalDate): LocalDate {
    var date = lastDate.plusDays(fertilizeDays.toLong())
    // Зимой подкормки нет, переносим на 1 марта
    if (isWinter(date)) {
        date = getNextMarch(date)
    }
    // Если пропустили осенью, тоже переносим
    if (date.isBefore(today) && isWinter(today)) {
        date = getNextMarch(today)
    }
    return date
}

// Считает дату следующей пересадки
fun getNextRepotDate(lastDate: LocalDate, repotMonths: Int): LocalDate {
    return lastDate.plusMonths(repotMonths.toLong())
}

// Ищет в журнале дату последнего действия
// Если его не было, возвращает startDate
fun getLastDate(
    records: List<CareRecord>,
    plantId: Long,
    action: String,
    startDate: Long
): LocalDate {
    var lastDate = startDate
    for (record in records) {
        if (record.plantId == plantId && record.action == action && record.date > lastDate) {
            lastDate = record.date
        }
    }
    return LocalDate.ofEpochDay(lastDate)
}

// Составляет список задач для всех растений
fun makeTasks(
    plants: List<Plant>,
    records: List<CareRecord>,
    today: LocalDate
): List<CareTask> {
    val tasks = mutableListOf<CareTask>()

    for (plant in plants) {
        // Последние даты ухода
        val lastWater = getLastDate(records, plant.id, WATER, plant.waterDate)
        val lastFertilize = getLastDate(records, plant.id, FERTILIZE, plant.addedDate)
        val lastRepot = getLastDate(records, plant.id, REPOT, plant.repotDate)

        // Следующие даты ухода
        val waterDate = getNextWaterDate(lastWater, plant.waterDays, plant.lessInWinter)
        val fertilizeDate = getNextFertilizeDate(lastFertilize, plant.fertilizeDays, today)
        val repotDate = getNextRepotDate(lastRepot, plant.repotMonths)

        tasks.add(CareTask(plant, WATER, waterDate))
        tasks.add(CareTask(plant, FERTILIZE, fertilizeDate))
        tasks.add(CareTask(plant, REPOT, repotDate))
    }

    // Сортируем по дате
    return tasks.sortedBy { it.date }
}

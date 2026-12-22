package com.example.myplants

import com.example.myplants.data.CareRecord
import com.example.myplants.data.FERTILIZE
import com.example.myplants.data.Plant
import com.example.myplants.data.REPOT
import com.example.myplants.data.WATER
import com.example.myplants.logic.getDateText
import com.example.myplants.logic.getDaysText
import com.example.myplants.logic.getLastDate
import com.example.myplants.logic.getNextFertilizeDate
import com.example.myplants.logic.getNextRepotDate
import com.example.myplants.logic.getNextWaterDate
import com.example.myplants.logic.makeTasks
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

// Проверяет расчет графика ухода
class CareCalculatorTest {

    // Летом интервал полива не меняется
    @Test
    fun waterInSummer() {
        val date = getNextWaterDate(LocalDate.of(2026, 7, 1), 7, true)
        assertEquals(LocalDate.of(2026, 7, 8), date)
    }

    // Без зимнего режима интервал не меняется
    @Test
    fun waterExactDays() {
        val date = getNextWaterDate(LocalDate.of(2026, 12, 16), 5, false)
        assertEquals(LocalDate.of(2026, 12, 21), date)
    }

    // С зимним режимом 7 дней превращаются в 11
    @Test
    fun waterInWinter() {
        val date = getNextWaterDate(LocalDate.of(2026, 12, 10), 7, true)
        assertEquals(LocalDate.of(2026, 12, 21), date)
    }

    // Летом подкормка идет по обычному интервалу
    @Test
    fun fertilizeInSummer() {
        val today = LocalDate.of(2026, 7, 1)
        assertEquals(LocalDate.of(2026, 7, 15), getNextFertilizeDate(today, 14, today))
    }

    // Зимняя подкормка переносится на 1 марта
    @Test
    fun fertilizeInWinter() {
        val today = LocalDate.of(2026, 12, 21)
        assertEquals(LocalDate.of(2027, 3, 1), getNextFertilizeDate(today, 14, today))
    }

    // Подкормка, пропущенная осенью, тоже ждет до 1 марта
    @Test
    fun missedFertilizeWaitsForMarch() {
        val last = LocalDate.of(2026, 10, 1)
        val today = LocalDate.of(2027, 1, 10)
        assertEquals(LocalDate.of(2027, 3, 1), getNextFertilizeDate(last, 14, today))
    }

    // Пересадка считается в месяцах
    @Test
    fun repot() {
        val date = getNextRepotDate(LocalDate.of(2026, 3, 15), 12)
        assertEquals(LocalDate.of(2027, 3, 15), date)
    }

    // Из журнала берется самая поздняя запись нужного растения
    @Test
    fun lastDateFromJournal() {
        val records = listOf(
            CareRecord(plantId = 1, action = WATER, date = 100, time = "10:00"),
            CareRecord(plantId = 1, action = WATER, date = 120, time = "10:00"),
            CareRecord(plantId = 2, action = WATER, date = 150, time = "10:00")
        )
        assertEquals(LocalDate.ofEpochDay(120), getLastDate(records, 1, WATER, 90))
    }

    // График берется из самого растения, а не из его вида
    @Test
    fun ownSchedule() {
        val today = LocalDate.of(2026, 7, 1)
        val day = today.toEpochDay()
        val plant = Plant(
            id = 1, name = "Лук", typeName = "Лук", place = "", light = "", photoPath = null,
            addedDate = day, waterDate = day, repotDate = day,
            waterDays = 5, fertilizeDays = 20, repotMonths = 6, lessInWinter = false
        )
        val tasks = makeTasks(listOf(plant), emptyList(), today)
        assertEquals(LocalDate.of(2026, 7, 6), tasks.first { it.action == WATER }.date)
        assertEquals(LocalDate.of(2026, 7, 21), tasks.first { it.action == FERTILIZE }.date)
        assertEquals(LocalDate.of(2027, 1, 1), tasks.first { it.action == REPOT }.date)
    }

    // Правильное окончание слова "день"
    @Test
    fun daysText() {
        assertEquals("1 день", getDaysText(1))
        assertEquals("3 дня", getDaysText(3))
        assertEquals("10 дней", getDaysText(10))
        assertEquals("12 дней", getDaysText(12))
        assertEquals("21 день", getDaysText(21))
    }

    // Текст пропущенного ухода
    @Test
    fun missedText() {
        val today = LocalDate.of(2026, 12, 21)
        assertEquals("уход пропущен 10 дней назад", getDateText(LocalDate.of(2026, 12, 11), today))
        assertEquals("уход пропущен 1 день назад", getDateText(LocalDate.of(2026, 12, 20), today))
    }
}

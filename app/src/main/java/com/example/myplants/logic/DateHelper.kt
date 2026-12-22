package com.example.myplants.logic

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// Превращает дату в текст, например "21 декабря 2026"
fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))
    return date.format(formatter)
}

// Превращает время в текст, например "15:30" или "09:05"
fun formatTime(time: LocalTime): String {
    return time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT))
}

// Число дней со словом: 1 день, 2 дня, 5 дней
fun getDaysText(days: Long): String {
    val word = if (days % 100 in 11..14) {
        "дней"
    } else if (days % 10 == 1L) {
        "день"
    } else if (days % 10 in 2..4) {
        "дня"
    } else {
        "дней"
    }
    return "$days $word"
}

// Возвращает текст срока задачи
fun getDateText(date: LocalDate, today: LocalDate): String {
    if (date.isBefore(today)) {
        val days = ChronoUnit.DAYS.between(date, today)
        return "уход пропущен " + getDaysText(days) + " назад"
    }
    if (date == today) {
        return "сегодня"
    }
    return formatDate(date)
}

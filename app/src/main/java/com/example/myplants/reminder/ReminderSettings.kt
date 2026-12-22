package com.example.myplants.reminder

import android.content.Context
import androidx.core.content.edit

// Настройки напоминаний
class ReminderSettings(context: Context) {

    // Файл с настройками
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // Включены ли напоминания
    fun isEnabled(): Boolean {
        return prefs.getBoolean("enabled", true)
    }

    // Час напоминания (по умолчанию 9)
    fun getHour(): Int {
        return prefs.getInt("hour", 9)
    }

    // Минута напоминания (по умолчанию 0)
    fun getMinute(): Int {
        return prefs.getInt("minute", 0)
    }

    // Включить или выключить напоминания
    fun saveEnabled(enabled: Boolean) {
        prefs.edit { putBoolean("enabled", enabled) }
    }

    // Сохранить время напоминания
    fun saveTime(hour: Int, minute: Int) {
        prefs.edit {
            putInt("hour", hour)
            putInt("minute", minute)
        }
    }
}

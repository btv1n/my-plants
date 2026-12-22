package com.example.myplants.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplants.logic.formatTime
import com.example.myplants.reminder.ReminderSettings
import com.example.myplants.reminder.canShowNotifications
import com.example.myplants.reminder.showReminder
import com.example.myplants.reminder.startReminder
import com.example.myplants.reminder.stopReminder
import kotlinx.coroutines.launch
import java.time.LocalTime

// Экран настроек: включение напоминаний и выбор времени
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { ReminderSettings(context) }

    // Текущие значения настроек
    var enabled by remember { mutableStateOf(settings.isEnabled()) }
    var hour by remember { mutableStateOf(settings.getHour()) }
    var minute by remember { mutableStateOf(settings.getMinute()) }

    // Показывает короткое сообщение внизу экрана
    fun showMessage(text: String) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()
    }

    // Запрос разрешения на уведомления
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { allowed ->
        if (!allowed) {
            showMessage("Разрешите уведомления в настройках телефона")
        }
    }

    // Просит разрешение на уведомления (нужно с Android 13)
    fun askPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Включает или выключает напоминания
    fun changeEnabled(newValue: Boolean) {
        enabled = newValue
        settings.saveEnabled(newValue)
        if (newValue) {
            startReminder(context, restart = true)
            if (!canShowNotifications(context)) {
                askPermission()
            }
        } else {
            stopReminder(context)
        }
    }

    // Открывает окно выбора времени и сохраняет новое время
    fun chooseTime() {
        showTimePicker(context, LocalTime.of(hour, minute)) { time ->
            hour = time.hour
            minute = time.minute
            settings.saveTime(time.hour, time.minute)
            startReminder(context, restart = true)
        }
    }

    // Показывает уведомление сразу, чтобы проверить его работу
    fun showNow() {
        if (!canShowNotifications(context)) {
            askPermission()
            return
        }
        scope.launch {
            val hasTasks = showReminder(context)
            if (!hasTasks) {
                showMessage("На сегодня задач нет")
            }
        }
    }

    // Весь экран столбцом
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenTitle("Настройки")

        // Все настройки напоминаний в одном блоке
        BorderBlock("Напоминания") {
            // Текст слева, переключатель справа
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Напоминать об уходе")
                Switch(checked = enabled, onCheckedChange = { changeEnabled(it) })
            }

            // Время можно менять, только когда напоминания включены
            if (enabled) {
                // Кнопка выбора времени
                OutlinedButton(onClick = { chooseTime() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Время: " + formatTime(LocalTime.of(hour, minute)))
                }
            }

            // Кнопка для проверки уведомления
            OutlinedButton(onClick = { showNow() }, modifier = Modifier.fillMaxWidth()) {
                Text("Показать напоминание сейчас")
            }

            HintText("Напоминание может прийти немного позже выбранного времени")
        }
    }
}

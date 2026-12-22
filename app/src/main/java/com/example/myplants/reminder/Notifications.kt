package com.example.myplants.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.myplants.MainActivity
import com.example.myplants.R
import com.example.myplants.data.FERTILIZE
import com.example.myplants.data.REPOT
import com.example.myplants.data.WATER
import com.example.myplants.data.getDatabase
import com.example.myplants.logic.CareTask
import com.example.myplants.logic.makeTasks
import kotlinx.coroutines.flow.first
import java.time.LocalDate

// Канал уведомлений
private const val CHANNEL_ID = "plant_care"

// Проверяет разрешение на уведомления
// До Android 13 оно не нужно
fun canShowNotifications(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return true
    }
    val permission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    )
    return permission == PackageManager.PERMISSION_GRANTED
}

// Составляет текст уведомления
// Например: Полив: Монстера, Кактус
fun makeReminderText(tasks: List<CareTask>): String {
    val lines = mutableListOf<String>()
    for (action in listOf(WATER, FERTILIZE, REPOT)) {
        // Названия растений для этого действия
        val names = tasks.filter { it.action == action }.map { it.plant.name }
        if (names.isNotEmpty()) {
            lines.add(action + ": " + names.joinToString(", "))
        }
    }
    return lines.joinToString("\n")
}

// Показывает уведомление, если есть задачи
// Возвращает false, если задач нет
suspend fun showReminder(context: Context): Boolean {
    // Читаем данные из базы
    val dao = getDatabase(context).plantDao()
    val plants = dao.getPlants().first()
    val records = dao.getRecords().first()

    // Оставляем только сегодняшние и пропущенные задачи
    val today = LocalDate.now()
    val allTasks = makeTasks(plants, records, today)
    val tasks = allTasks.filter { !it.date.isAfter(today) }
    if (tasks.isEmpty()) {
        return false
    }

    if (canShowNotifications(context)) {
        sendNotification(context, makeReminderText(tasks))
    }
    return true
}

// Создает и показывает уведомление
private fun sendNotification(context: Context, text: String) {
    val manager = context.getSystemService(NotificationManager::class.java)

    // С Android 8 нужен канал
    val channel = NotificationChannel(
        CHANNEL_ID,
        "Напоминания об уходе",
        NotificationManager.IMPORTANCE_DEFAULT
    )
    manager.createNotificationChannel(channel)

    // При нажатии на уведомление откроется приложение
    val intent = Intent(context, MainActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    val pendingIntent = PendingIntent.getActivity(
        context, 0, intent, PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_leaf)
        .setContentTitle("Растениям нужен уход")
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    manager.notify(1, notification)
}

package com.example.myplants.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

// Имя фоновой работы
private const val WORK_NAME = "plant_reminder"

// Фоновая работа, запускается раз в день
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    // Выполняется при каждом запуске
    override suspend fun doWork(): Result {
        showReminder(applicationContext)
        return Result.success()
    }
}

// Запускает ежедневное напоминание
// restart = true, если поменяли время
fun startReminder(context: Context, restart: Boolean) {
    val settings = ReminderSettings(context)

    // Ближайшее время напоминания
    val now = LocalDateTime.now()
    var reminderTime = now
        .withHour(settings.getHour())
        .withMinute(settings.getMinute())
        .withSecond(0)
    // Если время прошло, берем завтра
    if (!reminderTime.isAfter(now)) {
        reminderTime = reminderTime.plusDays(1)
    }

    // Сколько ждать до первого запуска
    val delay = Duration.between(now, reminderTime).toMillis()

    val work = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .build()

    // KEEP оставляет старую работу
    // CANCEL_AND_REENQUEUE создает новую
    val policy = if (restart) {
        ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
    } else {
        ExistingPeriodicWorkPolicy.KEEP
    }

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, work)
}

// Останавливает ежедневное напоминание
fun stopReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
}

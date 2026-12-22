package com.example.myplants.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplants.R
import com.example.myplants.data.CareRecord
import com.example.myplants.data.FERTILIZE
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDao
import com.example.myplants.data.REPOT
import com.example.myplants.data.WATER
import com.example.myplants.logic.CareTask
import com.example.myplants.logic.deletePhoto
import com.example.myplants.logic.formatDate
import com.example.myplants.logic.formatTime
import com.example.myplants.logic.getDateText
import com.example.myplants.logic.markCare
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

// Карточка растения
@Composable
fun PlantCardScreen(
    plant: Plant,
    tasks: List<CareTask>,
    records: List<CareRecord>,
    today: LocalDate,
    dao: PlantDao,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    // Для запросов к базе в фоне
    val scope = rememberCoroutineScope()
    // Открыто ли окно удаления
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Записывает действие в журнал
    fun markAction(action: String) {
        scope.launch { markCare(context, dao, plant.id, action) }
    }

    // Вся карточка столбцом с прокруткой
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Название растения и стрелка назад
        ScreenTitle(plant.name, onBack)

        // Фото на всю ширину экрана
        PlantPhoto(
            photoPath = plant.photoPath,
            contentScale = ContentScale.FillWidth,
            emojiSize = 110.sp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp, max = 480.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        // Описание
        BorderBlock("Описание") {
            Text("Вид: ${plant.typeName}")
            if (plant.place.isNotEmpty()) {
                Text("Место: ${plant.place}")
            }
            Text("Освещенность: ${plant.light}")
        }

        // График ухода
        BorderBlock("График ухода") {
            for (task in tasks) {
                // Действие слева, дата справа
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(task.action)
                    Text(
                        text = getDateText(task.date, today),
                        color = getDateColor(task.date, today)
                    )
                }
            }
        }

        // Кнопки ухода
        BorderBlock("Отметить уход") {
            Button(onClick = { markAction(WATER) }, modifier = Modifier.fillMaxWidth()) {
                Text("Отметить полив")
            }
            OutlinedButton(onClick = { markAction(FERTILIZE) }, modifier = Modifier.fillMaxWidth()) {
                Text("Отметить подкормку")
            }
            OutlinedButton(onClick = { markAction(REPOT) }, modifier = Modifier.fillMaxWidth()) {
                Text("Отметить пересадку")
            }
        }

        // Журнал и статистика
        BorderBlock("Журнал ухода") {
            // Счетчики ухода
            StatBlock {
                Text("Поливов: " + records.count { it.action == WATER })
                Text("Подкормок: " + records.count { it.action == FERTILIZE })
                Text("Пересадок: " + records.count { it.action == REPOT })
            }
            if (records.isEmpty()) {
                HintText("Здесь появятся ваши отметки об уходе")
            }
            // Журнал с прокруткой
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(records) { record ->
                    // Одна запись журнала
                    RecordRow(
                        record = record,
                        onTimeChange = { newTime ->
                            scope.launch { dao.updateRecordTime(record.id, newTime) }
                        },
                        onDelete = { scope.launch { dao.deleteRecord(record.id) } }
                    )
                }
            }
            if (records.isNotEmpty()) {
                HintText("Чтобы изменить время, нажмите на запись")
            }
        }

        // Изменение и удаление растения
        OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
            Text("Изменить растение")
        }
        // Кнопка удаления растения
        TextButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Удалить растение", color = MaterialTheme.colorScheme.error)
        }
    }

    // Подтверждение удаления
    if (showDeleteDialog) {
        // Окно с вопросом
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить растение?") },
            text = { Text("Растение \"${plant.name}\" будет удалено") },
            confirmButton = {
                // Удаляем журнал, фото и растение
                TextButton(onClick = {
                    showDeleteDialog = false
                    scope.launch {
                        dao.deletePlantRecords(plant.id)
                        deletePhoto(plant.photoPath)
                        dao.deletePlant(plant.id)
                    }
                }) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                // Закрываем окно без удаления
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

// Запись журнала
// По нажатию можно изменить время
@Composable
fun RecordRow(record: CareRecord, onTimeChange: (String) -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current

    // Значок действия
    val emoji = when (record.action) {
        WATER -> "💧"
        FERTILIZE -> "🧪"
        else -> "🪴"
    }

    // Дата и время, у старых записей времени нет
    val timeText = if (record.time.isNotEmpty()) "в " + record.time else "(указать время)"
    val dateText = formatDate(LocalDate.ofEpochDay(record.date)) + " " + timeText

    // Выбор времени записи
    fun chooseTime() {
        val startTime = if (record.time.isNotEmpty()) LocalTime.parse(record.time) else LocalTime.now()
        showTimePicker(context, startTime, onSelect = { onTimeChange(formatTime(it)) })
    }

    // Значок, текст и крестик в ряд
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable { chooseTime() }
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
        // Действие, под ним дата и время
        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
            Text(text = record.action, style = MaterialTheme.typography.titleMedium)
            Text(text = dateText, style = MaterialTheme.typography.bodyMedium)
        }
        // Удаление записи
        IconButton(onClick = onDelete) {
            // Крестик
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Удалить запись"
            )
        }
    }
}

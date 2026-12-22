package com.example.myplants.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.myplants.R
import com.example.myplants.data.PlantDao
import com.example.myplants.logic.CareTask
import com.example.myplants.logic.formatDate
import com.example.myplants.logic.getDateText
import com.example.myplants.logic.markCare
import kotlinx.coroutines.launch
import java.time.LocalDate

// Экран календаря
@Composable
fun CalendarScreen(
    tasks: List<CareTask>,
    today: LocalDate,
    dao: PlantDao,
    onPlantClick: (Long) -> Unit
) {
    val context = LocalContext.current
    // Для запросов к базе в фоне
    val scope = rememberCoroutineScope()

    // Отмечает задачу выполненной
    fun markTask(task: CareTask) {
        scope.launch {
            val isMarked = markCare(context, dao, task.plant.id, task.action)
            if (isMarked) {
                val text = "Отмечено: ${task.plant.name}, ${task.action.lowercase()}"
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Даты без повторов, от ближайшей к дальней
    val dates = tasks.map { it.date }.distinct().sorted()

    // Весь экран столбцом с прокруткой
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenTitle("Календарь ухода")

        if (tasks.isEmpty()) {
            HintText("Здесь появятся задачи, когда вы добавите растение")
        }

        for (date in dates) {
            // Группа задач на одну дату
            DateGroup(
                date = date,
                tasks = tasks.filter { it.date == date },
                today = today,
                onPlantClick = onPlantClick,
                onMarkClick = { task -> markTask(task) }
            )
        }
        if (tasks.isNotEmpty()) {
            // Подсказка про цвет галочек
            HintText("Галочка станет активной в день ухода. Красная галочка означает, что уход пропущен")
        }
    }
}

// Дата и задачи на этот день
@Composable
fun DateGroup(
    date: LocalDate,
    tasks: List<CareTask>,
    today: LocalDate,
    onPlantClick: (Long) -> Unit,
    onMarkClick: (CareTask) -> Unit
) {
    // Добавляем "сегодня" или "уход пропущен"
    var title = formatDate(date)
    if (!date.isAfter(today)) {
        title = title + ", " + getDateText(date, today)
    }

    // Дата, под ней ее задачи
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = getDateColor(date, today)
        )
        for (task in tasks) {
            // Карточка задачи с обводкой
            Card(
                border = getDateBorder(date, today),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlantClick(task.plant.id) }
            ) {
                // Текст слева, галочка справа
                Row(
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.plant.name + ": " + task.action.lowercase(),
                        modifier = Modifier.weight(1f)
                    )
                    // Галочка
                    CheckButton(task, today, onClick = { onMarkClick(task) })
                }
            }
        }
    }
}

// Галочка для отметки ухода
// Серая до даты ухода, зеленая сегодня, красная если уход пропущен
@Composable
fun CheckButton(task: CareTask, today: LocalDate, onClick: () -> Unit) {
    // Наступил ли день ухода
    val isActive = !task.date.isAfter(today)
    val color = if (isActive) {
        getDateColor(task.date, today)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    // Круглая кнопка с обводкой
    OutlinedIconButton(
        onClick = onClick,
        enabled = isActive,
        border = BorderStroke(2.dp, color),
        colors = IconButtonDefaults.outlinedIconButtonColors(
            contentColor = color,
            disabledContentColor = color
        )
    ) {
        // Значок галочки
        Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = "Отметить: " + task.action.lowercase()
        )
    }
}

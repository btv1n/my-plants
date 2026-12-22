package com.example.myplants.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.myplants.R
import com.example.myplants.data.WATER
import com.example.myplants.logic.CareTask
import com.example.myplants.logic.getDateText
import java.time.LocalDate

// Главный экран: список всех растений
@Composable
fun PlantListScreen(
    tasks: List<CareTask>,
    today: LocalDate,
    onPlantClick: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    // Одна задача полива на каждое растение
    val waterTasks = tasks.filter { it.action == WATER }

    // Поиск
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    var searchText by rememberSaveable { mutableStateOf("") }

    // Ищем по названию и виду
    val query = searchText.trim()
    val foundTasks = waterTasks.filter {
        it.plant.name.contains(query, ignoreCase = true) ||
            it.plant.typeName.contains(query, ignoreCase = true)
    }

    // Весь экран столбцом
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Заголовок и лупа справа
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            ScreenTitle("Мои растения")
            // Кнопка открывает и закрывает поиск
            IconButton(
                modifier = Modifier.align(Alignment.TopEnd).offset(y = (-8).dp),
                onClick = {
                    isSearchOpen = !isSearchOpen
                    // Очищаем поиск
                    searchText = ""
                }
            ) {
                // Лупа или крестик
                Icon(
                    painter = painterResource(
                        if (isSearchOpen) R.drawable.ic_close else R.drawable.ic_search
                    ),
                    contentDescription = if (isSearchOpen) "Закрыть поиск" else "Поиск"
                )
            }
        }

        if (isSearchOpen) {
            // Поле поиска
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Название или вид растения") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
        }

        if (waterTasks.isEmpty()) {
            HintText("Добавьте первое растение, и приложение составит график ухода")
        } else if (foundTasks.isEmpty()) {
            HintText("Ничего не найдено")
        }

        // Список с прокруткой
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(foundTasks) { task ->
                // Одно растение
                PlantRow(task, today, onClick = { onPlantClick(task.plant.id) })
            }
        }

        // Кнопка добавления растения
        Button(
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Добавить растение")
        }
    }
}

// Строка списка
@Composable
fun PlantRow(task: CareTask, today: LocalDate, onClick: () -> Unit) {
    // Карточка растения с обводкой
    Card(
        border = getDateBorder(task.date, today),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        // Фото слева, текст справа
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Маленькое фото
            PlantPhoto(
                photoPath = task.plant.photoPath,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
            )
            // Название, под ним дата полива
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(text = task.plant.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Полив: " + getDateText(task.date, today),
                    color = getDateColor(task.date, today)
                )
            }
        }
    }
}

package com.example.myplants.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplants.R
import com.example.myplants.logic.formatDate
import java.time.LocalDate
import java.time.LocalTime

// Общие элементы для экранов

// Заголовок экрана
// onBack добавляет стрелку назад
@Composable
fun ScreenTitle(text: String, onBack: (() -> Unit)? = null) {
    // Стрелка и заголовок в одной строке
    Box(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (onBack != null) {
            // Кнопка со стрелкой
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Назад"
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            // Чтобы название не заходило на стрелку
            modifier = Modifier.padding(horizontal = 48.dp)
        )
    }
}

// Желтый блок для статистики
@Composable
fun StatBlock(content: @Composable () -> Unit) {
    // Столбец с желтым фоном
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        content()
    }
}

// Блок с рамкой и заголовком
@Composable
fun BorderBlock(title: String, content: @Composable () -> Unit) {
    // Столбец с рамкой
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        content()
    }
}

// Подсказка серым текстом
@Composable
fun HintText(text: String) {
    val grayColor = MaterialTheme.colorScheme.outline

    // Значок и текст в ряд
    Row {
        // Значок информации
        Icon(
            painter = painterResource(R.drawable.ic_info),
            contentDescription = null,
            tint = grayColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = grayColor,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

// Фото растения, если его нет, показываем эмодзи
@Composable
fun PlantPhoto(
    photoPath: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    emojiSize: TextUnit = 28.sp
) {
    // Чтобы не читать файл заново
    val bitmap = remember(photoPath) {
        if (photoPath != null) BitmapFactory.decodeFile(photoPath) else null
    }

    if (bitmap != null) {
        // Фото
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Фото растения",
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        // Фон с эмодзи по центру
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🪴", style = TextStyle(fontSize = emojiSize))
        }
    }
}

// Кнопка с выпадающим списком
@Composable
fun SelectField(
    label: String,
    value: String,
    items: List<String>,
    onSelect: (String) -> Unit
) {
    // Открыт ли список
    var expanded by remember { mutableStateOf(false) }

    // Подпись, под ней кнопка
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        // Чтобы список открывался возле кнопки
        Box {
            // Кнопка открывает список
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("$value ▾")
            }
            // Выпадающий список, закрывается при нажатии мимо
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                for (item in items) {
                    // Один пункт списка
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Кнопка выбора даты
@Composable
fun DateField(label: String, date: Long, onSelect: (Long) -> Unit) {
    val context = LocalContext.current
    // Число дней в дату
    val localDate = LocalDate.ofEpochDay(date)

    // Подпись, под ней кнопка
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        // Кнопка открывает календарь
        OutlinedButton(
            onClick = {
                showDatePicker(context, localDate, onSelect = { onSelect(it.toEpochDay()) })
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(formatDate(localDate))
        }
    }
}

// Цвет срока: красный, зеленый или серый
@Composable
fun getDateColor(date: LocalDate, today: LocalDate): Color {
    if (date.isBefore(today)) {
        return MaterialTheme.colorScheme.error
    }
    if (date == today) {
        return MaterialTheme.colorScheme.primary
    }
    return MaterialTheme.colorScheme.onSurfaceVariant
}

// Обводка: красная или зеленая, у будущих дат ее нет
@Composable
fun getDateBorder(date: LocalDate, today: LocalDate): BorderStroke? {
    if (date.isAfter(today)) {
        return null
    }
    return BorderStroke(2.dp, getDateColor(date, today))
}

// Открывает окно выбора времени
fun showTimePicker(context: Context, time: LocalTime, onSelect: (LocalTime) -> Unit) {
    val dialog = TimePickerDialog(
        context,
        { _, hour, minute -> onSelect(LocalTime.of(hour, minute)) },
        time.hour,
        time.minute,
        true // 24-часовой формат
    )
    dialog.show()
}

// Открывает окно выбора даты, будущие даты недоступны
fun showDatePicker(context: Context, date: LocalDate, onSelect: (LocalDate) -> Unit) {
    val dialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            // Месяцы считаются с нуля
            onSelect(LocalDate.of(year, month + 1, day))
        },
        date.year,
        date.monthValue - 1,
        date.dayOfMonth
    )
    dialog.datePicker.maxDate = System.currentTimeMillis()
    dialog.show()
}

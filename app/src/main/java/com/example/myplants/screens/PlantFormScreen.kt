package com.example.myplants.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDao
import com.example.myplants.data.PlantType
import com.example.myplants.logic.deletePhoto
import com.example.myplants.logic.savePhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

// Варианты освещенности
val lightOptions = listOf(
    "Яркий свет",
    "Рассеянный свет",
    "Полутень",
    "Тень",
    "Искусственный свет"
)

// Форма растения
// Если plant = null, добавляем новое
@Composable
fun PlantFormScreen(
    plant: Plant?,
    types: List<PlantType>,
    dao: PlantDao,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Значения полей, сохраняются при повороте экрана
    var name by rememberSaveable { mutableStateOf(plant?.name ?: "") }
    var typeName by rememberSaveable { mutableStateOf(plant?.typeName ?: "") }
    var place by rememberSaveable { mutableStateOf(plant?.place ?: "") }
    var light by rememberSaveable { mutableStateOf(plant?.light ?: lightOptions[1]) }
    var photoPath by rememberSaveable { mutableStateOf(plant?.photoPath) }
    var repotDate by rememberSaveable {
        mutableStateOf(plant?.repotDate ?: LocalDate.now().toEpochDay())
    }
    var waterDate by rememberSaveable {
        mutableStateOf(plant?.waterDate ?: LocalDate.now().toEpochDay())
    }

    // График ухода, числа хранятся текстом для полей ввода
    var waterDays by rememberSaveable {
        mutableStateOf(plant?.waterDays?.toString() ?: "")
    }
    var fertilizeDays by rememberSaveable {
        mutableStateOf(plant?.fertilizeDays?.toString() ?: "")
    }
    var repotMonths by rememberSaveable {
        mutableStateOf(plant?.repotMonths?.toString() ?: "")
    }

    // Поливать ли зимой реже
    var lessInWinter by rememberSaveable { mutableStateOf(plant?.lessInWinter ?: false) }

    // Текст ошибки
    var errorText by rememberSaveable { mutableStateOf("") }
    // Защита от двойного нажатия
    var isSaving by remember { mutableStateOf(false) }

    // Вид из базы или null, если ввели свой
    val knownType = types.find { it.name.equals(typeName.trim(), ignoreCase = true) }

    // Заполняет график по виду
    fun setTypeSchedule(type: PlantType) {
        waterDays = type.waterDays.toString()
        fertilizeDays = type.fertilizeDays.toString()
        repotMonths = type.repotMonths.toString()
    }

    // Очищает поля графика
    fun clearSchedule() {
        waterDays = ""
        fertilizeDays = ""
        repotMonths = ""
    }

    // Возвращает стандартный график или очищает поля
    fun resetSchedule() {
        lessInWinter = false
        if (knownType != null) {
            setTypeSchedule(knownType)
        } else {
            clearSchedule()
        }
    }

    // Изменение вида растения
    fun changeType(newName: String) {
        val newType = types.find { it.name.equals(newName.trim(), ignoreCase = true) }
        if (newType != null) {
            // Вид есть в базе, берем его график
            setTypeSchedule(newType)
        } else if (knownType != null) {
            // Ввели свой вид, очищаем график
            clearSchedule()
        }
        typeName = newName
        errorText = ""
    }

    // Открывает галерею и получает выбранное фото
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                // Сохраняем файл в фоне
                val newPath = withContext(Dispatchers.IO) { savePhoto(context, uri) }
                if (newPath != null) {
                    photoPath = newPath
                } else {
                    errorText = "Не удалось открыть фото"
                }
            }
        }
    }

    // Проверяет поля и сохраняет растение в базу данных
    fun save() {
        if (isSaving) {
            return
        }
        if (name.isBlank()) {
            errorText = "Введите название растения"
            return
        }
        if (typeName.isBlank()) {
            errorText = "Введите вид растения"
            return
        }

        // Текст в числа, пустое поле даст 0
        val waterNumber = waterDays.toIntOrNull() ?: 0
        val fertilizeNumber = fertilizeDays.toIntOrNull() ?: 0
        val repotNumber = repotMonths.toIntOrNull() ?: 0
        if (waterNumber == 0 || fertilizeNumber == 0 || repotNumber == 0) {
            errorText = "В графике ухода укажите числа больше нуля"
            return
        }
        isSaving = true

        scope.launch {
            val newPlant = Plant(
                id = plant?.id ?: 0,
                name = name.trim(),
                // Название вида из базы или введенное
                typeName = knownType?.name ?: typeName.trim(),
                place = place.trim(),
                light = light,
                photoPath = photoPath,
                addedDate = plant?.addedDate ?: LocalDate.now().toEpochDay(),
                waterDate = waterDate,
                repotDate = repotDate,
                waterDays = waterNumber,
                fertilizeDays = fertilizeNumber,
                repotMonths = repotNumber,
                lessInWinter = lessInWinter
            )
            if (plant == null) {
                dao.addPlant(newPlant)
            } else {
                dao.updatePlant(newPlant)
                // Удаляем старое фото
                if (plant.photoPath != photoPath) {
                    deletePhoto(plant.photoPath)
                }
            }
            onClose()
        }
    }

    // Вся форма столбцом с прокруткой
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenTitle(if (plant == null) "Новое растение" else "Изменить растение", onClose)

        // Фото
        BorderBlock("Фото") {
            // Высота зависит от размера фото
            PlantPhoto(
                photoPath = photoPath,
                contentScale = ContentScale.FillWidth,
                emojiSize = 110.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 480.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            // Кнопка открывает галерею
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выбрать фото")
            }
        }

        // Название, вид и место
        BorderBlock("О растении") {
            // Поле названия
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorText = ""
                },
                label = { Text("Название") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            // Поле вида растения
            TypeField(
                value = typeName,
                isKnown = knownType != null,
                types = types,
                onChange = { changeType(it) }
            )
            // Поле места
            OutlinedTextField(
                value = place,
                onValueChange = { place = it },
                label = { Text("Место расположения") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Освещенность и даты
        BorderBlock("Условия и даты") {
            // Выбор освещенности
            SelectField(
                label = "Освещенность",
                value = light,
                items = lightOptions,
                onSelect = { light = it }
            )
            // Последний полив только для нового растения
            if (plant == null) {
                DateField("Последний полив", waterDate, onSelect = { waterDate = it })
            }
            // Выбор даты пересадки
            DateField("Дата покупки или пересадки", repotDate, onSelect = { repotDate = it })
        }

        // График ухода
        BorderBlock("График ухода") {
            // Поля с интервалами ухода
            NumberField("Полив: раз в сколько дней", waterDays, onChange = { waterDays = it })
            NumberField("Подкормка: раз в сколько дней", fertilizeDays, onChange = { fertilizeDays = it })
            NumberField("Пересадка: раз в сколько месяцев", repotMonths, onChange = { repotMonths = it })

            // Зимний режим полива
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Зимой поливать реже в 1.5 раза", modifier = Modifier.weight(1f))
                Switch(checked = lessInWinter, onCheckedChange = { lessInWinter = it })
            }

            val hint = if (knownType != null) {
                "Заполнен по виду растения, но его можно изменить."
            } else {
                "Для своего вида растения заполните график самостоятельно."
            }
            HintText("$hint Зимой подкормки нет, она переносится на 1 марта")

            // Сброс графика
            Text(
                text = "Сбросить",
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { resetSchedule() }
                    .padding(vertical = 12.dp)
            )
        }

        if (errorText.isNotEmpty()) {
            Text(text = errorText, color = MaterialTheme.colorScheme.error)
        }

        // Кнопка сохранения
        Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
            Text("Сохранить")
        }
    }
}

// Поле для числа, до 3 цифр
@Composable
fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    // Поле ввода с цифровой клавиатурой
    OutlinedTextField(
        value = value,
        onValueChange = { text ->
            // Оставляем только цифры
            val digits = text.filter { it in '0'..'9' }
            onChange(digits.take(3))
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

// Поле вида растения с вариантами
// Вид из базы выделяется зеленым
@Composable
fun TypeField(
    value: String,
    isKnown: Boolean,
    types: List<PlantType>,
    onChange: (String) -> Unit
) {
    // Для закрытия клавиатуры
    val focusManager = LocalFocusManager.current
    // Активно ли поле
    var isFocused by remember { mutableStateOf(false) }

    // Прокрутка, чтобы клавиатура не закрывала варианты
    val scrollRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(isFocused) {
        if (isFocused) {
            // Ждем открытия клавиатуры
            delay(500)
            scrollRequester.bringIntoView()
        }
    }

    // Цвет текста
    val textColor = if (isKnown) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    // Поле и варианты под ним, прокручиваются вместе
    Column(modifier = Modifier.bringIntoViewRequester(scrollRequester)) {
        // Поле ввода вида
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text("Вид растения") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )

        // Подходящие виды
        val variants = types.filter { it.name.contains(value.trim(), ignoreCase = true) }

        // Список вариантов
        if (isFocused && !isKnown && variants.isNotEmpty()) {
            // Карточка с вариантами
            Card(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                // Столбец вариантов, высота до 200 dp
                Column(
                    modifier = Modifier
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    for (type in variants) {
                        Text(
                            text = type.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onChange(type.name)
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

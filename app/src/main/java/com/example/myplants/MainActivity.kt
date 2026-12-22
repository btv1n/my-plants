package com.example.myplants

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplants.data.getDatabase
import com.example.myplants.data.startPlantTypes
import com.example.myplants.logic.makeTasks
import com.example.myplants.reminder.ReminderSettings
import com.example.myplants.reminder.canShowNotifications
import com.example.myplants.reminder.startReminder
import com.example.myplants.screens.CalendarScreen
import com.example.myplants.screens.PlantCardScreen
import com.example.myplants.screens.PlantFormScreen
import com.example.myplants.screens.PlantListScreen
import com.example.myplants.screens.SettingsScreen
import com.example.myplants.ui.theme.MyPlantsTheme
import java.time.LocalDate

// Названия экранов
const val SCREEN_LIST = "list"
const val SCREEN_CARD = "card"
const val SCREEN_FORM = "form"
const val SCREEN_CALENDAR = "calendar"
const val SCREEN_SETTINGS = "settings"

// Главный экран приложения
class MainActivity : ComponentActivity() {

    // Сегодняшняя дата
    private var today by mutableStateOf(LocalDate.now())

    // Запрос разрешения на уведомления
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Запуск приложения
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Запускаем напоминания, если они включены
        if (ReminderSettings(this).isEnabled()) {
            startReminder(this, restart = false)
            // Не спрашиваем повторно при повороте экрана
            if (savedInstanceState == null) {
                askPermission()
            }
        }

        setContent {
            // Тема с цветами приложения
            MyPlantsTheme {
                PlantApp(today)
            }
        }
    }

    // Возврат в приложение
    override fun onResume() {
        super.onResume()
        // Обновляем дату, если наступил новый день
        today = LocalDate.now()
    }

    // Просит разрешение на уведомления (с Android 13)
    private fun askPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!canShowNotifications(this)) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

// Читает данные из базы и показывает нужный экран
@Composable
fun PlantApp(today: LocalDate) {
    val context = LocalContext.current
    val dao = remember { getDatabase(context).plantDao() }

    // Открытый экран и выбранное растение
    var screen by rememberSaveable { mutableStateOf(SCREEN_LIST) }
    var plantId by rememberSaveable { mutableStateOf(0L) }

    // Записываем виды в базу
    LaunchedEffect(Unit) {
        dao.addTypes(startPlantTypes)
    }

    // Данные из базы, до загрузки null
    val plants = remember { dao.getPlants() }.collectAsState(initial = null).value
    val types = remember { dao.getTypes() }.collectAsState(initial = null).value
    val records = remember { dao.getRecords() }.collectAsState(initial = null).value

    // Ждем загрузки
    if (plants == null || types.isNullOrEmpty() || records == null) {
        return
    }

    // График ухода и выбранное растение
    val tasks = makeTasks(plants, records, today)
    val selectedPlant = plants.find { it.id == plantId }

    // Открывает карточку растения
    fun openCard(id: Long) {
        plantId = id
        screen = SCREEN_CARD
    }

    // Закрывает форму и возвращает в карточку или список
    fun closeForm() {
        screen = if (selectedPlant != null) SCREEN_CARD else SCREEN_LIST
    }

    // Системная кнопка "Назад"
    BackHandler(enabled = screen != SCREEN_LIST) {
        if (screen == SCREEN_FORM) {
            closeForm()
        } else {
            screen = SCREEN_LIST
        }
    }

    // Экран с нижним меню
    Scaffold(
        bottomBar = {
            // В карточке и форме меню не нужно
            if (screen != SCREEN_CARD && screen != SCREEN_FORM) {
                // Нижнее меню
                BottomMenu(screen, onSelect = { screen = it })
            }
        }
    ) { innerPadding ->
        // Отступы для меню и клавиатуры
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            when (screen) {
                // Список растений
                SCREEN_LIST -> PlantListScreen(
                    tasks = tasks,
                    today = today,
                    onPlantClick = { openCard(it) },
                    onAddClick = {
                        plantId = 0
                        screen = SCREEN_FORM
                    }
                )

                SCREEN_CARD -> if (selectedPlant != null) {
                    PlantCardScreen(
                        plant = selectedPlant,
                        tasks = tasks.filter { it.plant.id == plantId },
                        records = records.filter { it.plantId == plantId },
                        today = today,
                        dao = dao,
                        onBack = { screen = SCREEN_LIST },
                        onEdit = { screen = SCREEN_FORM }
                    )
                } else {
                    // Растение удалили, возвращаемся к списку
                    LaunchedEffect(Unit) { screen = SCREEN_LIST }
                }

                // Форма растения
                SCREEN_FORM -> PlantFormScreen(
                    plant = selectedPlant,
                    types = types,
                    dao = dao,
                    onClose = { closeForm() }
                )

                // Календарь
                SCREEN_CALENDAR -> CalendarScreen(
                    tasks = tasks,
                    today = today,
                    dao = dao,
                    onPlantClick = { openCard(it) }
                )

                // Настройки
                SCREEN_SETTINGS -> SettingsScreen()
            }
        }
    }
}

// Нижнее меню с тремя разделами
@Composable
fun BottomMenu(screen: String, onSelect: (String) -> Unit) {
    // Фон меню
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        // Кнопки меню в ряд
        Row(
            // Отступ для системных кнопок
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(8.dp)
        ) {
            // Кнопки одинаковой ширины
            MenuButton("Растения", screen == SCREEN_LIST, Modifier.weight(1f)) {
                onSelect(SCREEN_LIST)
            }
            MenuButton("Календарь", screen == SCREEN_CALENDAR, Modifier.weight(1f)) {
                onSelect(SCREEN_CALENDAR)
            }
            MenuButton("Настройки", screen == SCREEN_SETTINGS, Modifier.weight(1f)) {
                onSelect(SCREEN_SETTINGS)
            }
        }
    }
}

// Кнопка меню, открытый раздел выделен фоном
@Composable
fun MenuButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val background = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }

    // Кнопка с фоном
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(containerColor = background),
        contentPadding = PaddingValues(4.dp),
        modifier = modifier
    ) {
        Text(text = text, maxLines = 1)
    }
}

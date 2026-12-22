package com.example.myplants.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Набор цветов для темной темы
private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    secondary = GreenGrey80,
    secondaryContainer = GreenDark,
    tertiaryContainer = YellowDark      // фон статистики
)

// Набор цветов для светлой темы
private val LightColorScheme = lightColorScheme(
    primary = Green40,
    secondary = GreenGrey40,
    secondaryContainer = GreenLight,
    tertiaryContainer = YellowLight,    // фон статистики
    background = LightBackground,       // фон экрана
    surface = LightBackground,
    surfaceContainer = LightMenu,       // фон нижнего меню
    surfaceContainerHighest = LightCard // фон карточек
)

// Тема приложения: задает цвета и шрифты для всех экранов
@Composable
fun MyPlantsTheme(content: @Composable () -> Unit) {
    // Выбираем цвета в зависимости от темы телефона
    val colors = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}

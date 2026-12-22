package com.example.myplants.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблица растений
// Даты хранятся числом дней с 1 января 1970 года
@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,           // номер растения, база данных задает его сама
    val name: String,           // название, которое придумал пользователь
    val typeName: String,       // вид: из справочника или введенный вручную
    val place: String,          // место, например "Гостиная"
    val light: String,          // освещенность
    val photoPath: String?,     // путь к файлу с фото (null, если фото нет)
    val addedDate: Long,        // дата добавления в приложение
    val waterDate: Long,        // дата последнего полива, указанная при добавлении
    val repotDate: Long,        // дата покупки или последней пересадки
    // График ухода
    val waterDays: Int,         // через сколько дней поливать
    val fertilizeDays: Int,     // через сколько дней подкармливать
    val repotMonths: Int,       // через сколько месяцев пересаживать
    val lessInWinter: Boolean   // поливать ли зимой реже в 1.5 раза
)

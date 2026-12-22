package com.example.myplants.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблица видов растений
@Entity(tableName = "plant_types")
data class PlantType(
    @PrimaryKey
    val id: Long,
    val name: String,           // название вида
    val waterDays: Int,         // через сколько дней поливать
    val fertilizeDays: Int,     // через сколько дней подкармливать
    val repotMonths: Int        // через сколько месяцев пересаживать
)

// Список видов, записывается в базу при запуске
// Числа: полив (дни), подкормка (дни), пересадка (месяцы)
val startPlantTypes = listOf(
    PlantType(1, "Алоэ", 14, 30, 24),
    PlantType(2, "Замиокулькас", 14, 30, 24),
    PlantType(3, "Кактус", 21, 30, 36),
    PlantType(4, "Монстера", 7, 14, 12),
    PlantType(5, "Орхидея", 7, 14, 24),
    PlantType(6, "Сансевиерия", 14, 30, 36),
    PlantType(7, "Спатифиллум", 4, 14, 12),
    PlantType(8, "Фиалка", 5, 14, 12),
    PlantType(9, "Фикус", 7, 14, 24),
    PlantType(10, "Хлорофитум", 4, 14, 12),
    PlantType(12, "Лук", 3, 14, 12),
    PlantType(13, "Базилик", 2, 14, 12),
    PlantType(14, "Мята", 2, 14, 12),
    PlantType(15, "Петрушка", 3, 14, 12),
    PlantType(16, "Укроп", 2, 14, 12),
    PlantType(17, "Розмарин", 5, 30, 12),
    PlantType(18, "Перец комнатный", 3, 14, 12),
    PlantType(19, "Лимон", 4, 14, 24),
    PlantType(20, "Мандарин", 4, 14, 24),
    PlantType(21, "Кофейное дерево", 4, 14, 24),
    PlantType(22, "Авокадо", 5, 14, 12),
    PlantType(23, "Гранат", 4, 14, 24),
    PlantType(24, "Драцена", 7, 14, 24),
    PlantType(25, "Диффенбахия", 6, 14, 12),
    PlantType(26, "Аглаонема", 7, 14, 24),
    PlantType(27, "Антуриум", 5, 14, 24),
    PlantType(28, "Бегония", 4, 14, 12),
    PlantType(29, "Герань", 5, 14, 12),
    PlantType(30, "Гибискус", 3, 14, 12),
    PlantType(31, "Калатея", 4, 14, 12),
    PlantType(32, "Маранта", 4, 14, 12),
    PlantType(33, "Сингониум", 5, 14, 12),
    PlantType(34, "Эпипремнум", 7, 14, 24),
    PlantType(35, "Филодендрон", 7, 14, 24),
    PlantType(36, "Плющ", 4, 14, 12),
    PlantType(37, "Традесканция", 4, 14, 12),
    PlantType(39, "Каланхоэ", 7, 14, 24),
    PlantType(40, "Эхеверия", 10, 30, 24),
    PlantType(41, "Хавортия", 14, 30, 24),
    PlantType(42, "Молочай", 10, 30, 24),
    PlantType(43, "Адениум", 7, 30, 24),
    PlantType(44, "Декабрист", 5, 14, 24),
    PlantType(45, "Гардения", 3, 14, 24),
    PlantType(46, "Азалия", 2, 14, 24),
    PlantType(47, "Цикламен", 4, 14, 24),
    PlantType(48, "Пуансеттия", 5, 14, 12),
    PlantType(49, "Фуксия", 3, 14, 12),
    PlantType(50, "Бальзамин", 3, 14, 12),
    PlantType(51, "Глоксиния", 4, 14, 12),
    PlantType(52, "Гиппеаструм", 7, 14, 36),
    PlantType(53, "Кливия", 7, 14, 36),
    PlantType(54, "Хойя", 7, 30, 36),
    PlantType(55, "Папоротник", 3, 30, 24),
    PlantType(56, "Пальма", 6, 14, 24),
    PlantType(57, "Юкка", 10, 14, 24),
    PlantType(58, "Аспарагус", 4, 14, 12),
    PlantType(59, "Шеффлера", 6, 14, 24),
    PlantType(60, "Кротон", 4, 14, 24),
    PlantType(61, "Пеперомия", 7, 30, 24),
    PlantType(62, "Роза комнатная", 3, 14, 24)
)

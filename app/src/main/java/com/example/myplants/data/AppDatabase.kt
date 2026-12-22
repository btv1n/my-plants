package com.example.myplants.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// База данных: растения, виды и журнал
@Database(
    entities = [Plant::class, PlantType::class, CareRecord::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Доступ к запросам
    abstract fun plantDao(): PlantDao
}

// Обновление базы с версии 1 до 2
// Добавляет растениям личный график
private val migration1To2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Добавляем новые столбцы
        db.execSQL("ALTER TABLE plants ADD COLUMN waterDays INTEGER NOT NULL DEFAULT 7")
        db.execSQL("ALTER TABLE plants ADD COLUMN fertilizeDays INTEGER NOT NULL DEFAULT 14")
        db.execSQL("ALTER TABLE plants ADD COLUMN repotMonths INTEGER NOT NULL DEFAULT 24")

        // Копируем в них интервалы из вида каждого растения
        for (column in listOf("waterDays", "fertilizeDays", "repotMonths")) {
            db.execSQL(
                "UPDATE plants SET $column = " +
                    "(SELECT $column FROM plant_types WHERE plant_types.id = plants.typeId)"
            )
        }
    }
}

// Обновление базы с версии 2 до 3
// Вид хранится текстом, у записей журнала есть время
private val migration2To3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // У старых записей время пустое
        db.execSQL("ALTER TABLE care_records ADD COLUMN time TEXT NOT NULL DEFAULT ''")

        // Новая таблица, вместо номера вида его название
        db.execSQL(
            "CREATE TABLE plants_new (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "typeName TEXT NOT NULL, " +
                "place TEXT NOT NULL, " +
                "light TEXT NOT NULL, " +
                "photoPath TEXT, " +
                "addedDate INTEGER NOT NULL, " +
                "waterDate INTEGER NOT NULL, " +
                "repotDate INTEGER NOT NULL, " +
                "waterDays INTEGER NOT NULL, " +
                "fertilizeDays INTEGER NOT NULL, " +
                "repotMonths INTEGER NOT NULL)"
        )
        // Переносим растения из старой таблицы
        db.execSQL(
            "INSERT INTO plants_new SELECT plants.id, plants.name, " +
                "IFNULL(plant_types.name, ''), place, light, photoPath, " +
                "addedDate, waterDate, repotDate, " +
                "plants.waterDays, plants.fertilizeDays, plants.repotMonths " +
                "FROM plants LEFT JOIN plant_types ON plant_types.id = plants.typeId"
        )
        // Удаляем старую таблицу и переименовываем новую
        db.execSQL("DROP TABLE plants")
        db.execSQL("ALTER TABLE plants_new RENAME TO plants")

        // Очищаем виды, при запуске они запишутся заново
        db.execSQL("DELETE FROM plant_types")
    }
}

// Обновление базы с версии 3 до 4
// Добавляет настройку "Зимой поливать реже"
private val migration3To4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE plants ADD COLUMN lessInWinter INTEGER NOT NULL DEFAULT 0")
    }
}

// Открытая база данных
private var database: AppDatabase? = null

// Возвращает базу данных, при первом вызове открывает ее
@Synchronized
fun getDatabase(context: Context): AppDatabase {
    var db = database
    if (db == null) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "my_plants.db"
        ).addMigrations(migration1To2, migration2To3, migration3To4).build()
        database = db
    }
    return db
}

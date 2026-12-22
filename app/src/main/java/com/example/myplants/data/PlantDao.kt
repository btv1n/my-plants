package com.example.myplants.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Запросы к базе данных
// Flow обновляет экран при изменении данных
// suspend функции работают в фоне
@Dao
interface PlantDao {

    // Получить все растения
    @Query("SELECT * FROM plants")
    fun getPlants(): Flow<List<Plant>>

    // Получить все виды по алфавиту
    @Query("SELECT * FROM plant_types ORDER BY name")
    fun getTypes(): Flow<List<PlantType>>

    // Получить журнал, новые записи первые
    @Query("SELECT * FROM care_records ORDER BY date DESC, id DESC")
    fun getRecords(): Flow<List<CareRecord>>

    // Добавить растение
    @Insert
    suspend fun addPlant(plant: Plant)

    // Сохранить изменения в растении
    @Update
    suspend fun updatePlant(plant: Plant)

    // Удалить растение
    @Query("DELETE FROM plants WHERE id = :plantId")
    suspend fun deletePlant(plantId: Long)

    // Записать виды, существующие заменяются
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTypes(types: List<PlantType>)

    // Посчитать, сколько раз действие отметили за один день
    @Query(
        "SELECT COUNT(*) FROM care_records " +
            "WHERE plantId = :plantId AND action = :action AND date = :date"
    )
    suspend fun countRecords(plantId: Long, action: String, date: Long): Int

    // Добавить запись в журнал
    @Insert
    suspend fun addRecord(record: CareRecord)

    // Изменить время записи в журнале
    @Query("UPDATE care_records SET time = :time WHERE id = :recordId")
    suspend fun updateRecordTime(recordId: Long, time: String)

    // Удалить одну запись из журнала
    @Query("DELETE FROM care_records WHERE id = :recordId")
    suspend fun deleteRecord(recordId: Long)

    // Удалить все записи одного растения
    @Query("DELETE FROM care_records WHERE plantId = :plantId")
    suspend fun deletePlantRecords(plantId: Long)
}

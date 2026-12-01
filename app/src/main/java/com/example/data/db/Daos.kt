package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM adhkar WHERE category = :category ORDER BY sortOrder ASC")
    fun observeByCategory(category: String): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar ORDER BY category ASC, sortOrder ASC")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT COUNT(*) FROM adhkar")
    suspend fun getCount(): Int

    @Query("SELECT * FROM adhkar WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): DhikrEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DhikrEntity>)

    @Update
    suspend fun update(item: DhikrEntity)

    @Query("UPDATE adhkar SET currentCount = 0, lastUpdatedDate = :today WHERE lastUpdatedDate != :today")
    suspend fun resetAllIfDateChanged(today: String)

    @Query("UPDATE adhkar SET currentCount = 0, lastUpdatedDate = :today")
    suspend fun resetAll(today: String)

    @Query("UPDATE adhkar SET currentCount = 0, lastUpdatedDate = :today WHERE category = :category")
    suspend fun resetCategory(category: String, today: String)
}

@Dao
interface CustomReminderDao {
    @Query("SELECT * FROM custom_reminders ORDER BY createdAtMillis ASC")
    fun observeAll(): Flow<List<CustomReminderEntity>>

    @Query("SELECT * FROM custom_reminders WHERE isEnabled = 1")
    suspend fun getAllEnabled(): List<CustomReminderEntity>

    @Query("SELECT * FROM custom_reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): CustomReminderEntity?

    @Query("SELECT * FROM custom_reminders WHERE systemKey = :systemKey LIMIT 1")
    suspend fun getBySystemKey(systemKey: String): CustomReminderEntity?

    @Query("SELECT COUNT(*) FROM custom_reminders")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: CustomReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<CustomReminderEntity>)

    @Update
    suspend fun update(reminder: CustomReminderEntity)

    @Delete
    suspend fun delete(reminder: CustomReminderEntity)

    @Query("UPDATE custom_reminders SET nextTriggerAtMillis = :nextMillis WHERE id = :id")
    suspend fun updateNextTrigger(id: Int, nextMillis: Long)
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeLog(dateKey: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getLog(dateKey: String): DailyLogEntity?

    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC LIMIT :limit")
    fun observeRecentLogs(limit: Int = 30): Flow<List<DailyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLogEntity)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_items ORDER BY isCustom DESC, id ASC")
    fun observeAll(): Flow<List<TasbihItemEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_items")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TasbihItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TasbihItemEntity>)

    @Update
    suspend fun update(item: TasbihItemEntity)

    @Delete
    suspend fun delete(item: TasbihItemEntity)

    @Query("UPDATE tasbih_items SET totalCount = 0")
    suspend fun resetAllCounts()
}

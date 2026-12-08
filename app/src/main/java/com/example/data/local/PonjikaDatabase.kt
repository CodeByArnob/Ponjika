package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "reminders")
data class ReminderEntity(
  @PrimaryKey val id: String,
  val titleBn: String,
  val messageBn: String,
  val dateIso: String, // YYYY-MM-DD
  val hour: Int,
  val minute: Int,
  val category: String,
  val isEnabled: Boolean = true,
  val createdAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
  @PrimaryKey val dateIso: String, // YYYY-MM-DD
  val noteText: String,
  val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
  @PrimaryKey val locationId: String,
  val locationNameBn: String,
  val payloadJson: String,
  val fetchedAtEpochMs: Long,
)

@Dao
interface ReminderDao {
  @Query("SELECT * FROM reminders ORDER BY dateIso ASC, hour ASC, minute ASC")
  fun observeAll(): Flow<List<ReminderEntity>>

  @Query("SELECT * FROM reminders WHERE isEnabled = 1")
  suspend fun getAllEnabled(): List<ReminderEntity>

  @Query("SELECT * FROM reminders WHERE dateIso = :dateIso LIMIT 1")
  fun observeForDate(dateIso: String): Flow<ReminderEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(reminder: ReminderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(reminders: List<ReminderEntity>)

  @Query("DELETE FROM reminders WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM reminders")
  suspend fun deleteAll()
}

@Dao
interface PersonalNoteDao {
  @Query("SELECT * FROM personal_notes ORDER BY dateIso DESC")
  fun observeAll(): Flow<List<PersonalNoteEntity>>

  @Query("SELECT * FROM personal_notes WHERE dateIso = :dateIso LIMIT 1")
  fun observeForDate(dateIso: String): Flow<PersonalNoteEntity?>

  @Query("SELECT * FROM personal_notes")
  suspend fun getAllSnapshot(): List<PersonalNoteEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(note: PersonalNoteEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(notes: List<PersonalNoteEntity>)

  @Query("DELETE FROM personal_notes WHERE dateIso = :dateIso")
  suspend fun deleteByDate(dateIso: String)

  @Query("DELETE FROM personal_notes")
  suspend fun deleteAll()
}

@Dao
interface WeatherCacheDao {
  @Query("SELECT * FROM weather_cache WHERE locationId = :locationId LIMIT 1")
  suspend fun getForLocation(locationId: String): WeatherCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(cache: WeatherCacheEntity)
}

@Database(
  entities = [ReminderEntity::class, PersonalNoteEntity::class, WeatherCacheEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class PonjikaDatabase : RoomDatabase() {
  abstract fun reminderDao(): ReminderDao
  abstract fun personalNoteDao(): PersonalNoteDao
  abstract fun weatherCacheDao(): WeatherCacheDao

  companion object {
    @Volatile
    private var INSTANCE: PonjikaDatabase? = null

    /**
     * Explicit migration example ready for future schema evolutions without destructive data loss.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE personal_notes ADD COLUMN tag TEXT NOT NULL DEFAULT ''")
      }
    }

    fun getInstance(context: Context): PonjikaDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PonjikaDatabase::class.java,
          "ponjika_offline.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}

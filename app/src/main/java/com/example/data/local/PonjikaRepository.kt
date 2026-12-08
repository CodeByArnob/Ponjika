package com.example.data.local

import androidx.room.withTransaction
import com.example.domain.model.AnimationQuality
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.BengaliFontOption
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

sealed interface BackupRestoreResult {
  data class Success(val remindersRestored: Int, val notesRestored: Int) : BackupRestoreResult
  data class Failure(val errorBn: String) : BackupRestoreResult
}

class PonjikaRepository(
  private val database: PonjikaDatabase,
  private val settingsRepository: SettingsRepository,
) {
  private val reminderDao = database.reminderDao()
  private val noteDao = database.personalNoteDao()

  val allReminders: Flow<List<ReminderEntity>> = reminderDao.observeAll()
  val allNotes: Flow<List<PersonalNoteEntity>> = noteDao.observeAll()

  fun observeReminderForDate(dateIso: String): Flow<ReminderEntity?> =
    reminderDao.observeForDate(dateIso)

  fun observeNoteForDate(dateIso: String): Flow<PersonalNoteEntity?> =
    noteDao.observeForDate(dateIso)

  suspend fun saveReminder(reminder: ReminderEntity) = reminderDao.upsert(reminder)

  suspend fun deleteReminder(id: String) = reminderDao.deleteById(id)

  suspend fun getEnabledReminders(): List<ReminderEntity> = reminderDao.getAllEnabled()

  suspend fun saveNote(dateIso: String, text: String) {
    if (text.isBlank()) {
      noteDao.deleteByDate(dateIso)
    } else {
      noteDao.upsert(PersonalNoteEntity(dateIso = dateIso, noteText = text.trim()))
    }
  }

  suspend fun deleteNote(dateIso: String) = noteDao.deleteByDate(dateIso)

  /**
   * Serializes settings, custom reminders, and personal notes into a versioned JSON backup.
   */
  suspend fun exportBackupJson(): String {
    val settings = settingsRepository.settingsFlow.first()
    val reminders = reminderDao.observeAll().first()
    val notes = noteDao.getAllSnapshot()

    val root = JSONObject().apply {
      put("schema", "ponjika_backup_v1")
      put("app", "Ponjika")
      put("exportedAtEpochMs", System.currentTimeMillis())

      put("settings", JSONObject().apply {
        put("themePreference", settings.themePreference.name)
        put("bengaliFont", settings.bengaliFont.name)
        put("fontScale", settings.fontScale.toDouble())
        put("calendarConvention", settings.calendarConvention.name)
        put("ayanamshaMode", settings.ayanamshaMode.name)
        put("ekadashiSchool", settings.ekadashiSchool.name)
        put("hapticsEnabled", settings.hapticsEnabled)
        put("animationQuality", settings.animationQuality.name)
        put("reducedMotion", settings.reducedMotion)
        put("location", JSONObject().apply {
          put("id", settings.selectedLocation.id)
          put("nameBn", settings.selectedLocation.nameBn)
          put("nameEn", settings.selectedLocation.nameEn)
          put("latitude", settings.selectedLocation.latitude)
          put("longitude", settings.selectedLocation.longitude)
          put("timeZoneId", settings.selectedLocation.timeZoneId)
        })
        put("notifications", JSONObject().apply {
          put("masterEnabled", settings.notifications.masterEnabled)
          put("ekadashiReminder", settings.notifications.ekadashiReminder)
          put("ekadashiEveReminder", settings.notifications.ekadashiEveReminder)
          put("paranaReminder", settings.notifications.paranaReminder)
          put("purnimaAmavasyaReminder", settings.notifications.purnimaAmavasyaReminder)
          put("majorFestivalReminder", settings.notifications.majorFestivalReminder)
          put("dailyPanchangMorning", settings.notifications.dailyPanchangMorning)
          put("holidayReminder", settings.notifications.holidayReminder)
          put("reminderHour", settings.notifications.reminderHour)
          put("reminderMinute", settings.notifications.reminderMinute)
        })
      })

      val remArr = JSONArray()
      reminders.forEach { r ->
        remArr.put(JSONObject().apply {
          put("id", r.id)
          put("titleBn", r.titleBn)
          put("messageBn", r.messageBn)
          put("dateIso", r.dateIso)
          put("hour", r.hour)
          put("minute", r.minute)
          put("category", r.category)
          put("isEnabled", r.isEnabled)
        })
      }
      put("reminders", remArr)

      val notesArr = JSONArray()
      notes.forEach { n ->
        notesArr.put(JSONObject().apply {
          put("dateIso", n.dateIso)
          put("noteText", n.noteText)
          put("updatedAtEpochMs", n.updatedAtEpochMs)
        })
      }
      put("notes", notesArr)
    }
    return root.toString(2)
  }

  /**
   * Validates and atomically restores a Ponjika JSON backup into Room & DataStore.
   */
  suspend fun restoreBackupJson(rawJson: String): BackupRestoreResult {
    return runCatching {
      val root = JSONObject(rawJson)
      if (root.optString("schema") != "ponjika_backup_v1") {
        return BackupRestoreResult.Failure("অবৈধ ব্যাকআপ ফাইল: Ponjika v1 স্কিমা পাওয়া যায়নি।")
      }

      val parsedReminders = mutableListOf<ReminderEntity>()
      val remArr = root.optJSONArray("reminders") ?: JSONArray()
      for (i in 0 until remArr.length()) {
        val obj = remArr.getJSONObject(i)
        val id = obj.getString("id")
        val dateIso = obj.getString("dateIso")
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(dateIso)) {
          return BackupRestoreResult.Failure("ব্যাকআপ ফাইলে ত্রুটিপূর্ণ তারিখ ফরম্যাট ($dateIso)।")
        }
        parsedReminders += ReminderEntity(
          id = id,
          titleBn = obj.getString("titleBn"),
          messageBn = obj.optString("messageBn", ""),
          dateIso = dateIso,
          hour = obj.optInt("hour", 7).coerceIn(0, 23),
          minute = obj.optInt("minute", 0).coerceIn(0, 59),
          category = obj.optString("category", "CUSTOM"),
          isEnabled = obj.optBoolean("isEnabled", true),
        )
      }

      val parsedNotes = mutableListOf<PersonalNoteEntity>()
      val notesArr = root.optJSONArray("notes") ?: JSONArray()
      for (i in 0 until notesArr.length()) {
        val obj = notesArr.getJSONObject(i)
        val dateIso = obj.getString("dateIso")
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(dateIso)) {
          return BackupRestoreResult.Failure("নোট তালিকায় ত্রুটিপূর্ণ তারিখ ($dateIso)।")
        }
        parsedNotes += PersonalNoteEntity(
          dateIso = dateIso,
          noteText = obj.getString("noteText"),
          updatedAtEpochMs = obj.optLong("updatedAtEpochMs", System.currentTimeMillis()),
        )
      }

      database.withTransaction {
        reminderDao.deleteAll()
        if (parsedReminders.isNotEmpty()) reminderDao.upsertAll(parsedReminders)
        noteDao.deleteAll()
        if (parsedNotes.isNotEmpty()) noteDao.upsertAll(parsedNotes)
      }

      root.optJSONObject("settings")?.let { sObj ->
        settingsRepository.updateSettings { cur ->
          val locObj = sObj.optJSONObject("location")
          val nObj = sObj.optJSONObject("notifications")
          cur.copy(
            themePreference = safeEnum(sObj.optString("themePreference"), cur.themePreference),
            bengaliFont = safeEnum(sObj.optString("bengaliFont"), cur.bengaliFont),
            fontScale = sObj.optDouble("fontScale", cur.fontScale.toDouble()).toFloat().coerceIn(0.85f, 1.3f),
            calendarConvention = safeEnum(sObj.optString("calendarConvention"), cur.calendarConvention),
            ayanamshaMode = safeEnum(sObj.optString("ayanamshaMode"), cur.ayanamshaMode),
            ekadashiSchool = safeEnum(sObj.optString("ekadashiSchool"), cur.ekadashiSchool),
            hapticsEnabled = sObj.optBoolean("hapticsEnabled", cur.hapticsEnabled),
            animationQuality = safeEnum(sObj.optString("animationQuality"), cur.animationQuality),
            reducedMotion = sObj.optBoolean("reducedMotion", cur.reducedMotion),
            selectedLocation = if (locObj != null) {
              GeoLocation(
                id = locObj.optString("id", cur.selectedLocation.id),
                nameBn = locObj.optString("nameBn", cur.selectedLocation.nameBn),
                nameEn = locObj.optString("nameEn", cur.selectedLocation.nameEn),
                latitude = locObj.optDouble("latitude", cur.selectedLocation.latitude),
                longitude = locObj.optDouble("longitude", cur.selectedLocation.longitude),
                timeZoneId = locObj.optString("timeZoneId", cur.selectedLocation.timeZoneId),
              )
            } else cur.selectedLocation,
            notifications = if (nObj != null) {
              NotificationPreferences(
                masterEnabled = nObj.optBoolean("masterEnabled", true),
                ekadashiReminder = nObj.optBoolean("ekadashiReminder", true),
                ekadashiEveReminder = nObj.optBoolean("ekadashiEveReminder", true),
                paranaReminder = nObj.optBoolean("paranaReminder", true),
                purnimaAmavasyaReminder = nObj.optBoolean("purnimaAmavasyaReminder", true),
                majorFestivalReminder = nObj.optBoolean("majorFestivalReminder", true),
                dailyPanchangMorning = nObj.optBoolean("dailyPanchangMorning", false),
                holidayReminder = nObj.optBoolean("holidayReminder", true),
                reminderHour = nObj.optInt("reminderHour", 6).coerceIn(0, 23),
                reminderMinute = nObj.optInt("reminderMinute", 30).coerceIn(0, 59),
              )
            } else cur.notifications,
          )
        }
      }

      BackupRestoreResult.Success(parsedReminders.size, parsedNotes.size)
    }.getOrElse { ex ->
      BackupRestoreResult.Failure("পুনরুদ্ধার ব্যর্থ হয়েছে: ${ex.localizedMessage ?: "অজানা ত্রুটি"}")
    }
  }

  private inline fun <reified T : Enum<T>> safeEnum(name: String?, fallback: T): T =
    if (name.isNullOrBlank()) fallback else runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
}

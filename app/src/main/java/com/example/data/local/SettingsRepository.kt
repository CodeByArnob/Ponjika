package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AnimationQuality
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.BengaliFontOption
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import com.example.domain.model.JapaProgress
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.PresetLocations
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ponjikaDataStore: DataStore<Preferences> by preferencesDataStore(name = "ponjika_settings")

class SettingsRepository(private val context: Context) {

  private object Keys {
    val THEME = stringPreferencesKey("theme_pref")
    val FONT = stringPreferencesKey("bengali_font")
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val CONVENTION = stringPreferencesKey("calendar_convention")
    val AYANAMSHA = stringPreferencesKey("ayanamsha_mode")
    val EKADASHI_SCHOOL = stringPreferencesKey("ekadashi_school")
    val LOC_ID = stringPreferencesKey("loc_id")
    val LOC_NAME_BN = stringPreferencesKey("loc_name_bn")
    val LOC_NAME_EN = stringPreferencesKey("loc_name_en")
    val LOC_LAT = doublePreferencesKey("loc_lat")
    val LOC_LON = doublePreferencesKey("loc_lon")
    val LOC_TZ = stringPreferencesKey("loc_tz")
    val LOC_IS_GPS = booleanPreferencesKey("loc_is_gps")
    val USE_GPS = booleanPreferencesKey("use_gps")
    val HAPTICS = booleanPreferencesKey("haptics_enabled")
    val ANIM_QUALITY = stringPreferencesKey("animation_quality")
    val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")

    val NOTIF_MASTER = booleanPreferencesKey("notif_master")
    val NOTIF_EKADASHI = booleanPreferencesKey("notif_ekadashi")
    val NOTIF_EKADASHI_EVE = booleanPreferencesKey("notif_ekadashi_eve")
    val NOTIF_PARANA = booleanPreferencesKey("notif_parana")
    val NOTIF_PURNIMA = booleanPreferencesKey("notif_purnima")
    val NOTIF_FESTIVAL = booleanPreferencesKey("notif_festival")
    val NOTIF_DAILY = booleanPreferencesKey("notif_daily")
    val NOTIF_HOLIDAY = booleanPreferencesKey("notif_holiday")
    val NOTIF_HOUR = intPreferencesKey("notif_hour")
    val NOTIF_MINUTE = intPreferencesKey("notif_minute")

    val JAPA_BEADS = intPreferencesKey("japa_current_beads")
    val JAPA_TARGET = intPreferencesKey("japa_target_per_mala")
    val JAPA_MALAS = intPreferencesKey("japa_completed_malas")
    val JAPA_LIFETIME = longPreferencesKey("japa_lifetime_beads")
  }

  val settingsFlow: Flow<PonjikaSettings> = context.ponjikaDataStore.data.map { prefs ->
    mapFromPrefs(prefs)
  }

  val japaFlow: Flow<JapaProgress> = context.ponjikaDataStore.data.map { prefs ->
    mapJapaFromPrefs(prefs)
  }

  suspend fun updateSettings(transform: (PonjikaSettings) -> PonjikaSettings) {
    context.ponjikaDataStore.edit { prefs ->
      val current = mapFromPrefs(prefs)
      val updated = transform(current)
      prefs[Keys.THEME] = updated.themePreference.name
      prefs[Keys.FONT] = updated.bengaliFont.name
      prefs[Keys.FONT_SCALE] = updated.fontScale
      prefs[Keys.CONVENTION] = updated.calendarConvention.name
      prefs[Keys.AYANAMSHA] = updated.ayanamshaMode.name
      prefs[Keys.EKADASHI_SCHOOL] = updated.ekadashiSchool.name
      prefs[Keys.LOC_ID] = updated.selectedLocation.id
      prefs[Keys.LOC_NAME_BN] = updated.selectedLocation.nameBn
      prefs[Keys.LOC_NAME_EN] = updated.selectedLocation.nameEn
      prefs[Keys.LOC_LAT] = updated.selectedLocation.latitude
      prefs[Keys.LOC_LON] = updated.selectedLocation.longitude
      prefs[Keys.LOC_TZ] = updated.selectedLocation.timeZoneId
      prefs[Keys.LOC_IS_GPS] = updated.selectedLocation.isGps
      prefs[Keys.USE_GPS] = updated.useGpsLocation
      prefs[Keys.HAPTICS] = updated.hapticsEnabled
      prefs[Keys.ANIM_QUALITY] = updated.animationQuality.name
      prefs[Keys.REDUCED_MOTION] = updated.reducedMotion
      prefs[Keys.HAS_SEEN_ONBOARDING] = updated.hasSeenOnboarding

      prefs[Keys.NOTIF_MASTER] = updated.notifications.masterEnabled
      prefs[Keys.NOTIF_EKADASHI] = updated.notifications.ekadashiReminder
      prefs[Keys.NOTIF_EKADASHI_EVE] = updated.notifications.ekadashiEveReminder
      prefs[Keys.NOTIF_PARANA] = updated.notifications.paranaReminder
      prefs[Keys.NOTIF_PURNIMA] = updated.notifications.purnimaAmavasyaReminder
      prefs[Keys.NOTIF_FESTIVAL] = updated.notifications.majorFestivalReminder
      prefs[Keys.NOTIF_DAILY] = updated.notifications.dailyPanchangMorning
      prefs[Keys.NOTIF_HOLIDAY] = updated.notifications.holidayReminder
      prefs[Keys.NOTIF_HOUR] = updated.notifications.reminderHour
      prefs[Keys.NOTIF_MINUTE] = updated.notifications.reminderMinute
    }
  }

  suspend fun updateJapaProgress(transform: (JapaProgress) -> JapaProgress) {
    context.ponjikaDataStore.edit { prefs ->
      val current = mapJapaFromPrefs(prefs)
      val updated = transform(current)
      prefs[Keys.JAPA_BEADS] = updated.currentBeads
      prefs[Keys.JAPA_TARGET] = updated.targetPerMala
      prefs[Keys.JAPA_MALAS] = updated.completedMalas
      prefs[Keys.JAPA_LIFETIME] = updated.lifetimeBeads
    }
  }

  private fun mapJapaFromPrefs(prefs: Preferences): JapaProgress = JapaProgress(
    currentBeads = (prefs[Keys.JAPA_BEADS] ?: 0).coerceAtLeast(0),
    targetPerMala = (prefs[Keys.JAPA_TARGET] ?: 108).coerceIn(9, 1008),
    completedMalas = (prefs[Keys.JAPA_MALAS] ?: 0).coerceAtLeast(0),
    lifetimeBeads = (prefs[Keys.JAPA_LIFETIME] ?: 0L).coerceAtLeast(0L),
  )

  private fun mapFromPrefs(prefs: Preferences): PonjikaSettings {
    val defLoc = PresetLocations.DHAKA
    return PonjikaSettings(
      themePreference = enumOrDefault(prefs[Keys.THEME], ThemePreference.LIGHT),
      bengaliFont = enumOrDefault(prefs[Keys.FONT], BengaliFontOption.NOTO_SANS_BENGALI),
      fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
      calendarConvention = enumOrDefault(prefs[Keys.CONVENTION], CalendarConvention.BANGLADESH_REVISED),
      ayanamshaMode = enumOrDefault(prefs[Keys.AYANAMSHA], AyanamshaMode.LAHIRI),
      ekadashiSchool = enumOrDefault(prefs[Keys.EKADASHI_SCHOOL], EkadashiSchool.VAISHNAVA),
      selectedLocation = GeoLocation(
        id = prefs[Keys.LOC_ID] ?: defLoc.id,
        nameBn = prefs[Keys.LOC_NAME_BN] ?: defLoc.nameBn,
        nameEn = prefs[Keys.LOC_NAME_EN] ?: defLoc.nameEn,
        latitude = prefs[Keys.LOC_LAT] ?: defLoc.latitude,
        longitude = prefs[Keys.LOC_LON] ?: defLoc.longitude,
        timeZoneId = prefs[Keys.LOC_TZ] ?: defLoc.timeZoneId,
        isGps = prefs[Keys.LOC_IS_GPS] ?: false,
      ),
      useGpsLocation = prefs[Keys.USE_GPS] ?: false,
      hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
      animationQuality = enumOrDefault(prefs[Keys.ANIM_QUALITY], AnimationQuality.HIGH),
      reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
      notifications = NotificationPreferences(
        masterEnabled = prefs[Keys.NOTIF_MASTER] ?: true,
        ekadashiReminder = prefs[Keys.NOTIF_EKADASHI] ?: true,
        ekadashiEveReminder = prefs[Keys.NOTIF_EKADASHI_EVE] ?: true,
        paranaReminder = prefs[Keys.NOTIF_PARANA] ?: true,
        purnimaAmavasyaReminder = prefs[Keys.NOTIF_PURNIMA] ?: true,
        majorFestivalReminder = prefs[Keys.NOTIF_FESTIVAL] ?: true,
        dailyPanchangMorning = prefs[Keys.NOTIF_DAILY] ?: false,
        holidayReminder = prefs[Keys.NOTIF_HOLIDAY] ?: true,
        reminderHour = prefs[Keys.NOTIF_HOUR] ?: 6,
        reminderMinute = prefs[Keys.NOTIF_MINUTE] ?: 30,
      ),
      hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
    )
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T =
    if (raw == null) fallback else runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}

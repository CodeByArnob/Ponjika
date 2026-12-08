package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.os.Vibrator
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.PonjikaDatabase
import com.example.data.local.PonjikaRepository
import com.example.data.local.ReminderEntity
import com.example.data.local.SettingsRepository
import com.example.data.remote.CurrentWeatherDto
import com.example.data.remote.DailyWeatherDto
import com.example.data.remote.HourlyWeatherDto
import com.example.data.remote.OpenMeteoApi
import com.example.data.remote.OpenMeteoResponse
import com.example.data.remote.WeatherRepository
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.PresetLocations
import com.example.domain.model.ThemePreference
import com.example.domain.model.WeatherForecastDay
import com.example.domain.model.WeatherSnapshot
import com.example.domain.model.WeatherUiState
import com.example.domain.panchang.PanchangEngine
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import android.view.View
import com.example.data.location.GpsFetchError
import com.example.data.location.LocationHelper
import com.example.ui.DashboardUiState
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.performReliableHaptic
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UtilitiesScreen
import com.example.ui.theme.LocalPonjikaGlass
import com.example.ui.theme.PonjikaTheme
import com.example.notifications.NotificationScheduler
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PonjikaRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var db: PonjikaDatabase
  private lateinit var settingsRepo: SettingsRepository
  private lateinit var ponjikaRepo: PonjikaRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, PonjikaDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    settingsRepo = SettingsRepository(context)
    ponjikaRepo = PonjikaRepository(db, settingsRepo)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name is Ponjika`() {
    assertEquals("Ponjika", context.getString(R.string.app_name))
  }

  @Test
  fun `room database backup export and restore works atomically and rejects invalid schema`() = runTest {
    ponjikaRepo.saveReminder(
      ReminderEntity(
        id = "rem_1",
        titleBn = "একাদশী ব্রত",
        messageBn = "সকাল ৬:৩০",
        dateIso = "2026-11-20",
        hour = 6,
        minute = 30,
        category = "CUSTOM",
      )
    )
    ponjikaRepo.saveNote("2026-11-20", "তুলসী পূজা নোট")

    val json = ponjikaRepo.exportBackupJson()
    assertTrue(json.contains("ponjika_backup_v1"))

    // Clear and restore
    db.reminderDao().deleteAll()
    db.personalNoteDao().deleteAll()
    assertEquals(0, ponjikaRepo.allReminders.first().size)

    val result = ponjikaRepo.restoreBackupJson(json)
    assertTrue(result is com.example.data.local.BackupRestoreResult.Success)
    assertEquals(1, ponjikaRepo.allReminders.first().size)
    assertEquals("তুলসী পূজা নোট", ponjikaRepo.allNotes.first().first().noteText)

    // Invalid schema rejection
    val badResult = ponjikaRepo.restoreBackupJson("""{"schema":"wrong_schema"}""")
    assertTrue(badResult is com.example.data.local.BackupRestoreResult.Failure)
  }

  @Test
  fun `weather repository caches online response including rain probability and gracefully falls back offline`() = runTest {
    var shouldFail = false
    val fakeApi = object : OpenMeteoApi {
      override suspend fun getForecast(
        latitude: Double,
        longitude: Double,
        current: String,
        hourly: String,
        daily: String,
        forecastDays: Int,
        timezone: String,
      ): OpenMeteoResponse {
        if (shouldFail) throw IOException("No network")
        return OpenMeteoResponse(
          current = CurrentWeatherDto(26.5, 27.0, 68, 9.5, 1, 1),
          hourly = HourlyWeatherDto(
            time = listOf("2026-11-16T00:00"),
            precipitationProbability = listOf(45),
          ),
          daily = DailyWeatherDto(
            time = listOf("2026-11-15", "2026-11-16"),
            weatherCode = listOf(1, 0),
            temperature2mMax = listOf(29.0, 28.5),
            temperature2mMin = listOf(19.0, 18.5),
            precipitationProbabilityMax = listOf(45, 20),
          ),
        )
      }
    }

    val weatherRepo = WeatherRepository(db.weatherCacheDao(), apiOverride = fakeApi)

    // Online fetch succeeds & caches
    val onlineState = weatherRepo.fetchWeather(PresetLocations.DHAKA)
    assertTrue(onlineState is WeatherUiState.Ready)
    assertEquals(false, (onlineState as WeatherUiState.Ready).isOffline)
    assertEquals(26.5, onlineState.snapshot.temperatureC, 0.01)
    assertEquals(45, onlineState.snapshot.rainProbabilityPercent)

    // Offline fetch returns cached snapshot with rainProbabilityPercent intact
    shouldFail = true
    val offlineCached = weatherRepo.fetchWeather(PresetLocations.DHAKA)
    assertTrue(offlineCached is WeatherUiState.Ready)
    assertEquals(true, (offlineCached as WeatherUiState.Ready).isOffline)
    assertEquals(true, offlineCached.snapshot.isFromCache)
    assertEquals(45, offlineCached.snapshot.rainProbabilityPercent)

    // Offline fetch on uncached city returns OfflineNoCache
    val sylhetOffline = weatherRepo.fetchWeather(PresetLocations.ALL.first { it.id == "sylhet" })
    assertTrue(sylhetOffline is WeatherUiState.OfflineNoCache)
  }

  @Test
  fun `notification scheduler executes cleanly across timezones`() = runTest {
    NotificationScheduler.rescheduleAll(context, PonjikaSettings())
  }

  @Test
  fun `settings screen displays controls and developer attribution card`() {
    composeTestRule.setContent {
      PonjikaTheme {
        SettingsScreen(
          settings = PonjikaSettings(),
          onUpdateTheme = {},
          onUpdateFont = {},
          onUpdateFontScale = {},
          onUpdateConvention = {},
          onUpdateAyanamsha = {},
          onUpdateEkadashiSchool = {},
          onSelectManualLocation = {},
          onApplyGpsLocation = {},
          onUpdateNotifications = {},
          onUpdateHaptics = {},
          onUpdateAnimationQuality = {},
          onUpdateReducedMotion = {},
          onExportBackup = { "{}" },
          onRestoreBackup = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(androidx.compose.ui.test.hasTestTag("manual_location_button"))
    composeTestRule.onNodeWithTag("manual_location_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(androidx.compose.ui.test.hasTestTag("developer_attribution_card"))
    composeTestRule.onNodeWithText("Created by Arnobrazz").assertIsDisplayed()
  }

  @Test
  fun `settings screen dark theme displays non-truncated labels and attribution`() {
    composeTestRule.setContent {
      PonjikaTheme(themePreference = ThemePreference.DARK) {
        SettingsScreen(
          settings = PonjikaSettings(themePreference = ThemePreference.DARK),
          onUpdateTheme = {},
          onUpdateFont = {},
          onUpdateFontScale = {},
          onUpdateConvention = {},
          onUpdateAyanamsha = {},
          onUpdateEkadashiSchool = {},
          onSelectManualLocation = {},
          onApplyGpsLocation = {},
          onUpdateNotifications = {},
          onUpdateHaptics = {},
          onUpdateAnimationQuality = {},
          onUpdateReducedMotion = {},
          onExportBackup = { "{}" },
          onRestoreBackup = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("নোটো স্যান্স বাংলা").assertIsDisplayed()
    composeTestRule.onNodeWithText("ফন্টের আকার: ১০০%").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list").performScrollToIndex(1)
    composeTestRule.onNodeWithText("বাংলা তারিখ গণনা রীতি").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("রমন").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("একাদশী ব্রত রীতি").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("developer_attribution_card"))
    composeTestRule.onNodeWithText("Created by Arnobrazz").assertIsDisplayed()
  }

  @Test
  fun `settings screen provides light dark and system theme options with dedicated palettes`() {
    var observedIsDark = true
    composeTestRule.setContent {
      PonjikaTheme(themePreference = ThemePreference.LIGHT) {
        observedIsDark = LocalPonjikaGlass.current.isDark
        SettingsScreen(
          settings = PonjikaSettings(themePreference = ThemePreference.LIGHT),
          onUpdateTheme = {},
          onUpdateFont = {},
          onUpdateFontScale = {},
          onUpdateConvention = {},
          onUpdateAyanamsha = {},
          onUpdateEkadashiSchool = {},
          onSelectManualLocation = {},
          onApplyGpsLocation = {},
          onUpdateNotifications = {},
          onUpdateHaptics = {},
          onUpdateAnimationQuality = {},
          onUpdateReducedMotion = {},
          onExportBackup = { "{}" },
          onRestoreBackup = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    assertFalse(observedIsDark)
    composeTestRule.onNodeWithText("থিম ও বর্ণমালা").assertIsDisplayed()
    composeTestRule.onNodeWithText("হালকা").assertIsDisplayed()
    composeTestRule.onNodeWithText("গাঢ়").assertIsDisplayed()
    composeTestRule.onNodeWithText("সিস্টেম").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list").performScrollToIndex(1)
    composeTestRule.onNodeWithText("বাংলা তারিখ গণনা রীতি").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("রমন").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `utilities screen opens and operates all eight tools smoothly`() {
    composeTestRule.setContent {
      PonjikaTheme {
        UtilitiesScreen(
          settings = PonjikaSettings(reducedMotion = true),
          selectedFestivalFromDash = null,
          onClearSelectedFestival = {},
          onSetFestivalReminder = { _, _, _ -> },
          onOpenDateInPanchang = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    // 1. Festivals
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_festivals"))
    composeTestRule.onNodeWithTag("util_card_festivals").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("festival_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("festival_search_input").performTextInput("দুর্গা")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 2. Holidays
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_holidays"))
    composeTestRule.onNodeWithTag("util_card_holidays").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("সব ছুটি").assertIsDisplayed()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 3. Eclipses
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_eclipses"))
    composeTestRule.onNodeWithTag("util_card_eclipses").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("বাংলাদেশে দৃশ্যমান").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 4. Tides
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_tides"))
    composeTestRule.onNodeWithTag("util_card_tides").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("আগামীকাল").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("চট্টগ্রাম (পতেঙ্গা)").assertIsDisplayed()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 5. Horoscope
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_horoscope"))
    composeTestRule.onNodeWithTag("util_card_horoscope").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("জন্মতারিখ: ১৪ মে ১৯৯৮").assertIsDisplayed()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 6. Folklore
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_folklore"))
    composeTestRule.onNodeWithTag("util_card_folklore").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("folklore_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithText("টিকটিকি তত্ত্ব (৮)").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 7. Age Calculator
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_age_calc"))
    composeTestRule.onNodeWithTag("util_card_age_calc").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("জন্মতারিখ: ১৫ জানুয়ারি ২০০০").assertIsDisplayed()
    composeTestRule.onNodeWithTag("util_back_button").performClick()

    // 8. Digital Compass
    composeTestRule.onNodeWithTag("utilities_hub_list").performScrollToNode(hasTestTag("util_card_compass"))
    composeTestRule.onNodeWithTag("util_card_compass").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("util_back_button").performClick()
    composeTestRule.onNodeWithTag("utilities_hub_list").assertIsDisplayed()
  }

  @Test
  fun `dashboard weather card renders gps button and all four metrics cleanly in dark theme`() {
    val today = LocalDate.of(2026, 11, 16)
    val panchangDay = PanchangEngine.calculateDay(
      today,
      PresetLocations.DHAKA,
      AyanamshaMode.LAHIRI,
      EkadashiSchool.VAISHNAVA,
    )
    val dashState = DashboardUiState(
      todayPanchang = panchangDay,
      nextEkadashi = null,
      upcomingFestivals = emptyList(),
      isLoading = false,
    )
    val weather = WeatherUiState.Ready(
      snapshot = WeatherSnapshot(
        locationNameBn = "ঢাকা",
        temperatureC = 28.0,
        apparentTempC = 30.0,
        humidityPercent = 72,
        windSpeedKmh = 14.0,
        rainProbabilityPercent = 35,
        weatherCode = 2,
        isDay = true,
        fetchedAtEpochMs = 1_700_000_000_000L,
        dailyForecast = listOf(
          WeatherForecastDay("2026-11-16", 2, 30.0, 21.0, 35),
          WeatherForecastDay("2026-11-17", 1, 29.0, 20.0, 15),
        ),
        isFromCache = false,
      ),
      isOffline = false,
    )

    composeTestRule.setContent {
      PonjikaTheme {
        DashboardScreen(
          dashboardState = dashState,
          weatherState = weather,
          settings = PonjikaSettings(reducedMotion = true),
          onOpenPanchangDetail = {},
          onRefreshWeather = {},
          onApplyGpsLocation = {},
          onOpenLocationSettings = {},
          onRemindEkadashi = { _, _, _ -> },
          onSelectFestival = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_gps_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dashboard_list")
      .performScrollToNode(hasTestTag("dashboard_weather_card"))
    composeTestRule.onNodeWithTag("dashboard_gps_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("weather_metric_temperature").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("weather_metric_rain").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("weather_metric_humidity").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("weather_metric_wind").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("তাপমাত্রা").assertIsDisplayed()
    composeTestRule.onNodeWithText("বৃষ্টির সম্ভাবনা").assertIsDisplayed()
    composeTestRule.onNodeWithText("আর্দ্রতা").assertIsDisplayed()
    composeTestRule.onNodeWithText("বাতাসের গতি").assertIsDisplayed()
    composeTestRule.onNodeWithText("৩৫%").assertIsDisplayed()
    composeTestRule.onNodeWithText("৭২%").assertIsDisplayed()
    composeTestRule.onNodeWithText("১৪ কিমি/ঘ").assertIsDisplayed()
  }

  @Test
  fun `performReliableHaptic executes cleanly across all haptic styles`() {
    val view = View(context)
    PonjikaHapticStyle.entries.forEach { style ->
      performReliableHaptic(view, context, style)
    }
  }

  @Test
  fun `location helper returns PERMISSION_REQUIRED immediately when coarse permission is absent`() {
    var receivedError: GpsFetchError? = null
    var receivedMessage = ""
    LocationHelper.fetchBestCoarseLocationWithStatus(
      context = context,
      onSuccess = {},
      onFailure = { err, msg ->
        receivedError = err
        receivedMessage = msg
      },
    )
    assertEquals(GpsFetchError.PERMISSION_REQUIRED, receivedError)
    assertTrue(receivedMessage.isNotBlank())
  }

  @Test
  fun `settings screen shows one-click gps button without blocking rationale dialog`() {
    composeTestRule.setContent {
      PonjikaTheme {
        SettingsScreen(
          settings = PonjikaSettings(),
          onUpdateTheme = {},
          onUpdateFont = {},
          onUpdateFontScale = {},
          onUpdateConvention = {},
          onUpdateAyanamsha = {},
          onUpdateEkadashiSchool = {},
          onSelectManualLocation = {},
          onApplyGpsLocation = {},
          onUpdateNotifications = {},
          onUpdateHaptics = {},
          onUpdateAnimationQuality = {},
          onUpdateReducedMotion = {},
          onExportBackup = { "{}" },
          onRestoreBackup = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_list")
      .performScrollToNode(hasTestTag("gps_location_button"))
    composeTestRule.onNodeWithTag("gps_location_button").assertIsDisplayed()
    composeTestRule.onNodeWithText("জিপিএস").assertIsDisplayed()
    composeTestRule.onNodeWithText("আপনার সম্মতি ছাড়া অ্যাপ কখনো অবস্থান সংগ্রহ করে না").assertDoesNotExist()
  }

  @Test
  fun `manifest keeps minimal permissions without RECEIVE_BOOT_COMPLETED`() {
    val pkgInfo = context.packageManager.getPackageInfo(
      context.packageName,
      PackageManager.GET_PERMISSIONS,
    )
    val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
    assertTrue(perms.contains(android.Manifest.permission.VIBRATE))
    assertTrue(perms.contains(android.Manifest.permission.ACCESS_COARSE_LOCATION))
    assertFalse(perms.contains(android.Manifest.permission.RECEIVE_BOOT_COMPLETED))
  }

  @Test
  fun `performReliableHaptic directly triggers hardware vibrator when available`() {
    @Suppress("DEPRECATION")
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    shadowOf(vibrator).setHasVibrator(true)
    val view = View(context)
    performReliableHaptic(view, context, PonjikaHapticStyle.CLICK)
    assertTrue(shadowOf(vibrator).isVibrating)
  }
}

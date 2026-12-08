package com.example.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.PonjikaApplication
import com.example.data.local.BackupRestoreResult
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReminderEntity
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.AnimationQuality
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.BengaliDate
import com.example.domain.model.BengaliFontOption
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiObservance
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.FestivalObservance
import com.example.domain.model.GeoLocation
import com.example.domain.model.GovernmentHoliday
import com.example.domain.model.JapaProgress
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.PanchangDay
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.ThemePreference
import com.example.domain.model.WeatherUiState
import com.example.domain.panchang.PanchangEngine
import com.example.notifications.NotificationScheduler
import com.example.widget.PonjikaWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class BengaliSpotlightFilter(val labelBn: String) {
  ALL_MONTH("সম্পূর্ণ মাস"),
  SPECIAL_DAYS("বিশেষ দিন সমূহ"),
}

data class CalendarDayCell(
  val gregorianDate: LocalDate,
  val bengaliDate: BengaliDate,
  val isToday: Boolean,
  val isSelected: Boolean,
  val tithiNumber: Int,
  val tithiNameBn: String,
  val isEkadashi: Boolean,
  val isPurnima: Boolean,
  val isAmavasya: Boolean,
  val isSankranti: Boolean,
  val festivals: List<FestivalObservance>,
  val holidays: List<GovernmentHoliday>,
  val illuminationPercent: Int,
) {
  val isSpecialDay: Boolean
    get() = isEkadashi || isPurnima || isAmavasya || isSankranti || festivals.isNotEmpty() || holidays.isNotEmpty()
}

data class DashboardUiState(
  val todayPanchang: PanchangDay? = null,
  val nextEkadashi: Pair<LocalDate, EkadashiObservance>? = null,
  val upcomingFestivals: List<FestivalObservance> = emptyList(),
  val isLoading: Boolean = true,
)

class PonjikaViewModel(application: Application) : AndroidViewModel(application) {

  private val app = application as PonjikaApplication
  private val settingsRepo = app.settingsRepository
  private val ponjikaRepo = app.ponjikaRepository
  private val weatherRepo = app.weatherRepository

  val settings: StateFlow<PonjikaSettings> = settingsRepo.settingsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PonjikaSettings())

  val japaProgress: StateFlow<JapaProgress> = settingsRepo.japaFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JapaProgress())

  val reminders: StateFlow<List<ReminderEntity>> = ponjikaRepo.allReminders
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notes: StateFlow<List<PersonalNoteEntity>> = ponjikaRepo.allNotes
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _dashboardState = MutableStateFlow(DashboardUiState())
  val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

  private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
  val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

  private val _selectedDate = MutableStateFlow(LocalDate.now(ZoneId.of("Asia/Dhaka")))
  val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

  private val _viewedBengaliMonth = MutableStateFlow(Pair(1433, 8)) // updated in init
  val viewedBengaliMonth: StateFlow<Pair<Int, Int>> = _viewedBengaliMonth.asStateFlow()

  private val _bengaliMonthCells = MutableStateFlow<List<CalendarDayCell>>(emptyList())
  val bengaliMonthCells: StateFlow<List<CalendarDayCell>> = _bengaliMonthCells.asStateFlow()

  private val _bengaliMonthLeadingBlanks = MutableStateFlow(0)
  val bengaliMonthLeadingBlanks: StateFlow<Int> = _bengaliMonthLeadingBlanks.asStateFlow()

  private val _spotlightFilter = MutableStateFlow(BengaliSpotlightFilter.ALL_MONTH)
  val spotlightFilter: StateFlow<BengaliSpotlightFilter> = _spotlightFilter.asStateFlow()

  private val _viewedGregorianMonth = MutableStateFlow(YearMonth.now(ZoneId.of("Asia/Dhaka")))
  val viewedGregorianMonth: StateFlow<YearMonth> = _viewedGregorianMonth.asStateFlow()

  private val _gregorianMonthCells = MutableStateFlow<List<CalendarDayCell>>(emptyList())
  val gregorianMonthCells: StateFlow<List<CalendarDayCell>> = _gregorianMonthCells.asStateFlow()

  private val _sheetPanchangDay = MutableStateFlow<PanchangDay?>(null)
  val sheetPanchangDay: StateFlow<PanchangDay?> = _sheetPanchangDay.asStateFlow()

  private val _statusBanner = MutableStateFlow<String?>(null)
  val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

  init {
    viewModelScope.launch {
      val initialSettings = settingsRepo.settingsFlow.first()
      val zone = zoneFor(initialSettings)
      val today = LocalDate.now(zone)
      _selectedDate.value = today
      _viewedGregorianMonth.value = YearMonth.from(today)
      val initialBn = BengaliCalendarEngine.fromGregorian(
        today, initialSettings.calendarConvention, zone, initialSettings.ayanamshaMode
      )
      _viewedBengaliMonth.value = initialBn.year to initialBn.month

      // Reactively rebuild dashboard & grids only when astro/location settings actually change
      launch {
        settings
          .map { Triple(it.selectedLocation, it.ayanamshaMode, it.ekadashiSchool) }
          .distinctUntilChanged()
          .collect { (loc, aya, school) ->
            val cfg = settings.value.copy(
              selectedLocation = loc,
              ayanamshaMode = aya,
              ekadashiSchool = school,
            )
            refreshDashboard(cfg)
          }
      }
      launch {
        settings
          .map { it.selectedLocation }
          .distinctUntilChanged()
          .collect { loc ->
            refreshWeather(loc)
          }
      }
      launch {
        combine(
          settings.map { Triple(it.selectedLocation, it.calendarConvention, Pair(it.ayanamshaMode, it.ekadashiSchool)) }.distinctUntilChanged(),
          _viewedBengaliMonth,
          _selectedDate,
        ) { _, ym, sel ->
          ym to sel
        }.collect { (ym, sel) ->
          rebuildBengaliGrid(settings.value, ym.first, ym.second, sel)
        }
      }
      launch {
        combine(
          settings.map { Triple(it.selectedLocation, it.calendarConvention, Pair(it.ayanamshaMode, it.ekadashiSchool)) }.distinctUntilChanged(),
          _viewedGregorianMonth,
          _selectedDate,
        ) { _, ym, sel ->
          ym to sel
        }.collect { (ym, sel) ->
          rebuildGregorianGrid(settings.value, ym, sel)
        }
      }
    }
  }

  private fun zoneFor(cfg: PonjikaSettings): ZoneId =
    runCatching { ZoneId.of(cfg.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }

  private suspend fun refreshDashboard(cfg: PonjikaSettings) = withContext(Dispatchers.Default) {
    val today = LocalDate.now(zoneFor(cfg))
    val panchang = PanchangEngine.calculateDay(today, cfg.selectedLocation, cfg.ayanamshaMode, cfg.ekadashiSchool)
    val nextEk = PanchangEngine.findNextEkadashi(today, cfg.selectedLocation, cfg.ayanamshaMode, cfg.ekadashiSchool)
    val upcoming = FestivalDatabase.upcomingFestivals(today, 8)
    _dashboardState.value = DashboardUiState(
      todayPanchang = panchang,
      nextEkadashi = nextEk,
      upcomingFestivals = upcoming,
      isLoading = false,
    )
  }

  private var weatherJob: Job? = null

  fun refreshWeather(location: GeoLocation = settings.value.selectedLocation) {
    weatherJob?.cancel()
    weatherJob = viewModelScope.launch {
      _weatherState.value = WeatherUiState.Loading
      _weatherState.value = weatherRepo.fetchWeather(location)
    }
  }

  private suspend fun rebuildBengaliGrid(
    cfg: PonjikaSettings,
    bnYear: Int,
    bnMonth: Int,
    selected: LocalDate,
  ) = withContext(Dispatchers.Default) {
    val zone = zoneFor(cfg)
    val today = LocalDate.now(zone)
    val daysCount = BengaliCalendarEngine.daysInMonth(
      bnYear, bnMonth, cfg.calendarConvention, zone, cfg.ayanamshaMode
    )
    val firstGregorian = BengaliCalendarEngine.toGregorian(
      bnYear, bnMonth, 1, cfg.calendarConvention, zone, cfg.ayanamshaMode
    )
    // Sunday-first grid: Sunday=0, Monday=1 .. Saturday=6
    val leading = firstGregorian.dayOfWeek.value % 7
    val list = buildList(daysCount) {
      for (d in 1..daysCount) {
        val gDate = firstGregorian.plusDays((d - 1).toLong())
        add(buildCell(gDate, today, selected, cfg, zone))
      }
    }
    _bengaliMonthLeadingBlanks.value = leading
    _bengaliMonthCells.value = list
  }

  private suspend fun rebuildGregorianGrid(
    cfg: PonjikaSettings,
    ym: YearMonth,
    selected: LocalDate,
  ) = withContext(Dispatchers.Default) {
    val zone = zoneFor(cfg)
    val today = LocalDate.now(zone)
    val len = ym.lengthOfMonth()
    val list = buildList(len) {
      for (d in 1..len) {
        val gDate = ym.atDay(d)
        add(buildCell(gDate, today, selected, cfg, zone))
      }
    }
    _gregorianMonthCells.value = list
  }

  private fun buildCell(
    gDate: LocalDate,
    today: LocalDate,
    selected: LocalDate,
    cfg: PonjikaSettings,
    zone: ZoneId,
  ): CalendarDayCell {
    val pDay = PanchangEngine.calculateDay(gDate, cfg.selectedLocation, cfg.ayanamshaMode, cfg.ekadashiSchool)
    val bnDate = if (cfg.calendarConvention == CalendarConvention.TRADITIONAL_SOLAR) {
      pDay.bengaliSolarDate
    } else {
      pDay.bengaliCivilDate
    }
    val fests = FestivalDatabase.festivalsForDate(gDate)
    val hols = BangladeshHolidayDatabase.holidaysForDate(gDate)
    return CalendarDayCell(
      gregorianDate = gDate,
      bengaliDate = bnDate,
      isToday = gDate == today,
      isSelected = gDate == selected,
      tithiNumber = pDay.tithi.number,
      tithiNameBn = pDay.tithi.nameBn,
      isEkadashi = pDay.ekadashiObservance?.isFastingDay == true,
      isPurnima = pDay.tithi.isPurnima,
      isAmavasya = pDay.tithi.isAmavasya,
      isSankranti = pDay.isSankranti,
      festivals = fests,
      holidays = hols,
      illuminationPercent = pDay.sunMoon.lunarIlluminationPercent,
    )
  }

  fun setSpotlightFilter(filter: BengaliSpotlightFilter) {
    _spotlightFilter.value = filter
  }

  fun shiftBengaliMonth(delta: Int) {
    val (y, m) = _viewedBengaliMonth.value
    val zeroIndexed = (y * 12 + (m - 1)) + delta
    val newY = zeroIndexed.floorDiv(12)
    val newM = zeroIndexed.mod(12) + 1
    _viewedBengaliMonth.value = newY to newM
  }

  fun jumpBengaliTo(year: Int, month: Int) {
    _viewedBengaliMonth.value = year to month.coerceIn(1, 12)
  }

  fun shiftGregorianMonth(delta: Long) {
    _viewedGregorianMonth.value = _viewedGregorianMonth.value.plusMonths(delta)
  }

  fun jumpGregorianTo(ym: YearMonth) {
    _viewedGregorianMonth.value = ym
  }

  fun jumpAllToToday() {
    val cfg = settings.value
    val zone = zoneFor(cfg)
    val today = LocalDate.now(zone)
    _selectedDate.value = today
    _viewedGregorianMonth.value = YearMonth.from(today)
    val bn = BengaliCalendarEngine.fromGregorian(today, cfg.calendarConvention, zone, cfg.ayanamshaMode)
    _viewedBengaliMonth.value = bn.year to bn.month
  }

  fun selectDateAndSync(date: LocalDate, openDetailSheet: Boolean = true) {
    val cfg = settings.value
    val zone = zoneFor(cfg)
    _selectedDate.value = date
    _viewedGregorianMonth.value = YearMonth.from(date)
    val bn = BengaliCalendarEngine.fromGregorian(date, cfg.calendarConvention, zone, cfg.ayanamshaMode)
    _viewedBengaliMonth.value = bn.year to bn.month
    if (openDetailSheet) {
      openPanchangSheet(date)
    }
  }

  fun openPanchangSheet(date: LocalDate) {
    viewModelScope.launch(Dispatchers.Default) {
      val cfg = settings.value
      _sheetPanchangDay.value = PanchangEngine.calculateDay(
        date, cfg.selectedLocation, cfg.ayanamshaMode, cfg.ekadashiSchool
      )
    }
  }

  fun closePanchangSheet() {
    _sheetPanchangDay.value = null
  }

  fun saveNoteForDate(date: LocalDate, text: String) {
    viewModelScope.launch {
      ponjikaRepo.saveNote(date.toString(), text)
      _statusBanner.value = if (text.isBlank()) "নোট মুছে ফেলা হয়েছে" else "নোট সংরক্ষিত হয়েছে"
    }
  }

  fun deleteNoteForDate(dateIso: String) {
    viewModelScope.launch {
      ponjikaRepo.deleteNote(dateIso)
      _statusBanner.value = "নোট মুছে ফেলা হয়েছে"
    }
  }

  fun deleteReminderById(id: String) {
    viewModelScope.launch {
      ponjikaRepo.deleteReminder(id)
      NotificationScheduler.rescheduleAll(app, settings.value)
      _statusBanner.value = "রিমাইন্ডার মুছে ফেলা হয়েছে"
    }
  }

  fun toggleReminderEnabled(reminder: ReminderEntity) {
    viewModelScope.launch {
      ponjikaRepo.saveReminder(reminder.copy(isEnabled = !reminder.isEnabled))
      NotificationScheduler.rescheduleAll(app, settings.value)
    }
  }

  fun toggleReminderForDate(date: LocalDate, titleBn: String, messageBn: String) {
    viewModelScope.launch {
      val dateIso = date.toString()
      val existing = reminders.value.firstOrNull { it.dateIso == dateIso }
      if (existing != null) {
        ponjikaRepo.deleteReminder(existing.id)
        _statusBanner.value = "রিমাইন্ডার বাতিল করা হয়েছে"
      } else {
        val prefs = settings.value.notifications
        ponjikaRepo.saveReminder(
          ReminderEntity(
            id = "custom_$dateIso",
            titleBn = titleBn,
            messageBn = messageBn,
            dateIso = dateIso,
            hour = prefs.reminderHour,
            minute = prefs.reminderMinute,
            category = "CUSTOM",
          )
        )
        _statusBanner.value = "রিমাইন্ডার সেট হয়েছে"
      }
      NotificationScheduler.rescheduleAll(app, settings.value)
    }
  }

  fun incrementJapaBead() {
    viewModelScope.launch {
      settingsRepo.updateJapaProgress { cur ->
        val next = cur.currentBeads + 1
        if (next >= cur.targetPerMala) {
          cur.copy(
            currentBeads = 0,
            completedMalas = cur.completedMalas + 1,
            lifetimeBeads = cur.lifetimeBeads + 1,
          )
        } else {
          cur.copy(
            currentBeads = next,
            lifetimeBeads = cur.lifetimeBeads + 1,
          )
        }
      }
    }
  }

  fun resetCurrentMala() {
    viewModelScope.launch {
      settingsRepo.updateJapaProgress { it.copy(currentBeads = 0) }
    }
  }

  fun setJapaTarget(target: Int) {
    viewModelScope.launch {
      settingsRepo.updateJapaProgress {
        val safeTarget = target.coerceIn(9, 1008)
        it.copy(targetPerMala = safeTarget, currentBeads = it.currentBeads % safeTarget)
      }
    }
  }

  fun showStatusMessage(message: String) {
    _statusBanner.value = message
  }

  fun clearStatusBanner() {
    _statusBanner.value = null
  }

  // --- Settings Mutations ---

  fun setHasSeenOnboarding(seen: Boolean = true) = updateCfg { it.copy(hasSeenOnboarding = seen) }
  fun updateTheme(pref: ThemePreference) = updateCfg { it.copy(themePreference = pref) }
  fun updateFont(font: BengaliFontOption) = updateCfg { it.copy(bengaliFont = font) }
  fun updateFontScale(scale: Float) = updateCfg { it.copy(fontScale = scale.coerceIn(0.85f, 1.3f)) }
  fun updateConvention(conv: CalendarConvention) = updateCfg(refreshWidget = true) { it.copy(calendarConvention = conv) }
  fun updateAyanamsha(mode: AyanamshaMode) = updateCfg(refreshWidget = true) { it.copy(ayanamshaMode = mode) }
  fun updateEkadashiSchool(school: EkadashiSchool) = updateCfg(rescheduleNotifs = true) { it.copy(ekadashiSchool = school) }
  fun updateHaptics(enabled: Boolean) = updateCfg { it.copy(hapticsEnabled = enabled) }
  fun updateAnimationQuality(q: AnimationQuality) = updateCfg { it.copy(animationQuality = q) }
  fun updateReducedMotion(reduced: Boolean) = updateCfg { it.copy(reducedMotion = reduced) }

  fun selectManualLocation(loc: GeoLocation) = updateCfg(rescheduleNotifs = true, refreshWidget = true) {
    it.copy(selectedLocation = loc, useGpsLocation = false)
  }

  fun applyGpsCoordinates(location: Location) {
    viewModelScope.launch {
      val gpsLoc = com.example.data.location.LocationHelper.resolvePlaceNameBn(
        context = app,
        latitude = location.latitude,
        longitude = location.longitude,
      )
      settingsRepo.updateSettings {
        it.copy(selectedLocation = gpsLoc, useGpsLocation = true)
      }
      val latest = settingsRepo.settingsFlow.first()
      NotificationScheduler.rescheduleAll(app, latest)
      PonjikaWidgetProvider.refreshAllWidgets(app)
      _statusBanner.value = "জিপিএস অবস্থান আপডেট হয়েছে: ${gpsLoc.nameBn}"
    }
  }

  fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences) =
    updateCfg(rescheduleNotifs = true) { it.copy(notifications = transform(it.notifications)) }

  private fun updateCfg(
    rescheduleNotifs: Boolean = false,
    refreshWidget: Boolean = false,
    transform: (PonjikaSettings) -> PonjikaSettings,
  ) {
    viewModelScope.launch {
      settingsRepo.updateSettings(transform)
      val latest = settingsRepo.settingsFlow.first()
      if (rescheduleNotifs) {
        NotificationScheduler.rescheduleAll(app, latest)
      }
      if (refreshWidget) {
        PonjikaWidgetProvider.refreshAllWidgets(app)
      }
    }
  }

  suspend fun exportBackupJson(): String = ponjikaRepo.exportBackupJson()

  fun restoreBackupJson(rawJson: String) {
    viewModelScope.launch {
      when (val res = ponjikaRepo.restoreBackupJson(rawJson)) {
        is BackupRestoreResult.Success -> {
          val latest = settingsRepo.settingsFlow.first()
          NotificationScheduler.rescheduleAll(app, latest)
          PonjikaWidgetProvider.refreshAllWidgets(app)
          _statusBanner.value = "পুনরুদ্ধার সফল: ${res.remindersRestored}টি রিমাইন্ডার ও ${res.notesRestored}টি নোট ফিরে এসেছে।"
        }
        is BackupRestoreResult.Failure -> {
          _statusBanner.value = res.errorBn
        }
      }
    }
  }
}

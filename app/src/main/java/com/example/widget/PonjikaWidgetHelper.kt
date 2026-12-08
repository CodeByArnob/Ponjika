package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsRepository
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.CalendarConvention
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.domain.panchang.PanchangEngine
import com.example.notifications.NotificationScheduler
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

data class WidgetSnapshot(
  val weekdaySeasonBn: String,
  val bengaliDateFullBn: String,
  val bengaliDateShortBn: String,
  val gregorianDateBn: String,
  val tithiLineBn: String,
  val compactTithiBn: String,
  val festivalLineBn: String,
  val zoneId: ZoneId,
)

/**
 * Shared computation & update coordinator for both standard 4x2 and compact 2x1 Ponjika widgets.
 */
object PonjikaWidgetHelper {

  const val ACTION_MIDNIGHT_REFRESH = "com.example.widget.ACTION_MIDNIGHT_REFRESH"
  const val ACTION_MANUAL_REFRESH = "com.example.widget.ACTION_MANUAL_REFRESH"

  suspend fun buildTodaySnapshot(context: Context): WidgetSnapshot {
    val settings = SettingsRepository(context).settingsFlow.first()
    val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }
      .getOrElse { ZoneId.of("Asia/Dhaka") }
    val today = LocalDate.now(zone)
    val day = PanchangEngine.calculateDay(
      today,
      settings.selectedLocation,
      settings.ayanamshaMode,
      settings.ekadashiSchool,
    )
    val bengali = if (settings.calendarConvention == CalendarConvention.TRADITIONAL_SOLAR) {
      day.bengaliSolarDate
    } else {
      day.bengaliCivilDate
    }
    val gregorianText = "${today.dayOfMonth.toBengaliDigits()} ${today.month.toBengaliName()} ${today.year.toBengaliDigits()}"
    val tithiText = "তিথি: ${day.tithi.nameBn} (${day.tithi.paksha.nameBn}) · ${day.nakshatra.nameBn}"
    val nextFest = FestivalDatabase.upcomingFestivals(today, 1).firstOrNull()
    val festText = if (nextFest != null) {
      "আসন্ন: ${nextFest.nameBn} (${nextFest.date.dayOfMonth.toBengaliDigits()} ${nextFest.date.month.toBengaliName()})"
    } else {
      "ঋতু: ${bengali.season.nameBn} · ${settings.selectedLocation.nameBn}"
    }

    return WidgetSnapshot(
      weekdaySeasonBn = "${bengali.weekdayBn} · ${bengali.season.nameBn}",
      bengaliDateFullBn = bengali.formattedFullBn(),
      bengaliDateShortBn = bengali.formattedShortBn(),
      gregorianDateBn = gregorianText,
      tithiLineBn = tithiText,
      compactTithiBn = "${day.tithi.nameBn} · ${day.nakshatra.nameBn}",
      festivalLineBn = festText,
      zoneId = zone,
    )
  }

  private fun mainLaunchPendingIntent(context: Context): PendingIntent {
    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
      context,
      5001,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun manualRefreshPendingIntent(context: Context, targetClass: Class<*>): PendingIntent {
    val refreshIntent = Intent(context, targetClass).apply {
      action = ACTION_MANUAL_REFRESH
    }
    return PendingIntent.getBroadcast(
      context,
      5002 + targetClass.simpleName.hashCode(),
      refreshIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  suspend fun refreshAllWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val standardIds = manager.getAppWidgetIds(ComponentName(context, PonjikaWidgetProvider::class.java))
    val compactIds = manager.getAppWidgetIds(ComponentName(context, PonjikaCompactWidgetProvider::class.java))
    if (standardIds.isEmpty() && compactIds.isEmpty()) return

    val snap = buildTodaySnapshot(context)
    if (standardIds.isNotEmpty()) {
      updateStandardWidgets(context, manager, standardIds, snap)
    }
    if (compactIds.isNotEmpty()) {
      updateCompactWidgets(context, manager, compactIds, snap)
    }
    NotificationScheduler.scheduleDailyWidgetMidnightRefresh(context, snap.zoneId)
  }

  fun updateStandardWidgets(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
    snap: WidgetSnapshot,
  ) {
    val launchPi = mainLaunchPendingIntent(context)
    val refreshPi = manualRefreshPendingIntent(context, PonjikaWidgetProvider::class.java)
    for (widgetId in appWidgetIds) {
      val views = RemoteViews(context.packageName, R.layout.widget_ponjika).apply {
        setTextViewText(R.id.widget_weekday_season, snap.weekdaySeasonBn)
        setTextViewText(R.id.widget_bengali_date, snap.bengaliDateFullBn)
        setTextViewText(R.id.widget_gregorian_date, snap.gregorianDateBn)
        setTextViewText(R.id.widget_tithi_line, snap.tithiLineBn)
        setTextViewText(R.id.widget_festival_line, snap.festivalLineBn)
        setOnClickPendingIntent(R.id.widget_root, launchPi)
        setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPi)
      }
      appWidgetManager.updateAppWidget(widgetId, views)
    }
  }

  fun updateCompactWidgets(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
    snap: WidgetSnapshot,
  ) {
    val launchPi = mainLaunchPendingIntent(context)
    val refreshPi = manualRefreshPendingIntent(context, PonjikaCompactWidgetProvider::class.java)
    for (widgetId in appWidgetIds) {
      val views = RemoteViews(context.packageName, R.layout.widget_ponjika_compact).apply {
        setTextViewText(R.id.widget_compact_weekday, snap.weekdaySeasonBn)
        setTextViewText(R.id.widget_compact_bengali_date, snap.bengaliDateShortBn)
        setTextViewText(R.id.widget_compact_tithi, snap.compactTithiBn)
        setOnClickPendingIntent(R.id.widget_compact_root, launchPi)
        setOnClickPendingIntent(R.id.widget_compact_refresh_btn, refreshPi)
      }
      appWidgetManager.updateAppWidget(widgetId, views)
    }
  }
}

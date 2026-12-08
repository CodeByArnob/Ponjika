package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.local.PonjikaDatabase
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.domain.panchang.PanchangEngine
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object NotificationScheduler {

  const val CHANNEL_PANCHANG = "ponjika_panchang_reminders"
  const val CHANNEL_FESTIVALS = "ponjika_festival_alerts"

  const val EXTRA_NOTIF_ID = "extra_notif_id"
  const val EXTRA_TITLE = "extra_title"
  const val EXTRA_BODY = "extra_body"
  const val EXTRA_CHANNEL = "extra_channel"

  private const val PREF_SLOTS = "ponjika_scheduled_alarm_slots"
  private const val KEY_ACTIVE_SLOTS = "active_slots"
  private const val MAX_AUTO_ALARMS = 8

  /**
   * Formats a given time into authentic Bangladeshi time format with period prefix
   * (ভোর/সকাল/দুপুর/বিকেল/সন্ধ্যা/রাত) and Bengali numerals.
   */
  fun formatBangladeshiTime(hour: Int, minute: Int): String {
    val prefix = when (hour) {
      in 4..5 -> "ভোর "
      in 6..11 -> "সকাল "
      in 12..15 -> "দুপুর "
      in 16..17 -> "বিকেল "
      in 18..19 -> "সন্ধ্যা "
      else -> "রাত "
    }
    val h12 = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    val h12Str = h12.toString().padStart(2, '0')
    val minStr = minute.toString().padStart(2, '0')
    return "$prefix${h12Str.toBengaliDigits()}:${minStr.toBengaliDigits()}"
  }

  fun formatBangladeshiTime(time: LocalTime): String = formatBangladeshiTime(time.hour, time.minute)

  fun formatBangladeshiTime(zdt: ZonedDateTime): String = formatBangladeshiTime(zdt.toLocalTime())

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val panchangChannel = NotificationChannel(
        CHANNEL_PANCHANG,
        "দৈনিক পঞ্জিকা ও একাদশী",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "একাদশী, পারণ, পূর্ণিমা, অমাবস্যা ও দৈনিক তিথি অনুস্মারক"
      }
      val festivalChannel = NotificationChannel(
        CHANNEL_FESTIVALS,
        "হিন্দু উৎসব ও সরকারি ছুটি",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "দুর্গাপূজা, শ্যামাপূজা, সরস্বতী পূজা ও বাংলাদেশের সরকারি ছুটির বিজ্ঞপ্তি"
      }
      manager.createNotificationChannel(panchangChannel)
      manager.createNotificationChannel(festivalChannel)
    }
  }

  suspend fun rescheduleAll(context: Context, settings: PonjikaSettings) {
    ensureChannels(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val prefsStore = context.getSharedPreferences(PREF_SLOTS, Context.MODE_PRIVATE)
    val previousSlots = prefsStore.getStringSet(KEY_ACTIVE_SLOTS, emptySet()).orEmpty()
    previousSlots.mapNotNull { it.toIntOrNull() }.forEach { slot ->
      cancelAlarm(context, alarmManager, slot)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val hasPerm = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!hasPerm) {
        prefsStore.edit().putStringSet(KEY_ACTIVE_SLOTS, emptySet()).apply()
        return
      }
    }

    val prefs = settings.notifications
    val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }
      .getOrElse { ZoneId.of("Asia/Dhaka") }
    val today = LocalDate.now(zone)
    val nowMs = System.currentTimeMillis()
    val scheduledSlots = mutableSetOf<String>()

    if (prefs.masterEnabled) {
      var slot = 1000
      for (offset in 0..10) {
        if (scheduledSlots.size >= MAX_AUTO_ALARMS) break
        val date = today.plusDays(offset.toLong())
        val triggerTime = date.atTime(prefs.reminderHour, prefs.reminderMinute).atZone(zone)
        val triggerMs = triggerTime.toInstant().toEpochMilli()

        val day = PanchangEngine.calculateDay(
          date,
          settings.selectedLocation,
          settings.ayanamshaMode,
          settings.ekadashiSchool,
        )

        val ek = day.ekadashiObservance
        if (ek != null && ek.isFastingDay && prefs.ekadashiEveReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          val eveTriggerMs = date.minusDays(1).atTime(20, 0).atZone(zone).toInstant().toEpochMilli()
          if (eveTriggerMs > nowMs + 10_000L) {
            val eveTimeFormatted = formatBangladeshiTime(20, 0)
            scheduleAlarm(
              context, alarmManager, slot, eveTriggerMs,
              "আগামীকাল পবিত্র ${ek.ekadashiNameBn}",
              "দশমী রাত্রে সাত্ত্বিক আহার ও সংযম রাখুন — আগামীকাল একাদশী ব্রত ($eveTimeFormatted BST)।",
              CHANNEL_PANCHANG,
            )
            scheduledSlots += (slot++).toString()
          }
        }

        if (triggerMs <= nowMs + 10_000L) continue

        val notifTimeFormatted = formatBangladeshiTime(prefs.reminderHour, prefs.reminderMinute)

        if (ek != null && ek.isFastingDay && prefs.ekadashiReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          scheduleAlarm(
            context, alarmManager, slot, triggerMs,
            "আজ পবিত্র ${ek.ekadashiNameBn}",
            "${day.bengaliCivilDate.formattedShortBn()} · ${ek.significanceBn} ($notifTimeFormatted BST)",
            CHANNEL_PANCHANG,
          )
          scheduledSlots += (slot++).toString()
        } else if (ek != null && ek.isParanaDay && prefs.paranaReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          val paranaBody = if (ek.paranaStart != null && ek.paranaEnd != null) {
            val startBn = formatBangladeshiTime(ek.paranaStart.withZoneSameInstant(zone))
            val endBn = formatBangladeshiTime(ek.paranaEnd.withZoneSameInstant(zone))
            "ব্রত পারণ সময়: $startBn থেকে $endBn (বাংলাদেশ সময়)"
          } else {
            "সকালের নির্ধারিত সময়ে ব্রত পারণ সম্পন্ন করুন ($notifTimeFormatted BST)।"
          }
          scheduleAlarm(
            context, alarmManager, slot, triggerMs,
            "আজ একাদশী পারণ (${ek.ekadashiNameBn})",
            paranaBody,
            CHANNEL_PANCHANG,
          )
          scheduledSlots += (slot++).toString()
        } else if ((day.tithi.isPurnima || day.tithi.isAmavasya) && prefs.purnimaAmavasyaReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          val tithiTitle = if (day.tithi.isPurnima) "আজ ${day.lunarMasaBn} পূর্ণিমা" else "আজ ${day.lunarMasaBn} অমাবস্যা"
          val tithiEndBn = formatBangladeshiTime(day.tithi.endTime.withZoneSameInstant(zone))
          scheduleAlarm(
            context, alarmManager, slot, triggerMs,
            tithiTitle,
            "${day.bengaliCivilDate.formattedShortBn()} · তিথি সমাপ্তি: $tithiEndBn (বাংলাদেশ সময়)",
            CHANNEL_PANCHANG,
          )
          scheduledSlots += (slot++).toString()
        }

        if (prefs.majorFestivalReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          FestivalDatabase.festivalsForDate(date).firstOrNull()?.let { fest ->
            scheduleAlarm(
              context, alarmManager, slot, triggerMs,
              "শুভ ${fest.nameBn}",
              "${fest.shortNoteBn} · $notifTimeFormatted BST",
              CHANNEL_FESTIVALS,
            )
            scheduledSlots += (slot++).toString()
          }
        }

        if (prefs.holidayReminder && scheduledSlots.size < MAX_AUTO_ALARMS) {
          BangladeshHolidayDatabase.holidaysForDate(date).firstOrNull()?.let { hol ->
            scheduleAlarm(
              context, alarmManager, slot, triggerMs,
              "সরকারি ছুটি: ${hol.nameBn}",
              "${hol.type.labelBn} · ${day.bengaliCivilDate.formattedShortBn()}",
              CHANNEL_FESTIVALS,
            )
            scheduledSlots += (slot++).toString()
          }
        }

        if (prefs.dailyPanchangMorning && offset <= 1 && scheduledSlots.size < MAX_AUTO_ALARMS) {
          val sunriseBn = formatBangladeshiTime(day.sunMoon.sunrise.withZoneSameInstant(zone))
          val tithiEndBn = formatBangladeshiTime(day.tithi.endTime.withZoneSameInstant(zone))
          scheduleAlarm(
            context, alarmManager, slot, triggerMs,
            "পঞ্জিকা: ${day.bengaliCivilDate.formattedShortBn()} (বাংলাদেশ সময়)",
            "সূর্যোদয়: $sunriseBn · ${day.tithi.nameBn} (সমাপ্তি $tithiEndBn)",
            CHANNEL_PANCHANG,
          )
          scheduledSlots += (slot++).toString()
        }
      }
    }

    // Schedule user custom reminders stored in Room
    val customReminders = PonjikaDatabase.getInstance(context).reminderDao().getAllEnabled()
    customReminders.take(10).forEachIndexed { idx, rem ->
      val d = runCatching { LocalDate.parse(rem.dateIso) }.getOrNull() ?: return@forEachIndexed
      val triggerMs = d.atTime(rem.hour, rem.minute).atZone(zone).toInstant().toEpochMilli()
      if (triggerMs > nowMs + 5_000L) {
        val code = 2000 + idx
        val customTimeFormatted = formatBangladeshiTime(rem.hour, rem.minute)
        scheduleAlarm(
          context,
          alarmManager,
          code,
          triggerMs,
          rem.titleBn,
          "${rem.messageBn.ifBlank { "পঞ্জিকা ব্যক্তিগত অনুস্মারক" }} · সময়: $customTimeFormatted BST",
          CHANNEL_FESTIVALS,
        )
        scheduledSlots += code.toString()
      }
    }

    prefsStore.edit().putStringSet(KEY_ACTIVE_SLOTS, scheduledSlots).apply()
  }

  private fun scheduleAlarm(
    context: Context,
    alarmManager: AlarmManager,
    requestCode: Int,
    triggerAtMs: Long,
    title: String,
    body: String,
    channelId: String,
  ) {
    val intent = Intent(context, PonjikaAlarmReceiver::class.java).apply {
      putExtra(EXTRA_NOTIF_ID, requestCode)
      putExtra(EXTRA_TITLE, title)
      putExtra(EXTRA_BODY, body)
      putExtra(EXTRA_CHANNEL, channelId)
    }
    val pi = PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
  }

  private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
    val intent = Intent(context, PonjikaAlarmReceiver::class.java)
    val pi = PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
    )
    if (pi != null) {
      alarmManager.cancel(pi)
      pi.cancel()
    }
  }

  fun scheduleDailyWidgetMidnightRefresh(context: Context, zoneId: ZoneId) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val nextMidnight = LocalDate.now(zoneId).plusDays(1).atTime(0, 1).atZone(zoneId)
    val intent = Intent(context, com.example.widget.PonjikaWidgetProvider::class.java).apply {
      action = com.example.widget.PonjikaWidgetProvider.ACTION_MIDNIGHT_REFRESH
    }
    val pi = PendingIntent.getBroadcast(
      context,
      9001,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    alarmManager.set(
      AlarmManager.RTC,
      nextMidnight.toInstant().toEpochMilli(),
      pi,
    )
  }
}

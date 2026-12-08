package com.example.domain.panchang

import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.CalendarConvention
import com.example.domain.model.GeoLocation
import com.example.domain.model.PanchangDay
import com.example.domain.model.formatBengaliDateTime
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.formatBengaliTimeRange
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName

/**
 * Single formatter for sharing or copying daily Panchang cards cleanly via Android Sharesheet or Clipboard.
 */
object PanchangShareFormatter {

  fun formatSummary(
    day: PanchangDay,
    location: GeoLocation,
    convention: CalendarConvention,
  ): String {
    val bnDate = if (convention == CalendarConvention.TRADITIONAL_SOLAR) {
      day.bengaliSolarDate
    } else {
      day.bengaliCivilDate
    }
    val gDateBn = "${day.gregorianDate.dayOfMonth.toBengaliDigits()} ${day.gregorianDate.month.toBengaliName()} ${day.gregorianDate.year.toBengaliDigits()}"
    val festivals = FestivalDatabase.festivalsForDate(day.gregorianDate)
    val holidays = BangladeshHolidayDatabase.holidaysForDate(day.gregorianDate)

    return buildString {
      appendLine("পঞ্জিকা — আজকের দিনপঞ্জি (${location.nameBn})")
      appendLine("━━━━━━━━━━━━━━━━")
      appendLine("বাংলা: ${bnDate.formattedFullBn()} (${bnDate.weekdayBn}, ${bnDate.season.nameBn})")
      appendLine("ইংরেজী: $gDateBn")
      appendLine("চান্দ্র মাস: ${day.lunarMasaBn} (${day.tithi.paksha.nameBn})")
      appendLine("তিথি: ${day.tithi.nameBn} (সমাপ্তি ${day.tithi.endTime.formatBengaliDateTime()})")
      appendLine("নক্ষত্র: ${day.nakshatra.nameBn} · যোগ: ${day.yoga.nameBn} · করণ: ${day.karana.nameBn}")
      appendLine("রাশি: ${day.moonRashi.symbol} ${day.moonRashi.nameBn} (চন্দ্র)")
      appendLine("সূর্যোদয়: ${day.sunMoon.sunrise.formatBengaliTime()} · সূর্যাস্ত: ${day.sunMoon.sunset.formatBengaliTime()}")
      appendLine("শুভ অমৃতযোগ: ${formatBengaliTimeRange(day.amritaYoga.start, day.amritaYoga.end)}")
      appendLine("অভিজিৎ মুহূর্ত: ${formatBengaliTimeRange(day.abhijitMuhurta.start, day.abhijitMuhurta.end)}")
      appendLine("রাহুকাল (বর্জনীয়): ${formatBengaliTimeRange(day.rahuKaal.start, day.rahuKaal.end)}")
      day.ekadashiObservance?.let { ek ->
        if (ek.isFastingDay) {
          appendLine("একাদশী: ${ek.ekadashiNameBn}")
        } else if (ek.isParanaDay && ek.paranaStart != null && ek.paranaEnd != null) {
          appendLine("পারণ: ${formatBengaliTimeRange(ek.paranaStart, ek.paranaEnd)}")
        }
      }
      if (festivals.isNotEmpty()) {
        appendLine("উৎসব: ${festivals.joinToString(", ") { it.nameBn }}")
      }
      if (holidays.isNotEmpty()) {
        appendLine("সরকারি ছুটি: ${holidays.joinToString(", ") { it.nameBn }}")
      }
      append("— পঞ্জিকা (Ponjika)")
    }
  }
}

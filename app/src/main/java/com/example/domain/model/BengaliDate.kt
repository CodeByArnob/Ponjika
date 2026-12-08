package com.example.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.ZonedDateTime

enum class CalendarConvention(val displayNameBn: String, val displayNameEn: String) {
  BANGLADESH_REVISED("বাংলা একাডেমি (সংশোধিত সরকারি)", "Bangladesh Revised (Bangla Academy)"),
  TRADITIONAL_SOLAR("সনাতন পঞ্জিকা (সূর্যসংক্রান্তি)", "Traditional Solar (Sankranti)"),
}

enum class BengaliSeason(
  val nameBn: String,
  val nameEn: String,
  val subtitleBn: String,
) {
  GRISHMA("গ্রীষ্ম", "Grishma (Summer)", "তপ্ত রোদ ও বৈশাখী হাওয়া"),
  BARSHA("বর্ষা", "Barsha (Monsoon)", "মেঘমল্লার ও শ্রাবণ ধারা"),
  SHARAT("শরৎ", "Sharat (Autumn)", "নীল আকাশ ও কাশফুলের দোলা"),
  HEMANTA("হেমন্ত", "Hemanta (Late Autumn)", "নবান্ন ও সোনালি ধানের আভা"),
  SHEET("শীত", "Sheet (Winter)", "কুয়াশাচ্ছন্ন ভোর ও শিশিরবিন্দু"),
  BASANTA("বসন্ত", "Basanta (Spring)", "পলাশ-শিমুল ও দখিনা বাতাস");

  companion object {
    fun fromMonthIndex(monthIndex: Int): BengaliSeason =
      when (monthIndex) {
        1, 2 -> GRISHMA
        3, 4 -> BARSHA
        5, 6 -> SHARAT
        7, 8 -> HEMANTA
        9, 10 -> SHEET
        else -> BASANTA
      }
  }
}

data class BengaliDate(
  val year: Int,
  val month: Int, // 1..12 (1 = Boishakh .. 12 = Chaitra)
  val day: Int,   // 1..32
  val gregorianDate: LocalDate,
  val convention: CalendarConvention,
) {
  val monthNameBn: String get() = BENGALI_MONTHS_BN[month - 1]
  val monthShortNameBn: String get() = BENGALI_MONTHS_SHORT_BN[month - 1]
  val monthNameEn: String get() = BENGALI_MONTHS_EN[month - 1]
  val season: BengaliSeason get() = BengaliSeason.fromMonthIndex(month)
  val weekdayBn: String get() = gregorianDate.dayOfWeek.toBengaliName()
  val weekdayShortBn: String get() = gregorianDate.dayOfWeek.toBengaliShortName()
  val dayBn: String get() = day.toBengaliDigits()
  val yearBn: String get() = year.toBengaliDigits()

  fun formattedFullBn(): String = "$dayBn $monthNameBn $yearBn বঙ্গাব্দ"
  fun formattedShortBn(): String = "$dayBn $monthNameBn"
  fun formattedShortEn(): String = "$day $monthNameEn $year BS"

  companion object {
    val BENGALI_MONTHS_BN = listOf(
      "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
      "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    // Clean, ligature-safe abbreviations that never slice through Bengali conjuncts
    val BENGALI_MONTHS_SHORT_BN = listOf(
      "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
      "কার্তিক", "অগ্রহ.", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    val BENGALI_MONTHS_EN = listOf(
      "Boishakh", "Joishtho", "Asharh", "Srabon", "Bhadro", "Ashwin",
      "Kartik", "Agrahayan", "Poush", "Magh", "Phalgun", "Chaitra"
    )

    val WEEKDAYS_SUN_FIRST_BN = listOf(
      "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"
    )
  }
}

private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun Int.toBengaliDigits(): String {
  val str = this.toString()
  return buildString(str.length) {
    for (ch in str) {
      if (ch in '0'..'9') append(BENGALI_DIGITS[ch - '0']) else append(ch)
    }
  }
}

fun String.toBengaliDigits(): String = buildString(length) {
  for (ch in this@toBengaliDigits) {
    if (ch in '0'..'9') append(BENGALI_DIGITS[ch - '0']) else append(ch)
  }
}

fun DayOfWeek.toBengaliName(): String = when (this) {
  DayOfWeek.SUNDAY -> "রবিবার"
  DayOfWeek.MONDAY -> "সোমবার"
  DayOfWeek.TUESDAY -> "মঙ্গলবার"
  DayOfWeek.WEDNESDAY -> "বুধবার"
  DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
  DayOfWeek.FRIDAY -> "শুক্রবার"
  DayOfWeek.SATURDAY -> "শনিবার"
}

fun DayOfWeek.toBengaliShortName(): String = when (this) {
  DayOfWeek.SUNDAY -> "রবি"
  DayOfWeek.MONDAY -> "সোম"
  DayOfWeek.TUESDAY -> "মঙ্গল"
  DayOfWeek.WEDNESDAY -> "বুধ"
  DayOfWeek.THURSDAY -> "বৃহঃ"
  DayOfWeek.FRIDAY -> "শুক্র"
  DayOfWeek.SATURDAY -> "শনি"
}

fun java.time.Month.toBengaliName(): String = when (this) {
  java.time.Month.JANUARY -> "জানুয়ারি"
  java.time.Month.FEBRUARY -> "ফেব্রুয়ারি"
  java.time.Month.MARCH -> "মার্চ"
  java.time.Month.APRIL -> "এপ্রিল"
  java.time.Month.MAY -> "মে"
  java.time.Month.JUNE -> "জুন"
  java.time.Month.JULY -> "জুলাই"
  java.time.Month.AUGUST -> "আগস্ট"
  java.time.Month.SEPTEMBER -> "সেপ্টেম্বর"
  java.time.Month.OCTOBER -> "অক্টোবর"
  java.time.Month.NOVEMBER -> "নভেম্বর"
  java.time.Month.DECEMBER -> "ডিসেম্বর"
}

fun getBengaliPeriodPrefix(hour: Int): String = when (hour) {
  in 4..5 -> "ভোর "
  in 6..11 -> "সকাল "
  in 12..15 -> "দুপুর "
  in 16..17 -> "বিকেল "
  in 18..19 -> "সন্ধ্যা "
  else -> "রাত "
}

fun LocalTime.formatBengaliTime(includePeriod: Boolean = true): String {
  val prefix = if (includePeriod) getBengaliPeriodPrefix(hour) else ""
  val h12 = when {
    hour == 0 -> 12
    hour > 12 -> hour - 12
    else -> hour
  }
  val h12Str = h12.toString().padStart(2, '0')
  val minStr = minute.toString().padStart(2, '0')
  return "$prefix${h12Str.toBengaliDigits()}:${minStr.toBengaliDigits()}"
}

fun ZonedDateTime.formatBengaliTime(includePeriod: Boolean = true): String =
  toLocalTime().formatBengaliTime(includePeriod)

fun ZonedDateTime.formatBengaliDateTime(): String {
  val dayBn = dayOfMonth.toBengaliDigits()
  val monthBn = month.toBengaliName()
  val timeBn = formatBengaliTime(includePeriod = true)
  return "$dayBn $monthBn, $timeBn"
}

fun formatBengaliTimeRange(start: ZonedDateTime, end: ZonedDateTime): String {
  val startPrefix = getBengaliPeriodPrefix(start.hour)
  val endPrefix = getBengaliPeriodPrefix(end.hour)
  val startTime = start.formatBengaliTime(includePeriod = true)
  return if (startPrefix == endPrefix) {
    val endTimeOnly = end.formatBengaliTime(includePeriod = false)
    "$startTime – $endTimeOnly"
  } else {
    val endTime = end.formatBengaliTime(includePeriod = true)
    "$startTime – $endTime"
  }
}

fun formatBengaliTimeRange(start: LocalTime, end: LocalTime): String {
  val startPrefix = getBengaliPeriodPrefix(start.hour)
  val endPrefix = getBengaliPeriodPrefix(end.hour)
  val startTime = start.formatBengaliTime(includePeriod = true)
  return if (startPrefix == endPrefix) {
    val endTimeOnly = end.formatBengaliTime(includePeriod = false)
    "$startTime – $endTimeOnly"
  } else {
    val endTime = end.formatBengaliTime(includePeriod = true)
    "$startTime – $endTime"
  }
}

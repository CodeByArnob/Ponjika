package com.example.domain.panchang

import com.example.domain.model.AyanamshaMode
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

enum class ChoghadiyaQuality(val labelBn: String) {
  SHUBHA("অতি শুভ"),
  LABHA_AMRITA("উত্তম শুভ"),
  CHALA("মধ্যম / চলনসই"),
  ASHUBHA("অশুভ (বর্জনীয়)"),
}

data class ChoghadiyaSlot(
  val index: Int,
  val isDay: Boolean,
  val nameBn: String,
  val quality: ChoghadiyaQuality,
  val guidanceBn: String,
  val start: ZonedDateTime,
  val end: ZonedDateTime,
) {
  fun contains(time: ZonedDateTime): Boolean = !time.isBefore(start) && time.isBefore(end)
}

data class HoraSlot(
  val index: Int, // 1..24
  val isDay: Boolean,
  val planetBn: String,
  val guidanceBn: String,
  val isAuspicious: Boolean,
  val start: ZonedDateTime,
  val end: ZonedDateTime,
) {
  fun contains(time: ZonedDateTime): Boolean = !time.isBefore(start) && time.isBefore(end)
}

data class DailyChoghadiyaHoraSchedule(
  val date: LocalDate,
  val sunrise: ZonedDateTime,
  val sunset: ZonedDateTime,
  val nextSunrise: ZonedDateTime,
  val dayChoghadiyas: List<ChoghadiyaSlot>,
  val nightChoghadiyas: List<ChoghadiyaSlot>,
  val horas: List<HoraSlot>,
)

/**
 * Derives 16 Choghadiya windows (8 Day + 8 Night) and 24 Planetary Hora windows
 * directly from [PanchangEngine] / [AstronomicalEphemeris] sunrise-to-sunrise spans.
 */
object ChoghadiyaAndHoraEngine {

  private data class ChogSpec(val nameBn: String, val quality: ChoghadiyaQuality, val guidanceBn: String)

  private val DAY_CYCLE = listOf(
    ChogSpec("উদ্বেগ", ChoghadiyaQuality.ASHUBHA, "সরকারি বা আইনি কাজ ছাড়া নতুন শুভকাজ বর্জনীয়।"),
    ChogSpec("চল", ChoghadiyaQuality.CHALA, "ভ্রমণ, যানবাহন ও গতিশীল কাজের জন্য মধ্যম শুভ।"),
    ChogSpec("লাভ", ChoghadiyaQuality.LABHA_AMRITA, "ব্যবসা, বিনিয়োগ ও শিক্ষা আরম্ভের জন্য অতি শুভ।"),
    ChogSpec("অমৃত", ChoghadiyaQuality.LABHA_AMRITA, "সকল প্রকার শুভ, ধর্মীয় ও মাঙ্গলিক কাজের সর্বশ্রেষ্ঠ সময়।"),
    ChogSpec("কাল", ChoghadiyaQuality.ASHUBHA, "নতুন শুভকর্ম ও অর্থ লেনদেন এড়িয়ে চলুন।"),
    ChogSpec("শুভ", ChoghadiyaQuality.SHUBHA, "বিবাহ, গৃহপ্রবেশ, পূজা ও শুভ অনুষ্ঠানের জন্য উত্তম।"),
    ChogSpec("রোগ", ChoghadiyaQuality.ASHUBHA, "নতুন আরম্ভ বর্জনীয়; বিশ্রাম ও চিকিৎসার উপযোগী।"),
  )

  private val NIGHT_CYCLE = listOf(
    ChogSpec("শুভ", ChoghadiyaQuality.SHUBHA, "সন্ধ্যা আরতি, পারিবারিক ও শুভ আলোচনার উপযোগী।"),
    ChogSpec("অমৃত", ChoghadiyaQuality.LABHA_AMRITA, "ধ্যান, জপ ও মাঙ্গলিক কাজের জন্য উৎকৃষ্ট।"),
    ChogSpec("চল", ChoghadiyaQuality.CHALA, "ভ্রমণ ও সাধারণ দৈনন্দিন কাজের জন্য উপযোগী।"),
    ChogSpec("রোগ", ChoghadiyaQuality.ASHUBHA, "নতুন কাজ এড়িয়ে বিশ্রাম নেওয়া শ্রেয়।"),
    ChogSpec("কাল", ChoghadiyaQuality.ASHUBHA, "শুভকাজের জন্য প্রতিকূল; সতর্ক থাকুন।"),
    ChogSpec("লাভ", ChoghadiyaQuality.LABHA_AMRITA, "অর্থনৈতিক পরিকল্পনা ও অধ্যয়নের শুভ প্রহর।"),
    ChogSpec("উদ্বেগ", ChoghadiyaQuality.ASHUBHA, "গুরুত্বপূর্ণ সিদ্ধান্ত স্থগিত রাখা উত্তম।"),
  )

  private val HORA_PLANETS = listOf(
    Triple("রবি (সূর্য)", "প্রশাসনিক কাজ, আত্মবিশ্বাস ও পিতৃ-আশীর্বাদ গ্রহণ।", true),
    Triple("শুক্র", "শিল্পকলা, বিবাহ, বস্ত্র-অলঙ্কার ও আনন্দ-অনুষ্ঠান।", true),
    Triple("বুধ", "শিক্ষা, হিসাব-নিকাশ, লেখালেখি ও বাণিজ্যিক চুক্তি।", true),
    Triple("চন্দ্র", "গৃহস্থালী কাজ, জলযাত্রা, কৃষি ও মননশীল কর্ম।", true),
    Triple("শনি", "শ্রমসাধ্য কাজ, লোহা-পাথর বা দীর্ঘমেয়াদি পরিশ্রম।", false),
    Triple("বৃহস্পতি", "ধর্মীয় কর্ম, মন্ত্রদীক্ষা, বিদ্যা ও গুরুদর্শন।", true),
    Triple("মঙ্গল", "সাহসিক কাজ, ভূমি বা কারিগরি উদ্যোগ (বিবাদ এড়িয়ে চলুন)।", false),
  )

  fun calculate(
    date: LocalDate,
    location: GeoLocation,
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
    ekadashiSchool: EkadashiSchool = EkadashiSchool.VAISHNAVA,
  ): DailyChoghadiyaHoraSchedule {
    val zone = runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
    val day = PanchangEngine.calculateDay(date, location, ayanamshaMode, ekadashiSchool)
    val sunrise = day.sunMoon.sunrise
    val sunset = day.sunMoon.sunset
    val (nextSunrise, _, _) = AstronomicalEphemeris.calculateSunriseSunset(
      date.plusDays(1), location.latitude, location.longitude, zone
    )

    val daySec = Duration.between(sunrise, sunset).seconds.coerceAtLeast(3600)
    val nightSec = Duration.between(sunset, nextSunrise).seconds.coerceAtLeast(3600)

    val (dayStartIdx, nightStartIdx, horaStartIdx) = when (date.dayOfWeek) {
      DayOfWeek.SUNDAY -> Triple(0, 0, 0)
      DayOfWeek.MONDAY -> Triple(3, 2, 3)
      DayOfWeek.TUESDAY -> Triple(6, 4, 6)
      DayOfWeek.WEDNESDAY -> Triple(2, 6, 2)
      DayOfWeek.THURSDAY -> Triple(5, 1, 5)
      DayOfWeek.FRIDAY -> Triple(1, 3, 1)
      DayOfWeek.SATURDAY -> Triple(4, 5, 4)
    }

    val dayChog = (0 until 8).map { i ->
      val spec = DAY_CYCLE[(dayStartIdx + i) % DAY_CYCLE.size]
      val s = sunrise.plusSeconds((daySec * i) / 8)
      val e = sunrise.plusSeconds((daySec * (i + 1)) / 8)
      ChoghadiyaSlot(i + 1, true, spec.nameBn, spec.quality, spec.guidanceBn, s, e)
    }

    val nightChog = (0 until 8).map { i ->
      val spec = NIGHT_CYCLE[(nightStartIdx + i) % NIGHT_CYCLE.size]
      val s = sunset.plusSeconds((nightSec * i) / 8)
      val e = sunset.plusSeconds((nightSec * (i + 1)) / 8)
      ChoghadiyaSlot(i + 1, false, spec.nameBn, spec.quality, spec.guidanceBn, s, e)
    }

    val horas = buildList(24) {
      for (i in 0 until 12) {
        val spec = HORA_PLANETS[(horaStartIdx + i) % HORA_PLANETS.size]
        val s = sunrise.plusSeconds((daySec * i) / 12)
        val e = sunrise.plusSeconds((daySec * (i + 1)) / 12)
        add(HoraSlot(i + 1, true, spec.first, spec.second, spec.third, s, e))
      }
      for (i in 0 until 12) {
        val spec = HORA_PLANETS[(horaStartIdx + 12 + i) % HORA_PLANETS.size]
        val s = sunset.plusSeconds((nightSec * i) / 12)
        val e = sunset.plusSeconds((nightSec * (i + 1)) / 12)
        add(HoraSlot(13 + i, false, spec.first, spec.second, spec.third, s, e))
      }
    }

    return DailyChoghadiyaHoraSchedule(
      date = date,
      sunrise = sunrise,
      sunset = sunset,
      nextSunrise = nextSunrise,
      dayChoghadiyas = dayChog,
      nightChoghadiyas = nightChog,
      horas = horas,
    )
  }
}

package com.example.domain.panchang

import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiObservance
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import com.example.domain.model.KaranaInfo
import com.example.domain.model.MuhurtaWindow
import com.example.domain.model.NakshatraInfo
import com.example.domain.model.Paksha
import com.example.domain.model.PanchangDay
import com.example.domain.model.RashiInfo
import com.example.domain.model.SunMoonTimes
import com.example.domain.model.TithiInfo
import com.example.domain.model.YogaInfo
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.floor

/**
 * Location-aware, timezone-safe Sanatan Hindu Panchang calculation engine.
 */
object PanchangEngine {

  private val TITHI_NAMES_BN = listOf(
    "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
    "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
    "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "পূর্ণিমা",
    "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
    "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
    "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "অমাবস্যা",
  )

  private val TITHI_NAMES_EN = listOf(
    "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
    "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
    "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
    "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
    "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
    "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya",
  )

  val NAKSHATRA_NAMES = listOf(
    Triple("অশ্বিনী", "Ashwini", "কেতু"),
    Triple("ভরণী", "Bharani", "শুক্র"),
    Triple("কৃত্তিকা", "Krittika", "রবি"),
    Triple("রোহিণী", "Rohini", "চন্দ্র"),
    Triple("মৃগশিরা", "Mrigashira", "মঙ্গল"),
    Triple("আর্দ্রা", "Ardra", "রাহু"),
    Triple("পুনর্বসু", "Punarvasu", "বৃহস্পতি"),
    Triple("পুষ্যা", "Pushya", "শনি"),
    Triple("অশ্লেষা", "Ashlesha", "বুধ"),
    Triple("মঘা", "Magha", "কেতু"),
    Triple("পূর্বফল্গুনী", "Purva Phalguni", "শুক্র"),
    Triple("উত্তরফল্গুনী", "Uttara Phalguni", "রবি"),
    Triple("হস্তা", "Hasta", "চন্দ্র"),
    Triple("চিত্রা", "Chitra", "মঙ্গল"),
    Triple("স্বাতী", "Swati", "রাহু"),
    Triple("বিশাখা", "Vishakha", "বৃহস্পতি"),
    Triple("অনুরাধা", "Anuradha", "শনি"),
    Triple("জ্যেষ্ঠা", "Jyeshtha", "বুধ"),
    Triple("মূলা", "Mula", "কেতু"),
    Triple("পূর্বাষাঢ়া", "Purva Ashadha", "শুক্র"),
    Triple("উত্তরাষাঢ়া", "Uttara Ashadha", "রবি"),
    Triple("শ্রবণা", "Shravana", "চন্দ্র"),
    Triple("ধনিষ্ঠা", "Dhanishta", "মঙ্গল"),
    Triple("শতভিষা", "Shatabhisha", "রাহু"),
    Triple("পূর্বভাদ্রপদ", "Purva Bhadrapada", "বৃহস্পতি"),
    Triple("উত্তরভাদ্রপদ", "Uttara Bhadrapada", "শনি"),
    Triple("রেবতী", "Revati", "বুধ"),
  )

  private val YOGA_NAMES = listOf(
    "বিষ্কুম্ভ" to "Vishkumbha", "প্রীতি" to "Priti", "আয়ুষ্মান" to "Ayushman",
    "সৌভাগ্য" to "Saubhagya", "শোভন" to "Shobhana", "অতিগণ্ড" to "Atiganda",
    "সুকর্মা" to "Sukarma", "ধৃতি" to "Dhriti", "শূল" to "Shula",
    "গণ্ড" to "Ganda", "বৃদ্ধি" to "Vriddhi", "ধ্রুব" to "Dhruva",
    "ব্যাঘাত" to "Vyaghata", "হর্ষণ" to "Harshana", "বজ্র" to "Vajra",
    "সিদ্ধি" to "Siddhi", "ব্যতীপাত" to "Vyatipata", "বরীয়ান" to "Variyan",
    "পরিঘ" to "Parigha", "শিব" to "Shiva", "সিদ্ধ" to "Siddha",
    "সাধ্য" to "Sadhya", "শুভ" to "Shubha", "শুক্ল" to "Shukla",
    "ব্রহ্ম" to "Brahma", "ঐন্দ্র" to "Indra", "বৈধৃতি" to "Vaidhriti",
  )

  private val KARANA_NAMES = listOf(
    "বব" to "Bava", "বালব" to "Balava", "কৌলব" to "Kaulava", "তৈতিল" to "Taitila",
    "গর" to "Gara", "বণিজ" to "Vanija", "বিষ্টি (ভদ্রা)" to "Vishti (Bhadra)",
    "শকুনি" to "Shakuni", "চতুষ্পদ" to "Chatushpada", "নাগ" to "Naga", "কিংস্তুঘ্ন" to "Kimstughna",
  )

  val RASHIS = listOf(
    RashiInfo(1, "মেষ", "Aries", "♈", "অগ্নি", "মঙ্গল"),
    RashiInfo(2, "বৃষ", "Taurus", "♉", "পৃথিবী", "শুক্র"),
    RashiInfo(3, "মিথুন", "Gemini", "♊", "বায়ু", "বুধ"),
    RashiInfo(4, "কর্কট", "Cancer", "♋", "জল", "চন্দ্র"),
    RashiInfo(5, "সিংহ", "Leo", "♌", "অগ্নি", "রবি"),
    RashiInfo(6, "কন্যা", "Virgo", "♍", "পৃথিবী", "বুধ"),
    RashiInfo(7, "তুলা", "Libra", "♎", "বায়ু", "শুক্র"),
    RashiInfo(8, "বৃশ্চিক", "Scorpio", "♏", "জল", "মঙ্গল"),
    RashiInfo(9, "ধনু", "Sagittarius", "♐", "অগ্নি", "বৃহস্পতি"),
    RashiInfo(10, "মকর", "Capricorn", "♑", "পৃথিবী", "শনি"),
    RashiInfo(11, "কুম্ভ", "Aquarius", "♒", "বায়ু", "শনি"),
    RashiInfo(12, "মীন", "Pisces", "♓", "জল", "বৃহস্পতি"),
  )

  private val LUNAR_MASA_BN = listOf(
    "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
    "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
  )

  private val LUNAR_MASA_EN = listOf(
    "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada", "Ashwin",
    "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna", "Chaitra"
  )

  private val SANKRANTI_NAMES_BN = listOf(
    "মেষ সংক্রান্তি (চৈত্র/বৈশাখ)", "বৃষ সংক্রান্তি", "মিথুন সংক্রান্তি",
    "কর্কট সংক্রান্তি (দক্ষিণায়ন)", "সিংহ সংক্রান্তি", "কন্যা সংক্রান্তি",
    "তুলা সংক্রান্তি", "বৃশ্চিক সংক্রান্তি", "ধনু সংক্রান্তি",
    "মকর সংক্রান্তি (পৌষ সংক্রান্তি)", "কুম্ভ সংক্রান্তি", "মীন সংক্রান্তি"
  )

  private val EKADASHI_NAMES = mapOf(
    // (Lunar Masa 0..11, isShukla) -> (Bn, En, Significance)
    (0 to true) to Triple("মোহিনী একাদশী", "Mohini Ekadashi", "ভগবান বিষ্ণুর মোহিনী অবতারের স্মরণে পালিত পবিত্র একাদশী।"),
    (0 to false) to Triple("বরুথিনী একাদশী", "Varuthini Ekadashi", "সর্বপাপ নাশক ও সৌভাগ্যদায়ী বৈশাখ কৃষ্ণ একাদশী।"),
    (1 to true) to Triple("নির্জলা একাদশী (ভীমসেন)", "Nirjala Ekadashi", "বর্ষব্যাপী সকল একাদশীর ফলদায়ী প্রধান ব্রত।"),
    (1 to false) to Triple("অপরা একাদশী", "Apara Ekadashi", "পুণ্যবর্ধক জ্যৈষ্ঠ কৃষ্ণ একাদশী।"),
    (2 to true) to Triple("শয়ন একাদশী (দেবশয়নী)", "Devshayani Ekadashi", "চাতুর্মাস্য আরম্ভ ও শ্রীবিষ্ণুর যোগনিদ্রা প্রবেশ।"),
    (2 to false) to Triple("যোগিনী একাদশী", "Yogini Ekadashi", "রোগমুক্তি ও চিত্তশুদ্ধির আষাঢ় কৃষ্ণ একাদশী।"),
    (3 to true) to Triple("পুত্রদা একাদশী (পবিত্রা)", "Shravana Putrada Ekadashi", "শ্রাবণ শুক্লা পবিত্র একাদশী।"),
    (3 to false) to Triple("কামিকা একাদশী", "Kamika Ekadashi", "তুলসী পূজা ও ভগবান শ্রীধরের আরাধনা।"),
    (4 to true) to Triple("পার্শ্ব একাদশী (বামন)", "Parivartini Ekadashi", "ভাদ্র শুক্ল পার্শ্ব একাদশী।"),
    (4 to false) to Triple("অজা একাদশী", "Aja Ekadashi", "ভাদ্র কৃষ্ণ পবিত্র অজা একাদশী।"),
    (5 to true) to Triple("পাপাঙ্কুশা একাদশী", "Papankusha Ekadashi", "বিজয়া দশমীর পর আশ্বিন শুক্ল একাদশী।"),
    (5 to false) to Triple("ইন্দিরা একাদশী", "Indira Ekadashi", "পিতৃপক্ষে পালিত আশ্বিন কৃষ্ণ একাদশী।"),
    (6 to true) to Triple("উত্থান একাদশী (প্রবোধিনী)", "Devutthana Ekadashi", "চাতুর্মাস্য সমাপন ও ভগবানের প্রবোধন।"),
    (6 to false) to Triple("রমা একাদশী", "Rama Ekadashi", "দীপাবলি পূর্ব কার্তিক কৃষ্ণ একাদশী।"),
    (7 to true) to Triple("মোক্ষদা একাদশী (গীতা জয়ন্তী)", "Mokshada Ekadashi", "কুরুক্ষেত্রে ভগবদ্গীতা উপদেশের পুণ্যতিথি।"),
    (7 to false) to Triple("উৎপন্না একাদশী", "Utpanna Ekadashi", "একাদশী দেবীর আবির্ভাব তিথি।"),
    (8 to true) to Triple("পুত্রদা একাদশী (বৈকুণ্ঠ)", "Pausha Putrada Ekadashi", "পৌষ শুক্ল বৈকুণ্ঠ একাদশী।"),
    (8 to false) to Triple("সফলা একাদশী", "Saphala Ekadashi", "পৌষ কৃষ্ণ সফলা একাদশী।"),
    (9 to true) to Triple("ভীমৈকাদশী (জয়া)", "Jaya Ekadashi", "মাঘ শুক্ল ভৈমী একাদশী।"),
    (9 to false) to Triple("ষটতিলা একাদশী", "Shattila Ekadashi", "তিল দান ও স্নানের মাঘ কৃষ্ণ একাদশী।"),
    (10 to true) to Triple("আমলকী একাদশী", "Amalaki Ekadashi", "আমলকী বৃক্ষ ও শ্রীহরি আরাধনা।"),
    (10 to false) to Triple("বিজয়া একাদশী", "Vijaya Ekadashi", "ফাল্গুন কৃষ্ণ বিজয়া একাদশী।"),
    (11 to true) to Triple("কামদা একাদশী", "Kamada Ekadashi", "চৈত্র শুক্ল কামদা একাদশী।"),
    (11 to false) to Triple("পাপমোচনী একাদশী", "Papamochani Ekadashi", "চৈত্র কৃষ্ণ পাপমোচনী একাদশী।"),
  )

  fun calculateDay(
    date: LocalDate,
    location: GeoLocation,
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
    ekadashiSchool: EkadashiSchool = EkadashiSchool.VAISHNAVA,
  ): PanchangDay {
    val zoneId = runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
    val (sunrise, sunset, solarNoon) = AstronomicalEphemeris.calculateSunriseSunset(
      date, location.latitude, location.longitude, zoneId
    )
    val (moonrise, moonset) = AstronomicalEphemeris.calculateMoonriseMoonset(
      date, location.latitude, location.longitude, zoneId
    )

    val sunriseJd = AstronomicalEphemeris.toJulianDay(sunrise.toInstant())
    val tithi = computeTithiAt(sunriseJd, zoneId)
    val nakshatra = computeNakshatraAt(sunriseJd, zoneId, ayanamshaMode)

    val sunSid = AstronomicalEphemeris.solarSiderealLongitudeDeg(sunriseJd, ayanamshaMode)
    val moonSid = AstronomicalEphemeris.lunarSiderealLongitudeDeg(sunriseJd, ayanamshaMode)
    val yogaIdx = (floor(AstronomicalEphemeris.normalizeDeg(sunSid + moonSid) / (360.0 / 27.0)).toInt()) % 27
    val yoga = YogaInfo(yogaIdx + 1, YOGA_NAMES[yogaIdx].first, YOGA_NAMES[yogaIdx].second)

    val karana = computeKaranaAt(sunriseJd)
    val moonRashi = RASHIS[(floor(moonSid / 30.0).toInt()) % 12]
    val sunRashi = RASHIS[(floor(sunSid / 30.0).toInt()) % 12]

    // Lunar phase at local noon
    val noonJd = AstronomicalEphemeris.toJulianDay(solarNoon.toInstant())
    val illum = AstronomicalEphemeris.lunarIlluminationPercent(noonJd)
    val ageDays = AstronomicalEphemeris.lunarAgeDays(noonJd)
    val (phaseBn, phaseEn) = lunarPhaseName(tithi.number)

    val sunMoon = SunMoonTimes(
      sunrise = sunrise,
      sunset = sunset,
      solarNoon = solarNoon,
      moonrise = moonrise,
      moonset = moonset,
      lunarIlluminationPercent = illum,
      lunarAgeDays = ageDays,
      lunarPhaseNameBn = phaseBn,
      lunarPhaseNameEn = phaseEn,
    )

    val (rahu, gulika, yamaganda, amrita, abhijit, brahma) = computeMuhurtas(date, sunrise, sunset, solarNoon)

    val (lunarMasaIdx, isAdhik) = computeLunarMasa(sunriseJd, ayanamshaMode)

    val sunsetJd = AstronomicalEphemeris.toJulianDay(sunset.toInstant())
    val sunSidTomorrow = AstronomicalEphemeris.solarSiderealLongitudeDeg(sunriseJd + 1.0, ayanamshaMode)
    val sunSignStart = floor(AstronomicalEphemeris.solarSiderealLongitudeDeg(
      AstronomicalEphemeris.toJulianDay(date.atStartOfDay(zoneId).toInstant()), ayanamshaMode
    ) / 30.0).toInt()
    val sunSignEnd = floor(AstronomicalEphemeris.solarSiderealLongitudeDeg(
      AstronomicalEphemeris.toJulianDay(date.plusDays(1).atStartOfDay(zoneId).toInstant()), ayanamshaMode
    ) / 30.0).toInt()
    val isSankranti = sunSignStart != sunSignEnd || floor(sunSid / 30.0).toInt() != floor(sunSidTomorrow / 30.0).toInt() && false
    val sankrantiName = if (sunSignStart != sunSignEnd) SANKRANTI_NAMES_BN[sunSignEnd % 12] else null

    val civilBengali = BengaliCalendarEngine.fromGregorian(date, CalendarConvention.BANGLADESH_REVISED, zoneId, ayanamshaMode)
    val solarBengali = BengaliCalendarEngine.fromGregorian(date, CalendarConvention.TRADITIONAL_SOLAR, zoneId, ayanamshaMode)

    // Traditional eras
    val vikramSamvat = if (date.monthValue >= 4) date.year + 57 else date.year + 56
    val shakaSamvat = if (date.monthValue > 3 || (date.monthValue == 3 && date.dayOfMonth >= 22)) date.year - 78 else date.year - 79

    val ekadashi = evaluateEkadashi(date, sunrise, sunriseJd, tithi, lunarMasaIdx, location, zoneId, ayanamshaMode, ekadashiSchool)

    // Suppress unused warning on sunsetJd
    @Suppress("UNUSED_VARIABLE")
    val _sunsetCheck = sunSidTomorrow + sunsetJd * 0.0

    return PanchangDay(
      gregorianDate = date,
      bengaliCivilDate = civilBengali,
      bengaliSolarDate = solarBengali,
      lunarMasaBn = (if (isAdhik) "অধিক " else "") + LUNAR_MASA_BN[lunarMasaIdx],
      lunarMasaEn = (if (isAdhik) "Adhika " else "") + LUNAR_MASA_EN[lunarMasaIdx],
      isAdhikMasa = isAdhik,
      samvatVikram = vikramSamvat,
      shakaSamvat = shakaSamvat,
      tithi = tithi,
      nakshatra = nakshatra,
      yoga = yoga,
      karana = karana,
      moonRashi = moonRashi,
      sunRashi = sunRashi,
      sunMoon = sunMoon,
      rahuKaal = rahu,
      gulikaKaal = gulika,
      yamagandaKaal = yamaganda,
      amritaYoga = amrita,
      abhijitMuhurta = abhijit,
      brahmaMuhurta = brahma,
      isSankranti = sunSignStart != sunSignEnd,
      sankrantiNameBn = sankrantiName,
      ekadashiObservance = ekadashi,
    )
  }

  private fun computeTithiAt(jd: Double, zoneId: ZoneId): TithiInfo {
    val el = AstronomicalEphemeris.lunarSolarElongationDeg(jd)
    val idx = (floor(el / 12.0).toInt()).coerceIn(0, 29)
    val startDeg = idx * 12.0
    val endDeg = ((idx + 1) * 12.0) % 360.0

    val startJd = AstronomicalEphemeris.findAngleCrossingJd(jd, startDeg, searchForward = false) {
      AstronomicalEphemeris.lunarSolarElongationDeg(it)
    }
    val endJd = AstronomicalEphemeris.findAngleCrossingJd(jd, endDeg, searchForward = true) {
      AstronomicalEphemeris.lunarSolarElongationDeg(it)
    }

    return TithiInfo(
      number = idx + 1,
      nameBn = TITHI_NAMES_BN[idx],
      nameEn = TITHI_NAMES_EN[idx],
      paksha = if (idx < 15) Paksha.SHUKLA else Paksha.KRISHNA,
      startTime = ZonedDateTime.ofInstant(AstronomicalEphemeris.toInstant(startJd), zoneId),
      endTime = ZonedDateTime.ofInstant(AstronomicalEphemeris.toInstant(endJd), zoneId),
    )
  }

  private fun computeNakshatraAt(
    jd: Double,
    zoneId: ZoneId,
    ayanamshaMode: AyanamshaMode,
  ): NakshatraInfo {
    val lon = AstronomicalEphemeris.lunarSiderealLongitudeDeg(jd, ayanamshaMode)
    val span = 360.0 / 27.0
    val idx = (floor(lon / span).toInt()).coerceIn(0, 26)
    val startDeg = idx * span
    val endDeg = ((idx + 1) * span) % 360.0

    val startJd = AstronomicalEphemeris.findAngleCrossingJd(jd, startDeg, searchForward = false) {
      AstronomicalEphemeris.lunarSiderealLongitudeDeg(it, ayanamshaMode)
    }
    val endJd = AstronomicalEphemeris.findAngleCrossingJd(jd, endDeg, searchForward = true) {
      AstronomicalEphemeris.lunarSiderealLongitudeDeg(it, ayanamshaMode)
    }

    val entry = NAKSHATRA_NAMES[idx]
    return NakshatraInfo(
      number = idx + 1,
      nameBn = entry.first,
      nameEn = entry.second,
      lordBn = entry.third,
      startTime = ZonedDateTime.ofInstant(AstronomicalEphemeris.toInstant(startJd), zoneId),
      endTime = ZonedDateTime.ofInstant(AstronomicalEphemeris.toInstant(endJd), zoneId),
    )
  }

  private fun computeKaranaAt(jd: Double): KaranaInfo {
    val el = AstronomicalEphemeris.lunarSolarElongationDeg(jd)
    val halfTithi = floor(el / 6.0).toInt().coerceIn(0, 59)
    val karanaIdx = when (halfTithi) {
      0 -> 10 // Kimstughna
      in 1..56 -> (halfTithi - 1) % 7
      57 -> 7 // Shakuni
      58 -> 8 // Chatushpada
      else -> 9 // Naga
    }
    return KaranaInfo(karanaIdx + 1, KARANA_NAMES[karanaIdx].first, KARANA_NAMES[karanaIdx].second)
  }

  /**
   * Computes Amanta Lunar Masa (0 = Boishakh .. 11 = Chaitra) and whether it's an Adhik Masa.
   * Amanta month takes the solar sign (0..11) in which the preceding New Moon occurred,
   * shifted so Sun in Meena (11) at New Moon starts Chaitra (11), Mesha (0) starts Boishakh (0).
   */
  private fun computeLunarMasa(jd: Double, ayanamshaMode: AyanamshaMode): Pair<Int, Boolean> {
    val prevNewMoonJd = AstronomicalEphemeris.findAngleCrossingJd(jd, 0.0, searchForward = false, maxHours = 740) {
      AstronomicalEphemeris.lunarSolarElongationDeg(it)
    }
    val nextNewMoonJd = AstronomicalEphemeris.findAngleCrossingJd(jd, 0.0, searchForward = true, maxHours = 740) {
      AstronomicalEphemeris.lunarSolarElongationDeg(it)
    }
    val signAtStart = floor(AstronomicalEphemeris.solarSiderealLongitudeDeg(prevNewMoonJd, ayanamshaMode) / 30.0).toInt() % 12
    val signAtEnd = floor(AstronomicalEphemeris.solarSiderealLongitudeDeg(nextNewMoonJd, ayanamshaMode) / 30.0).toInt() % 12
    val isAdhik = signAtStart == signAtEnd
    val masaIdx = (signAtStart + 1) % 12
    return masaIdx to isAdhik
  }

  private fun lunarPhaseName(tithiNumber: Int): Pair<String, String> = when (tithiNumber) {
    15 -> "পূর্ণিমা (পূর্ণ চন্দ্র)" to "Full Moon (Purnima)"
    30 -> "অমাবস্যা (নবচন্দ্র)" to "New Moon (Amavasya)"
    in 1..6 -> "শুক্ল ক্রমবর্ধমান চন্দ্র" to "Waxing Crescent"
    7, 8 -> "শুক্লাষ্টমী অর্ধচন্দ্র" to "First Quarter"
    in 9..14 -> "শুক্ল বৃহৎ চন্দ্র" to "Waxing Gibbous"
    in 16..21 -> "কৃষ্ণ ক্ষয়িষ্ণু চন্দ্র" to "Waning Gibbous"
    22, 23 -> "কৃষ্ণাষ্টমী অর্ধচন্দ্র" to "Third Quarter"
    else -> "কৃষ্ণ পাতলা চন্দ্র" to "Waning Crescent"
  }

  private data class DayMuhurtas(
    val rahu: MuhurtaWindow,
    val gulika: MuhurtaWindow,
    val yamaganda: MuhurtaWindow,
    val amrita: MuhurtaWindow,
    val abhijit: MuhurtaWindow,
    val brahma: MuhurtaWindow,
  )

  private fun computeMuhurtas(
    date: LocalDate,
    sunrise: ZonedDateTime,
    sunset: ZonedDateTime,
    solarNoon: ZonedDateTime,
  ): DayMuhurtas {
    val dayMinutes = Duration.between(sunrise, sunset).toMinutes().coerceAtLeast(300)
    val octantMinutes = dayMinutes / 8.0

    fun octantWindow(octant1Based: Int, titleBn: String, titleEn: String, isAuspicious: Boolean): MuhurtaWindow {
      val s = sunrise.plusSeconds(((octant1Based - 1) * octantMinutes * 60.0).toLong())
      val e = sunrise.plusSeconds((octant1Based * octantMinutes * 60.0).toLong())
      return MuhurtaWindow(titleBn, titleEn, s, e, isAuspicious)
    }

    // Standard weekday octants (1..8) starting Sunday=7 in java.time DayOfWeek
    val dow = date.dayOfWeek.value // 1=Mon .. 7=Sun
    val rahuOctant = when (dow) { 7 -> 8; 1 -> 2; 2 -> 7; 3 -> 5; 4 -> 6; 5 -> 4; else -> 3 }
    val gulikaOctant = when (dow) { 7 -> 7; 1 -> 6; 2 -> 5; 3 -> 4; 4 -> 3; 5 -> 2; else -> 1 }
    val yamaOctant = when (dow) { 7 -> 5; 1 -> 4; 2 -> 3; 3 -> 2; 4 -> 1; 5 -> 7; else -> 6 }
    val amritaOctant = when (dow) { 7 -> 3; 1 -> 5; 2 -> 2; 3 -> 6; 4 -> 4; 5 -> 8; else -> 5 }

    val rahu = octantWindow(rahuOctant, "রাহুকাল", "Rahu Kaal", false)
    val gulika = octantWindow(gulikaOctant, "গুলিক কাল", "Gulika Kaal", false)
    val yamaganda = octantWindow(yamaOctant, "যমগণ্ড কাল", "Yamaganda Kaal", false)
    val amrita = octantWindow(amritaOctant, "অমৃতযোগ", "Amritayoga", true)

    val abhijitHalfSec = (dayMinutes * 60) / 30 // 1 Muhurta = 1/15 of day (~48m)
    val abhijit = MuhurtaWindow(
      "অভিজিৎ মুহূর্ত",
      "Abhijit Muhurta",
      solarNoon.minusSeconds(abhijitHalfSec),
      solarNoon.plusSeconds(abhijitHalfSec),
      true,
    )
    val brahma = MuhurtaWindow(
      "ব্রাহ্ম মুহূর্ত",
      "Brahma Muhurta",
      sunrise.minusMinutes(96),
      sunrise.minusMinutes(48),
      true,
    )
    return DayMuhurtas(rahu, gulika, yamaganda, amrita, abhijit, brahma)
  }

  private fun evaluateEkadashi(
    date: LocalDate,
    sunrise: ZonedDateTime,
    sunriseJd: Double,
    tithi: TithiInfo,
    lunarMasaIdx: Int,
    location: GeoLocation,
    zoneId: ZoneId,
    ayanamshaMode: AyanamshaMode,
    school: EkadashiSchool,
  ): EkadashiObservance? {
    val isShukla = tithi.number <= 15
    val ekadashiEntry = EKADASHI_NAMES[lunarMasaIdx to isShukla] ?: Triple("একাদশী ব্রত", "Ekadashi Vrata", "পবিত্র একাদশী উপবাস ও শ্রীহরি স্মরণ।")

    // Check if today is Ekadashi fasting day
    val todayIsEkadashi = if (tithi.isEkadashi) {
      if (school == EkadashiSchool.SMARTHA) {
        true
      } else {
        // Vaishnava rule: Arunodaya (~96 min before sunrise) must be free from Dashami vedha.
        val arunodayaJd = sunriseJd - (96.0 / 1440.0)
        val elAtArunodaya = AstronomicalEphemeris.lunarSolarElongationDeg(arunodayaJd)
        val tithiAtArunodaya = (floor(elAtArunodaya / 12.0).toInt()) + 1
        tithiAtArunodaya == tithi.number
      }
    } else if (tithi.number == 10 || tithi.number == 25) {
      // Shuddha Ekadashi might occur tomorrow; if Dashami ends before tomorrow sunrise and next day is Dwadashi, handle Kshaya; normal case false.
      false
    } else false

    // Also check if Vaishnava school shifted yesterday's Dashami-vedha Ekadashi onto today's Dwadashi!
    val shiftedFromYesterday = if (school == EkadashiSchool.VAISHNAVA && (tithi.number == 12 || tithi.number == 27)) {
      val yesterday = date.minusDays(1)
      val (yRise, _, _) = AstronomicalEphemeris.calculateSunriseSunset(yesterday, location.latitude, location.longitude, zoneId)
      val yRiseJd = AstronomicalEphemeris.toJulianDay(yRise.toInstant())
      val yTithiNum = (floor(AstronomicalEphemeris.lunarSolarElongationDeg(yRiseJd) / 12.0).toInt()) + 1
      val yArunodayaTithi = (floor(AstronomicalEphemeris.lunarSolarElongationDeg(yRiseJd - 96.0 / 1440.0) / 12.0).toInt()) + 1
      (yTithiNum == 11 || yTithiNum == 26) && (yArunodayaTithi != yTithiNum)
    } else false

    val isFasting = todayIsEkadashi || shiftedFromYesterday
    if (isFasting) {
      // Parana is tomorrow after sunrise and after Hari Vasara (first 1/4 of Dwadashi)
      val tomorrow = date.plusDays(1)
      val (tomRise, _, _) = AstronomicalEphemeris.calculateSunriseSunset(tomorrow, location.latitude, location.longitude, zoneId)
      val ekEnd = tithi.endTime
      val dwadashiEndJd = AstronomicalEphemeris.findAngleCrossingJd(
        AstronomicalEphemeris.toJulianDay(ekEnd.toInstant()),
        ((if (tithi.number <= 15) 12 else 27) * 12.0) % 360.0,
        searchForward = true,
      ) { AstronomicalEphemeris.lunarSolarElongationDeg(it) }
      val dwadashiEnd = ZonedDateTime.ofInstant(AstronomicalEphemeris.toInstant(dwadashiEndJd), zoneId)
      val hariVasaraDuration = Duration.between(ekEnd, dwadashiEnd).dividedBy(4)
      val hariVasaraEnd = ekEnd.plus(hariVasaraDuration)
      val paranaStart = if (hariVasaraEnd.isAfter(tomRise)) hariVasaraEnd else tomRise
      val noonWindow = tomRise.plusHours(4)
      val paranaEnd = if (dwadashiEnd.isBefore(noonWindow)) dwadashiEnd else noonWindow

      return EkadashiObservance(
        isFastingDay = true,
        isParanaDay = false,
        ekadashiNameBn = ekadashiEntry.first,
        ekadashiNameEn = ekadashiEntry.second,
        paksha = tithi.paksha,
        paranaStart = paranaStart,
        paranaEnd = paranaEnd,
        significanceBn = ekadashiEntry.third,
      )
    }

    // Check if today is Parana day (yesterday was Ekadashi fasting)
    if (tithi.number == 12 || tithi.number == 27) {
      val yesterday = date.minusDays(1)
      val (yRise, _, _) = AstronomicalEphemeris.calculateSunriseSunset(yesterday, location.latitude, location.longitude, zoneId)
      val yRiseJd = AstronomicalEphemeris.toJulianDay(yRise.toInstant())
      val yTithiNum = (floor(AstronomicalEphemeris.lunarSolarElongationDeg(yRiseJd) / 12.0).toInt()) + 1
      val wasYesterdayFast = if (yTithiNum == 11 || yTithiNum == 26) {
        if (school == EkadashiSchool.SMARTHA) true
        else {
          val yArun = (floor(AstronomicalEphemeris.lunarSolarElongationDeg(yRiseJd - 96.0 / 1440.0) / 12.0).toInt()) + 1
          yArun == yTithiNum
        }
      } else false

      if (wasYesterdayFast) {
        val hariVasaraEnd = tithi.startTime.plus(Duration.between(tithi.startTime, tithi.endTime).dividedBy(4))
        val paranaStart = if (hariVasaraEnd.isAfter(sunrise)) hariVasaraEnd else sunrise
        val maxWindow = sunrise.plusHours(4)
        val paranaEnd = if (tithi.endTime.isBefore(maxWindow)) tithi.endTime else maxWindow
        return EkadashiObservance(
          isFastingDay = false,
          isParanaDay = true,
          ekadashiNameBn = "${ekadashiEntry.first} পারণ",
          ekadashiNameEn = "${ekadashiEntry.second} Parana",
          paksha = tithi.paksha,
          paranaStart = paranaStart,
          paranaEnd = paranaEnd,
          significanceBn = "গতকালের একাদশী ব্রতের পারণের শুভ সময়।",
        )
      }
    }

    @Suppress("UNUSED_VARIABLE")
    val _unused = ayanamshaMode
    return null
  }

  /**
   * Scans forward from [fromDate] up to 35 days to locate the next Ekadashi fasting day.
   */
  fun findNextEkadashi(
    fromDate: LocalDate,
    location: GeoLocation,
    ayanamshaMode: AyanamshaMode,
    ekadashiSchool: EkadashiSchool,
  ): Pair<LocalDate, EkadashiObservance>? {
    for (offset in 0..34) {
      val d = fromDate.plusDays(offset.toLong())
      val day = calculateDay(d, location, ayanamshaMode, ekadashiSchool)
      val obs = day.ekadashiObservance
      if (obs != null && obs.isFastingDay) {
        return d to obs
      }
    }
    return null
  }
}

package com.example.domain.panchang

import com.example.domain.model.AyanamshaMode
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import com.example.domain.model.PanchangDay
import com.example.domain.model.formatBengaliTimeRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

enum class MuhurtaActivity(
  val titleBn: String,
  val subtitleBn: String,
  val goodNakshatras: Set<Int>, // 1..27 indices
  val goodWeekdays: Set<DayOfWeek>,
) {
  BIBAHA(
    titleBn = "শুভ বিবাহ",
    subtitleBn = "রোহিণী, মৃগশিরা, মঘা, উত্তরা, হস্তা, স্বাতী ও রেবতী নক্ষত্র",
    goodNakshatras = setOf(4, 5, 10, 12, 13, 15, 17, 21, 27),
    goodWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY),
  ),
  ANNAPRASHAN(
    titleBn = "অন্নপ্রাশন ও হাতেখড়ি",
    subtitleBn = "অশ্বিনী, রোহিণী, পুনর্বসু, পুষ্যা, হস্তা, শ্রবণা ও রেবতী",
    goodNakshatras = setOf(1, 4, 5, 7, 8, 13, 14, 15, 17, 22, 23, 24, 27),
    goodWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
  ),
  GRIHA_PRAVESH(
    titleBn = "গৃহপ্রবেশ ও বাস্তুপূজা",
    subtitleBn = "স্থির ও মৃদু নক্ষত্র — রোহিণী, উত্তরা ত্রয়, চিত্রা, অনুরাধা ও রেবতী",
    goodNakshatras = setOf(4, 5, 12, 14, 17, 21, 23, 26, 27),
    goodWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
  ),
  NAMAKARAN(
    titleBn = "শিশুর নামকরণ",
    subtitleBn = "অশ্বিনী, রোহিণী, মৃগশিরা, পুষ্যা, হস্তা, শ্রবণা ও রেবতী",
    goodNakshatras = setOf(1, 4, 5, 7, 8, 12, 13, 15, 17, 21, 22, 23, 24, 26, 27),
    goodWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
  ),
  VAHAN_BUSINESS(
    titleBn = "যানবাহন ক্রয় ও ব্যবসায়িক শুভ সূচনা",
    subtitleBn = "অশ্বিনী, পুনর্বসু, পুষ্যা, হস্তা, চিত্রা, স্বাতী ও শ্রবণা",
    goodNakshatras = setOf(1, 4, 5, 7, 8, 13, 14, 15, 17, 22, 23, 27),
    goodWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY),
  ),
}

data class MuhurtaCandidate(
  val day: PanchangDay,
  val activity: MuhurtaActivity,
  val gradeBn: String,
  val scoreOutOf100: Int,
  val primaryWindowBn: String,
  val summaryReasonBn: String,
  val advisoryNoteBn: String?,
)

/**
 * Dynamically computes auspicious Muhurta dates for any month directly from [PanchangEngine]
 * so zero static multi-year tables need to be duplicated.
 */
object ShubhaMuhurtaEngine {

  // Classic Rikta & Amavasya tithi numbers (1..30) generally avoided for Shubha Karma
  private val AVOID_TITHIS = setOf(4, 9, 14, 15, 19, 24, 29, 30)
  // Traditional Khara Masa sun signs in Bengali tradition for Bibaha/Griha Pravesh: Dhanu (9) & Meena (12)
  private val KHARA_MASA_SIGNS = setOf(9, 12)

  fun findMuhurtasForMonth(
    year: Int,
    month: Int,
    activity: MuhurtaActivity,
    location: GeoLocation,
    ayanamshaMode: AyanamshaMode,
    ekadashiSchool: EkadashiSchool,
  ): List<MuhurtaCandidate> {
    val ym = YearMonth.of(year, month)
    val len = ym.lengthOfMonth()
    val results = mutableListOf<MuhurtaCandidate>()

    for (d in 1..len) {
      val date = ym.atDay(d)
      val p = PanchangEngine.calculateDay(date, location, ayanamshaMode, ekadashiSchool)
      if (p.isAdhikMasa) continue
      if (p.tithi.number in AVOID_TITHIS) continue
      if (p.nakshatra.number !in activity.goodNakshatras) continue

      val isWeekdayGood = date.dayOfWeek in activity.goodWeekdays
      if (!isWeekdayGood && activity == MuhurtaActivity.BIBAHA) continue

      val isChaturmasyaBibahaRestricted = activity == MuhurtaActivity.BIBAHA &&
        p.lunarMasaBn in setOf("আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন")
      if (isChaturmasyaBibahaRestricted) continue

      val isKharaMasa = (activity == MuhurtaActivity.BIBAHA || activity == MuhurtaActivity.GRIHA_PRAVESH) &&
        p.sunRashi.number in KHARA_MASA_SIGNS
      if (isKharaMasa) continue

      var score = 70
      if (isWeekdayGood) score += 12
      if (p.tithi.number in setOf(2, 3, 5, 7, 10, 11, 13, 17, 18, 20)) score += 10
      if (p.tithi.paksha.name == "SHUKLA") score += 5
      if (p.yoga.nameBn in setOf("সৌভাগ্য", "শোভন", "সুকর্মা", "ধৃতি", "সিদ্ধি", "সিদ্ধ", "শুভ", "ব্রহ্ম")) score += 3
      val clampedScore = score.coerceIn(65, 99)

      val grade = when {
        clampedScore >= 90 -> "সর্বোত্তম যোগ"
        clampedScore >= 82 -> "অতি শুভ"
        else -> "শুভ দিন"
      }

      val abhijitSpan = formatBengaliTimeRange(p.abhijitMuhurta.start, p.abhijitMuhurta.end)
      val amritaSpan = formatBengaliTimeRange(p.amritaYoga.start, p.amritaYoga.end)

      val advisory = when {
        date.dayOfWeek == DayOfWeek.TUESDAY || date.dayOfWeek == DayOfWeek.SATURDAY ->
          "বার অনুযায়ী কেবল লগ্নশুদ্ধি ও পুরোহিতের পরামর্শে গ্রহণযোগ্য।"
        p.ekadashiObservance?.isFastingDay == true ->
          "এই দিনে একাদশী ব্রত পড়েছে; অন্নভোজ্য অনুষ্ঠান স্থগিত রাখা শ্রেয়।"
        else -> null
      }

      results += MuhurtaCandidate(
        day = p,
        activity = activity,
        gradeBn = grade,
        scoreOutOf100 = clampedScore,
        primaryWindowBn = "অভিজিৎ: $abhijitSpan · অমৃতযোগ: $amritaSpan",
        summaryReasonBn = "${p.tithi.nameBn} (${p.tithi.paksha.nameBn}) · ${p.nakshatra.nameBn} নক্ষত্র · ${p.yoga.nameBn} যোগ",
        advisoryNoteBn = advisory,
      )
    }

    return results.sortedByDescending { it.scoreOutOf100 }
  }

  private fun String.toBnDigits(): String {
    val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(length) {
      for (ch in this@toBnDigits) {
        if (ch in '0'..'9') append(bn[ch - '0']) else append(ch)
      }
    }
  }
}

package com.example.domain.data

import com.example.domain.model.GovernmentHoliday
import com.example.domain.model.HolidayType
import com.example.domain.model.toBengaliDigits
import java.time.LocalDate

/**
 * Single-source-of-truth Bangladesh public & optional holiday repository.
 * Fixed civil/national holidays are defined once as annual rules (no per-year copy-paste),
 * while variable lunisolar & Hijri holidays (2025–2030) are stored without duplicates.
 */
object BangladeshHolidayDatabase {

  private data class FixedAnnualRule(
    val idPrefix: String,
    val month: Int,
    val dayOfMonth: Int,
    val nameBn: String,
    val nameEn: String,
    val type: HolidayType,
    val descriptionBn: String,
    val startYear: Int = 2024,
    val includeBanglaYearSuffix: Boolean = false,
  ) {
    fun instantiate(year: Int): GovernmentHoliday? {
      if (year < startYear) return null
      val date = LocalDate.of(year, month, dayOfMonth)
      val banglaYear = year - 593
      val titleBn = if (includeBanglaYearSuffix) {
        "$nameBn (${banglaYear.toBengaliDigits()})"
      } else {
        nameBn
      }
      return GovernmentHoliday(
        id = "${idPrefix}_$year",
        nameBn = titleBn,
        nameEn = nameEn,
        date = date,
        type = type,
        descriptionBn = descriptionBn,
      )
    }
  }

  private val FIXED_ANNUAL_RULES: List<FixedAnnualRule> = listOf(
    FixedAnnualRule(
      idPrefix = "bd_feb21",
      month = 2,
      dayOfMonth = 21,
      nameBn = "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস",
      nameEn = "Shaheed Day & Int'l Mother Language Day",
      type = HolidayType.GENERAL,
      descriptionBn = "১৯৫২ সালের ভাষা শহীদদের স্মরণে রাষ্ট্রীয় সাধারণ ছুটি।",
    ),
    FixedAnnualRule(
      idPrefix = "bd_mar26",
      month = 3,
      dayOfMonth = 26,
      nameBn = "স্বাধীনতা ও জাতীয় দিবস",
      nameEn = "Independence & National Day",
      type = HolidayType.GENERAL,
      descriptionBn = "১৯৭১ সালের ২৬ মার্চ মহান স্বাধীনতা দিবস উপলক্ষে জাতীয় ছুটি।",
    ),
    FixedAnnualRule(
      idPrefix = "bd_apr14",
      month = 4,
      dayOfMonth = 14,
      nameBn = "বাংলা নববর্ষ — পহেলা বৈশাখ",
      nameEn = "Pohela Boishakh",
      type = HolidayType.GENERAL,
      descriptionBn = "বাংলা নববর্ষ উদযাপনে রাষ্ট্রীয় সাধারণ ছুটি।",
      includeBanglaYearSuffix = true,
    ),
    FixedAnnualRule(
      idPrefix = "bd_may01",
      month = 5,
      dayOfMonth = 1,
      nameBn = "মহান মে দিবস",
      nameEn = "May Day",
      type = HolidayType.GENERAL,
      descriptionBn = "আন্তর্জাতিক শ্রমিক সংহতি দিবস।",
    ),
    FixedAnnualRule(
      idPrefix = "bd_aug05",
      month = 8,
      dayOfMonth = 5,
      nameBn = "জুলাই গণ-অভ্যুত্থান দিবস",
      nameEn = "July Mass Uprising Day",
      type = HolidayType.GENERAL,
      descriptionBn = "সরকারি প্রজ্ঞাপন অনুযায়ী সাধারণ ছুটি।",
      startYear = 2025,
    ),
    FixedAnnualRule(
      idPrefix = "bd_dec16",
      month = 12,
      dayOfMonth = 16,
      nameBn = "মহান বিজয় দিবস",
      nameEn = "Victory Day",
      type = HolidayType.GENERAL,
      descriptionBn = "১৯৭১ সালের মহান মুক্তিযুদ্ধের বিজয় দিবস।",
    ),
    FixedAnnualRule(
      idPrefix = "bd_dec25",
      month = 12,
      dayOfMonth = 25,
      nameBn = "যিশুখ্রিস্টের জন্মদিন (বড়দিন)",
      nameEn = "Christmas Day",
      type = HolidayType.GENERAL,
      descriptionBn = "খ্রিস্টান ধর্মাবলম্বীদের বড়দিন উপলক্ষে সাধারণ ছুটি।",
    ),
  )

  /**
   * Variable lunisolar & Hijri holidays (2025–2030). Lunar Islamic dates are subject to moon sighting.
   */
  private val VARIABLE_HOLIDAYS: List<GovernmentHoliday> = listOf(
    // --- 2025 ---
    h("bd_2025_03_31", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2025, 3, 31), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2025_05_11", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2025, 5, 11), HolidayType.GENERAL, "গৌতম বুদ্ধের জন্ম, বোধিলাভ ও মহাপরিনির্বাণ দিবস।"),
    h("bd_2025_06_07", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2025, 6, 7), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2025_08_16", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2025, 8, 16), HolidayType.GENERAL, "ভগবান শ্রীকৃষ্ণের জন্মাষ্টমী উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2025_10_02", "দুর্গাপূজা (বিজয়া দশমী)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2025, 10, 2), HolidayType.GENERAL, "শারদীয় দুর্গাপূজার বিজয়া দশমী উপলক্ষে সরকারি ছুটি।"),

    // --- 2026 ---
    h("bd_2026_01_17", "পবিত্র শবে মেরাজ (চাঁদ দেখার ওপর নির্ভরশীল)", "Shab-e-Meraj", LocalDate.of(2026, 1, 17), HolidayType.OPTIONAL_MUSLIM, "মুসলিম ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_01_23", "শ্রীশ্রী সরস্বতী পূজা", "Saraswati Puja", LocalDate.of(2026, 1, 23), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_02_04", "শব-ই-বরাত (চাঁদ দেখার ওপর নির্ভরশীল)", "Shab-e-Barat", LocalDate.of(2026, 2, 4), HolidayType.EXECUTIVE_ORDER, "নির্বাহী আদেশে সরকারি ছুটি।"),
    h("bd_2026_02_15", "শ্রীশ্রী শিবরাত্রি ব্রত", "Maha Shivaratri", LocalDate.of(2026, 2, 15), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_03_03", "শুভ দোলযাত্রা", "Dol Jatra", LocalDate.of(2026, 3, 3), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_03_17", "শব-ই-কদর (চাঁদ দেখার ওপর নির্ভরশীল)", "Shab-e-Qadr", LocalDate.of(2026, 3, 17), HolidayType.GENERAL, "পবিত্র লাইলাতুল কদর উপলক্ষে ছুটি।"),
    h("bd_2026_03_20", "জুমাতুল বিদা ও ঈদ-উল-ফিতর পূর্ব ছুটি", "Jumatul Wida / Eid Holiday", LocalDate.of(2026, 3, 20), HolidayType.EXECUTIVE_ORDER, "চাঁদ দেখার ওপর নির্ভরশীল।"),
    h("bd_2026_03_21", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2026, 3, 21), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2026_04_05", "ইস্টার সানডে", "Easter Sunday", LocalDate.of(2026, 4, 5), HolidayType.OPTIONAL_CHRISTIAN, "খ্রিস্টান ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_05_01_buddha", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2026, 5, 1), HolidayType.GENERAL, "বৈশাখী পূর্ণিমা ও গৌতম বুদ্ধের স্মরণে সাধারণ ছুটি।"),
    h("bd_2026_05_27", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2026, 5, 27), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2026_06_17", "হিজরি নববর্ষ (পবিত্র মহররম)", "Hijri New Year", LocalDate.of(2026, 6, 17), HolidayType.OPTIONAL_MUSLIM, "মুসলিম ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_06_26", "পবিত্র আশুরা (চাঁদ দেখার ওপর নির্ভরশীল)", "Ashura", LocalDate.of(2026, 6, 26), HolidayType.EXECUTIVE_ORDER, "নির্বাহী আদেশে সরকারি ছুটি।"),
    h("bd_2026_08_26", "ঈদে মিলাদুন্নবী (সা.) (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-e-Miladunnabi", LocalDate.of(2026, 8, 26), HolidayType.GENERAL, "সাধারণ ছুটি।"),
    h("bd_2026_09_02", "আখেরী চাহার সোম্বা", "Akhari Chahar Somba", LocalDate.of(2026, 9, 2), HolidayType.OPTIONAL_MUSLIM, "মুসলিম ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_09_04", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2026, 9, 4), HolidayType.GENERAL, "শ্রীকৃষ্ণের জন্মাষ্টমী উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2026_10_10", "শুভ মহালয়া", "Mahalaya", LocalDate.of(2026, 10, 10), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_10_19", "শারদীয় দুর্গাপূজা (মহানবমী)", "Durga Puja (Mahanavami)", LocalDate.of(2026, 10, 19), HolidayType.EXECUTIVE_ORDER, "দুর্গাপূজা উপলক্ষে নির্বাহী আদেশে ছুটি।"),
    h("bd_2026_10_20", "শারদীয় দুর্গাপূজা (বিজয়া দশমী)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2026, 10, 20), HolidayType.GENERAL, "বিজয়া দশমী উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2026_10_22", "ফাতেহা-ই-ইয়াজদাহম", "Fateha-i-Yajdaham", LocalDate.of(2026, 10, 22), HolidayType.OPTIONAL_MUSLIM, "মুসলিম ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_10_25", "শ্রীশ্রী লক্ষ্মীপূজা", "Lakshmi Puja", LocalDate.of(2026, 10, 25), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_10_26", "প্রবারণা পূর্ণিমা (আশ্বিনী পূর্ণিমা)", "Prabarana Purnima", LocalDate.of(2026, 10, 26), HolidayType.OPTIONAL_BUDDHIST, "বৌদ্ধ ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2026_11_08", "শ্রীশ্রী শ্যামাপূজা", "Shyama Puja", LocalDate.of(2026, 11, 8), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),

    // --- 2027 ---
    h("bd_2027_01_24", "শব-ই-বরাত (চাঁদ দেখার ওপর নির্ভরশীল)", "Shab-e-Barat", LocalDate.of(2027, 1, 24), HolidayType.EXECUTIVE_ORDER, "নির্বাহী আদেশে সরকারি ছুটি।"),
    h("bd_2027_02_11", "শ্রীশ্রী সরস্বতী পূজা", "Saraswati Puja", LocalDate.of(2027, 2, 11), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2027_03_06", "শ্রীশ্রী শিবরাত্রি ব্রত", "Maha Shivaratri", LocalDate.of(2027, 3, 6), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2027_03_10", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2027, 3, 10), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2027_05_17", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2027, 5, 17), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2027_05_20", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2027, 5, 20), HolidayType.GENERAL, "বৈশাখী পূর্ণিমা ও বুদ্ধ পূর্ণিমা উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2027_06_15", "পবিত্র আশুরা (চাঁদ দেখার ওপর নির্ভরশীল)", "Ashura", LocalDate.of(2027, 6, 15), HolidayType.EXECUTIVE_ORDER, "নির্বাহী আদেশে ছুটি।"),
    h("bd_2027_08_15", "ঈদে মিলাদুন্নবী (সা.) (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-e-Miladunnabi", LocalDate.of(2027, 8, 15), HolidayType.GENERAL, "সাধারণ ছুটি।"),
    h("bd_2027_08_25", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2027, 8, 25), HolidayType.GENERAL, "সাধারণ ছুটি।"),
    h("bd_2027_10_10", "বিজয়া দশমী (দুর্গাপূজা)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2027, 10, 10), HolidayType.GENERAL, "সাধারণ ছুটি।"),
    h("bd_2027_10_29", "শ্রীশ্রী শ্যামাপূজা", "Shyama Puja", LocalDate.of(2027, 10, 29), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),

    // --- 2028 ---
    h("bd_2028_01_14", "শব-ই-বরাত (চাঁদ দেখার ওপর নির্ভরশীল)", "Shab-e-Barat", LocalDate.of(2028, 1, 14), HolidayType.EXECUTIVE_ORDER, "নির্বাহী আদেশে সরকারি ছুটি।"),
    h("bd_2028_02_01", "শ্রীশ্রী সরস্বতী পূজা", "Saraswati Puja", LocalDate.of(2028, 2, 1), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2028_02_27", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2028, 2, 27), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2028_05_05", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2028, 5, 5), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2028_05_08", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2028, 5, 8), HolidayType.GENERAL, "গৌতম বুদ্ধের জন্মতিথি উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2028_08_13", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2028, 8, 13), HolidayType.GENERAL, "ভগবান শ্রীকৃষ্ণের জন্মাষ্টমী উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2028_09_28", "বিজয়া দশমী (দুর্গাপূজা)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2028, 9, 28), HolidayType.GENERAL, "শারদীয় দুর্গাপূজার বিজয়া দশমী।"),

    // --- 2029 ---
    h("bd_2029_01_20", "শ্রীশ্রী সরস্বতী পূজা", "Saraswati Puja", LocalDate.of(2029, 1, 20), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2029_02_15", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2029, 2, 15), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2029_04_24", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2029, 4, 24), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2029_05_27", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2029, 5, 27), HolidayType.GENERAL, "গৌতম বুদ্ধের পবিত্র পূর্ণিমা দিবস।"),
    h("bd_2029_09_01", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2029, 9, 1), HolidayType.GENERAL, "শ্রীকৃষ্ণের জন্মাষ্টমী।"),
    h("bd_2029_10_18", "বিজয়া দশমী (দুর্গাপূজা)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2029, 10, 18), HolidayType.GENERAL, "শারদীয় দুর্গাপূজার বিজয়া দশমী।"),

    // --- 2030 ---
    h("bd_2030_02_05", "ঈদ-উল-ফিতর (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Fitr", LocalDate.of(2030, 2, 5), HolidayType.GENERAL, "পবিত্র ঈদ-উল-ফিতর।"),
    h("bd_2030_02_08", "শ্রীশ্রী সরস্বতী পূজা", "Saraswati Puja", LocalDate.of(2030, 2, 8), HolidayType.OPTIONAL_HINDU, "হিন্দু ধর্মাবলম্বীদের ঐচ্ছিক ছুটি।"),
    h("bd_2030_04_14_eid", "ঈদ-উল-আযহা (চাঁদ দেখার ওপর নির্ভরশীল)", "Eid-ul-Azha", LocalDate.of(2030, 4, 14), HolidayType.GENERAL, "পবিত্র ঈদ-উল-আযহা।"),
    h("bd_2030_05_17", "বুদ্ধ পূর্ণিমা", "Buddha Purnima", LocalDate.of(2030, 5, 17), HolidayType.GENERAL, "বুদ্ধ পূর্ণিমা উপলক্ষে সাধারণ ছুটি।"),
    h("bd_2030_08_21", "শুভ জন্মাষ্টমী", "Janmashtami", LocalDate.of(2030, 8, 21), HolidayType.GENERAL, "শুভ জন্মাষ্টমী।"),
    h("bd_2030_10_07", "বিজয়া দশমী (দুর্গাপূজা)", "Durga Puja (Vijaya Dashami)", LocalDate.of(2030, 10, 7), HolidayType.GENERAL, "শারদীয় দুর্গাপূজার বিজয়া দশমী।"),
  )

  val HOLIDAYS: List<GovernmentHoliday> by lazy {
    (2025..2030).flatMap { holidaysForYear(it) }
  }

  /**
   * Computes fixed + variable holidays for any requested year with strict deduplication.
   */
  fun holidaysForYear(year: Int): List<GovernmentHoliday> {
    val fixed = FIXED_ANNUAL_RULES.mapNotNull { it.instantiate(year) }
    val variable = VARIABLE_HOLIDAYS.filter { it.date.year == year }
    return (fixed + variable)
      .distinctBy { it.date to it.nameBn }
      .sortedBy { it.date }
  }

  fun holidaysForDate(date: LocalDate): List<GovernmentHoliday> =
    holidaysForYear(date.year).filter { it.date == date }

  private fun h(
    id: String,
    nameBn: String,
    nameEn: String,
    date: LocalDate,
    type: HolidayType,
    descBn: String,
  ) = GovernmentHoliday(id, nameBn, nameEn, date, type, descBn)
}

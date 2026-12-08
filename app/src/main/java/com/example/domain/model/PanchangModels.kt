package com.example.domain.model

import java.time.LocalDate
import java.time.ZonedDateTime

enum class AyanamshaMode(
  val labelBn: String,
  val shortLabelBn: String,
  val labelEn: String,
  val offsetAtJ2000Deg: Double,
) {
  LAHIRI("লাহিড়ী (চিত্রপক্ষ)", "লাহিড়ী", "Lahiri (Chitrapaksha)", 23.85708),
  RAMAN("বি. ভি. রমন", "রমন", "B. V. Raman", 22.41222),
  KP("কৃষ্ণমূর্তি (KP)", "কৃষ্ণমূর্তি", "Krishnamurti (KP)", 23.75806),
}

enum class EkadashiSchool(val labelBn: String, val labelEn: String) {
  VAISHNAVA("বৈষ্ণব / গৌড়ীয় (দশমী-বিদ্ধা মুক্ত)", "Vaishnava / Gaudiya (Pure)"),
  SMARTHA("স্মার্ত (সূর্যোদয় একাদশী)", "Smartha (Sunrise Tithi)"),
}

enum class Paksha(val nameBn: String, val nameEn: String) {
  SHUKLA("শুক্ল পক্ষ", "Shukla Paksha"),
  KRISHNA("কৃষ্ণ পক্ষ", "Krishna Paksha"),
}

data class TithiInfo(
  val number: Int, // 1..30 (1..15 Shukla, 16..30 Krishna)
  val nameBn: String,
  val nameEn: String,
  val paksha: Paksha,
  val startTime: ZonedDateTime,
  val endTime: ZonedDateTime,
) {
  val isEkadashi: Boolean get() = number == 11 || number == 26
  val isPurnima: Boolean get() = number == 15
  val isAmavasya: Boolean get() = number == 30
}

data class NakshatraInfo(
  val number: Int, // 1..27
  val nameBn: String,
  val nameEn: String,
  val lordBn: String,
  val startTime: ZonedDateTime,
  val endTime: ZonedDateTime,
)

data class YogaInfo(
  val number: Int, // 1..27
  val nameBn: String,
  val nameEn: String,
)

data class KaranaInfo(
  val number: Int, // 1..11
  val nameBn: String,
  val nameEn: String,
)

data class RashiInfo(
  val number: Int, // 1..12
  val nameBn: String,
  val nameEn: String,
  val symbol: String,
  val elementBn: String,
  val lordBn: String,
)

data class MuhurtaWindow(
  val titleBn: String,
  val titleEn: String,
  val start: ZonedDateTime,
  val end: ZonedDateTime,
  val isAuspicious: Boolean,
)

data class SunMoonTimes(
  val sunrise: ZonedDateTime,
  val sunset: ZonedDateTime,
  val solarNoon: ZonedDateTime,
  val moonrise: ZonedDateTime?,
  val moonset: ZonedDateTime?,
  val lunarIlluminationPercent: Int,
  val lunarAgeDays: Double,
  val lunarPhaseNameBn: String,
  val lunarPhaseNameEn: String,
)

data class EkadashiObservance(
  val isFastingDay: Boolean,
  val isParanaDay: Boolean,
  val ekadashiNameBn: String,
  val ekadashiNameEn: String,
  val paksha: Paksha,
  val paranaStart: ZonedDateTime?,
  val paranaEnd: ZonedDateTime?,
  val significanceBn: String,
)

data class PanchangDay(
  val gregorianDate: LocalDate,
  val bengaliCivilDate: BengaliDate,
  val bengaliSolarDate: BengaliDate,
  val lunarMasaBn: String,
  val lunarMasaEn: String,
  val isAdhikMasa: Boolean,
  val samvatVikram: Int,
  val shakaSamvat: Int,
  val tithi: TithiInfo,
  val nakshatra: NakshatraInfo,
  val yoga: YogaInfo,
  val karana: KaranaInfo,
  val moonRashi: RashiInfo,
  val sunRashi: RashiInfo,
  val sunMoon: SunMoonTimes,
  val rahuKaal: MuhurtaWindow,
  val gulikaKaal: MuhurtaWindow,
  val yamagandaKaal: MuhurtaWindow,
  val amritaYoga: MuhurtaWindow,
  val abhijitMuhurta: MuhurtaWindow,
  val brahmaMuhurta: MuhurtaWindow,
  val isSankranti: Boolean,
  val sankrantiNameBn: String?,
  val ekadashiObservance: EkadashiObservance?,
)

enum class FestivalCategory(val labelBn: String) {
  MAJOR_PUJA("প্রধান পূজা ও উৎসব"),
  EKADASHI("একাদশী ও ব্রত"),
  PURNIMA_AMAVASYA("পূর্ণিমা ও অমাবস্যা"),
  SANKRANTI("সংক্রান্তি ও পুণ্যস্নান"),
  OBSERVANCE("ধর্মীয় ও সাংস্কৃতিক দিবস"),
}

data class FestivalObservance(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val date: LocalDate,
  val category: FestivalCategory,
  val shortNoteBn: String,
  val significanceBn: String,
  val ritualsBn: String,
  val fastingRulesBn: String,
  val regionalNotesBn: String,
)

enum class HolidayType(val labelBn: String) {
  GENERAL("সাধারণ ছুটি"),
  EXECUTIVE_ORDER("নির্বাহী আদেশে ছুটি"),
  OPTIONAL_HINDU("ঐচ্ছিক ছুটি (হিন্দু)"),
  OPTIONAL_MUSLIM("ঐচ্ছিক ছুটি (মুসলিম)"),
  OPTIONAL_CHRISTIAN("ঐচ্ছিক ছুটি (খ্রিস্টান)"),
  OPTIONAL_BUDDHIST("ঐচ্ছিক ছুটি (বৌদ্ধ)"),
}

data class GovernmentHoliday(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val date: LocalDate,
  val type: HolidayType,
  val descriptionBn: String,
)

data class EclipseEvent(
  val id: String,
  val titleBn: String,
  val titleEn: String,
  val isSolar: Boolean,
  val typeBn: String,
  val date: LocalDate,
  val startBdt: String,
  val peakBdt: String,
  val endBdt: String,
  val visibleInBangladesh: Boolean,
  val visibilityNotesBn: String,
)

data class TideStationInfo(
  val id: String,
  val stationNameBn: String,
  val stationNameEn: String,
  val riverOrCoastBn: String,
  val highTide1: String,
  val lowTide1: String,
  val highTide2: String,
  val lowTide2: String,
  val tidalStateBn: String, // ভরা কোটাল / মরা কোটাল
  val estimatedRangeMeters: String,
)

data class FolkloreEntry(
  val id: String,
  val categoryBn: String, // তিল তত্ত্ব / টিকটিকি তত্ত্ব
  val bodyPartOrCueBn: String,
  val traditionalMeaningBn: String,
)

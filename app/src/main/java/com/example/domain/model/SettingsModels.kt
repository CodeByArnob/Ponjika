package com.example.domain.model

enum class ThemePreference(val labelBn: String, val shortLabelBn: String) {
  SYSTEM("সিস্টেম থিম", "সিস্টেম"),
  LIGHT("হালকা (Frosted Sage)", "হালকা"),
  DARK("গাঢ় (Luminous Emerald)", "গাঢ়"),
}

enum class BengaliFontOption(val labelBn: String, val labelEn: String) {
  NOTO_SANS_BENGALI("নোটো স্যান্স বাংলা", "Noto Sans Bengali"),
  HIND_SILIGURI("হিন্দ শিলিগুড়ি", "Hind Siliguri"),
  NOTO_SERIF_BENGALI("নোটো সেরিফ বাংলা (ঐতিহ্য)", "Noto Serif Bengali"),
}

enum class AnimationQuality(val labelBn: String, val shortLabelBn: String) {
  HIGH("উচ্চ (৬০fps পূর্ণ অ্যানিমেশন)", "উচ্চ"),
  BALANCED("সুষম (ব্যাটারি সাশ্রয়ী)", "সুষম"),
  MINIMAL("স্থির (ন্যূনতম গতি)", "স্থির"),
}

data class NotificationPreferences(
  val masterEnabled: Boolean = true,
  val ekadashiReminder: Boolean = true,
  val ekadashiEveReminder: Boolean = true,
  val paranaReminder: Boolean = true,
  val purnimaAmavasyaReminder: Boolean = true,
  val majorFestivalReminder: Boolean = true,
  val dailyPanchangMorning: Boolean = false,
  val holidayReminder: Boolean = true,
  val reminderHour: Int = 6,
  val reminderMinute: Int = 30,
)

data class JapaProgress(
  val currentBeads: Int = 0,
  val targetPerMala: Int = 108,
  val completedMalas: Int = 0,
  val lifetimeBeads: Long = 0L,
)

data class PonjikaSettings(
  val themePreference: ThemePreference = ThemePreference.LIGHT,
  val bengaliFont: BengaliFontOption = BengaliFontOption.NOTO_SANS_BENGALI,
  val fontScale: Float = 1.0f,
  val calendarConvention: CalendarConvention = CalendarConvention.BANGLADESH_REVISED,
  val ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
  val ekadashiSchool: EkadashiSchool = EkadashiSchool.VAISHNAVA,
  val selectedLocation: GeoLocation = PresetLocations.DHAKA,
  val useGpsLocation: Boolean = false,
  val hapticsEnabled: Boolean = true,
  val animationQuality: AnimationQuality = AnimationQuality.HIGH,
  val reducedMotion: Boolean = false,
  val notifications: NotificationPreferences = NotificationPreferences(),
  val hasSeenOnboarding: Boolean = false,
)

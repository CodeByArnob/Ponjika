package com.example.domain.model

data class GeoLocation(
  val id: String,
  val nameBn: String,
  val nameEn: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneId: String,
  val isGps: Boolean = false,
)

object PresetLocations {
  val DHAKA = GeoLocation("dhaka", "ঢাকা", "Dhaka", 23.8103, 90.4125, "Asia/Dhaka")

  val ALL = listOf(
    DHAKA,
    GeoLocation("chattogram", "চট্টগ্রাম", "Chattogram", 22.3569, 91.7832, "Asia/Dhaka"),
    GeoLocation("sylhet", "সিলেট", "Sylhet", 24.8949, 91.8687, "Asia/Dhaka"),
    GeoLocation("rajshahi", "রাজশাহী", "Rajshahi", 24.3745, 88.6042, "Asia/Dhaka"),
    GeoLocation("khulna", "খুলনা", "Khulna", 22.8456, 89.5403, "Asia/Dhaka"),
    GeoLocation("barishal", "বরিশাল", "Barishal", 22.7010, 90.3535, "Asia/Dhaka"),
    GeoLocation("rangpur", "রংপুর", "Rangpur", 25.7439, 89.2752, "Asia/Dhaka"),
    GeoLocation("mymensingh", "ময়মনসিংহ", "Mymensingh", 24.7471, 90.4203, "Asia/Dhaka"),
    GeoLocation("cumilla", "কুমিল্লা", "Cumilla", 23.4607, 91.1809, "Asia/Dhaka"),
    GeoLocation("coxs_bazar", "কক্সবাজার", "Cox's Bazar", 21.4272, 92.0058, "Asia/Dhaka"),
    GeoLocation("bogura", "বগুড়া", "Bogura", 24.8465, 89.3773, "Asia/Dhaka"),
    GeoLocation("jessore", "যশোর", "Jashore", 23.1664, 89.2081, "Asia/Dhaka"),
    GeoLocation("dinajpur", "দিনাজপুর", "Dinajpur", 25.6279, 88.6332, "Asia/Dhaka"),
    GeoLocation("kolkata", "কলকাতা", "Kolkata", 22.5726, 88.3639, "Asia/Kolkata"),
    GeoLocation("agartala", "আগরতলা", "Agartala", 23.8315, 91.2868, "Asia/Kolkata"),
    GeoLocation("london", "লন্ডন", "London", 51.5072, -0.1276, "Europe/London"),
    GeoLocation("new_york", "নিউ ইয়র্ক", "New York", 40.7128, -74.0060, "America/New_York"),
  )
}

data class WeatherForecastDay(
  val dateIso: String,
  val weatherCode: Int,
  val tempMaxC: Double,
  val tempMinC: Double,
  val rainProbabilityPercent: Int = 0,
)

data class WeatherSnapshot(
  val locationNameBn: String,
  val temperatureC: Double,
  val apparentTempC: Double,
  val humidityPercent: Int,
  val windSpeedKmh: Double,
  val rainProbabilityPercent: Int = 0,
  val weatherCode: Int,
  val isDay: Boolean,
  val fetchedAtEpochMs: Long,
  val dailyForecast: List<WeatherForecastDay>,
  val isFromCache: Boolean = false,
) {
  fun conditionLabelBn(): String = weatherCodeToBn(weatherCode)
}

sealed interface WeatherUiState {
  data object Loading : WeatherUiState
  data class Ready(val snapshot: WeatherSnapshot, val isOffline: Boolean) : WeatherUiState
  data class OfflineNoCache(val messageBn: String) : WeatherUiState
}

fun weatherCodeToBn(code: Int): String = when (code) {
  0 -> "পরিষ্কার আকাশ"
  1, 2 -> "আংশিক মেঘলা"
  3 -> "মেঘাচ্ছন্ন"
  45, 48 -> "কুয়াশা"
  51, 53, 55 -> "গুঁড়ি গুঁড়ি বৃষ্টি"
  61, 63, 65 -> "বৃষ্টি"
  80, 81, 82 -> "ভারী বর্ষণ"
  95, 96, 99 -> "বজ্রসহ বৃষ্টি"
  else -> "পরিবর্তনশীল আবহাওয়া"
}

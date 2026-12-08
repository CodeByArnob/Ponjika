package com.example.data.remote

import com.example.data.local.WeatherCacheDao
import com.example.data.local.WeatherCacheEntity
import com.example.domain.model.GeoLocation
import com.example.domain.model.WeatherForecastDay
import com.example.domain.model.WeatherSnapshot
import com.example.domain.model.WeatherUiState
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
  val current: CurrentWeatherDto?,
  val hourly: HourlyWeatherDto? = null,
  val daily: DailyWeatherDto?,
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
  @param:Json(name = "temperature_2m") val temperature2m: Double,
  @param:Json(name = "apparent_temperature") val apparentTemperature: Double,
  @param:Json(name = "relative_humidity_2m") val relativeHumidity2m: Int,
  @param:Json(name = "wind_speed_10m") val windSpeed10m: Double,
  @param:Json(name = "weather_code") val weatherCode: Int,
  @param:Json(name = "is_day") val isDay: Int,
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
  val time: List<String> = emptyList(),
  @param:Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
  val time: List<String>,
  @param:Json(name = "weather_code") val weatherCode: List<Int>,
  @param:Json(name = "temperature_2m_max") val temperature2mMax: List<Double>,
  @param:Json(name = "temperature_2m_min") val temperature2mMin: List<Double>,
  @param:Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?>? = null,
)

interface OpenMeteoApi {
  @GET("v1/forecast")
  suspend fun getForecast(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day",
    @Query("hourly") hourly: String = "precipitation_probability",
    @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
    @Query("forecast_days") forecastDays: Int = 4,
    @Query("timezone") timezone: String = "auto",
  ): OpenMeteoResponse
}

class WeatherRepository(
  private val cacheDao: WeatherCacheDao,
  apiOverride: OpenMeteoApi? = null,
) {
  private val api: OpenMeteoApi by lazy {
    apiOverride ?: run {
      val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .build()
      val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
      Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoApi::class.java)
    }
  }

  suspend fun fetchWeather(location: GeoLocation): WeatherUiState = withContext(Dispatchers.IO) {
    val cached = cacheDao.getForLocation(location.id)?.let { decodeCache(it) }
    try {
      val response = api.getForecast(
        latitude = location.latitude,
        longitude = location.longitude,
        timezone = location.timeZoneId,
      )
      val cur = response.current ?: return@withContext cachedStateOrOffline(cached)
      val dailyList = mutableListOf<WeatherForecastDay>()
      val d = response.daily
      if (d != null) {
        val count = minOf(d.time.size, d.weatherCode.size, d.temperature2mMax.size, d.temperature2mMin.size)
        for (i in 0 until count) {
          val rainMax = d.precipitationProbabilityMax?.getOrNull(i) ?: 0
          dailyList += WeatherForecastDay(
            dateIso = d.time[i],
            weatherCode = d.weatherCode[i],
            tempMaxC = d.temperature2mMax[i],
            tempMinC = d.temperature2mMin[i],
            rainProbabilityPercent = rainMax.coerceIn(0, 100),
          )
        }
      }

      val rainNow = resolveCurrentHourRainProbability(
        hourly = response.hourly,
        zoneIdStr = location.timeZoneId,
        fallbackDaily = dailyList.firstOrNull()?.rainProbabilityPercent ?: 0,
      )

      val snapshot = WeatherSnapshot(
        locationNameBn = location.nameBn,
        temperatureC = cur.temperature2m,
        apparentTempC = cur.apparentTemperature,
        humidityPercent = cur.relativeHumidity2m,
        windSpeedKmh = cur.windSpeed10m,
        rainProbabilityPercent = rainNow,
        weatherCode = cur.weatherCode,
        isDay = cur.isDay == 1,
        fetchedAtEpochMs = System.currentTimeMillis(),
        dailyForecast = dailyList,
        isFromCache = false,
      )
      cacheDao.upsert(encodeCache(location.id, snapshot))
      WeatherUiState.Ready(snapshot, isOffline = false)
    } catch (_: Exception) {
      cachedStateOrOffline(cached)
    }
  }

  private fun resolveCurrentHourRainProbability(
    hourly: HourlyWeatherDto?,
    zoneIdStr: String,
    fallbackDaily: Int,
  ): Int {
    if (hourly == null || hourly.time.isEmpty() || hourly.precipitationProbability.isEmpty()) {
      return fallbackDaily
    }
    val zone = runCatching { ZoneId.of(zoneIdStr) }.getOrElse { ZoneId.of("Asia/Dhaka") }
    val currentHourKey = LocalDateTime.now(zone).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00"))
    val idx = hourly.time.indexOfFirst { it.startsWith(currentHourKey.take(13)) }
    val value = if (idx in hourly.precipitationProbability.indices) {
      hourly.precipitationProbability[idx]
    } else {
      hourly.precipitationProbability.firstOrNull { it != null }
    }
    return (value ?: fallbackDaily).coerceIn(0, 100)
  }

  private fun cachedStateOrOffline(cached: WeatherSnapshot?): WeatherUiState {
    return if (cached != null) {
      WeatherUiState.Ready(cached.copy(isFromCache = true), isOffline = true)
    } else {
      WeatherUiState.OfflineNoCache("অফলাইন মোড — সংরক্ষিত আবহাওয়ার তথ্য নেই। ক্যালেন্ডার ও পঞ্জিকা সম্পূর্ণ সচল আছে।")
    }
  }

  private fun encodeCache(locationId: String, snapshot: WeatherSnapshot): WeatherCacheEntity {
    val obj = JSONObject().apply {
      put("locationNameBn", snapshot.locationNameBn)
      put("temperatureC", snapshot.temperatureC)
      put("apparentTempC", snapshot.apparentTempC)
      put("humidityPercent", snapshot.humidityPercent)
      put("windSpeedKmh", snapshot.windSpeedKmh)
      put("rainProbabilityPercent", snapshot.rainProbabilityPercent)
      put("weatherCode", snapshot.weatherCode)
      put("isDay", snapshot.isDay)
      val arr = JSONArray()
      snapshot.dailyForecast.forEach { f ->
        arr.put(JSONObject().apply {
          put("dateIso", f.dateIso)
          put("weatherCode", f.weatherCode)
          put("tempMaxC", f.tempMaxC)
          put("tempMinC", f.tempMinC)
          put("rainProbabilityPercent", f.rainProbabilityPercent)
        })
      }
      put("daily", arr)
    }
    return WeatherCacheEntity(
      locationId = locationId,
      locationNameBn = snapshot.locationNameBn,
      payloadJson = obj.toString(),
      fetchedAtEpochMs = snapshot.fetchedAtEpochMs,
    )
  }

  private fun decodeCache(entity: WeatherCacheEntity): WeatherSnapshot? = runCatching {
    val obj = JSONObject(entity.payloadJson)
    val arr = obj.optJSONArray("daily") ?: JSONArray()
    val daily = buildList {
      for (i in 0 until arr.length()) {
        val d = arr.getJSONObject(i)
        add(
          WeatherForecastDay(
            dateIso = d.getString("dateIso"),
            weatherCode = d.getInt("weatherCode"),
            tempMaxC = d.getDouble("tempMaxC"),
            tempMinC = d.getDouble("tempMinC"),
            rainProbabilityPercent = d.optInt("rainProbabilityPercent", 0),
          )
        )
      }
    }
    WeatherSnapshot(
      locationNameBn = obj.getString("locationNameBn"),
      temperatureC = obj.getDouble("temperatureC"),
      apparentTempC = obj.getDouble("apparentTempC"),
      humidityPercent = obj.getInt("humidityPercent"),
      windSpeedKmh = obj.getDouble("windSpeedKmh"),
      rainProbabilityPercent = obj.optInt("rainProbabilityPercent", 0),
      weatherCode = obj.getInt("weatherCode"),
      isDay = obj.getBoolean("isDay"),
      fetchedAtEpochMs = entity.fetchedAtEpochMs,
      dailyForecast = daily,
      isFromCache = true,
    )
  }.getOrNull()
}

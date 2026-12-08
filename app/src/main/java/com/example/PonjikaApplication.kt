package com.example

import android.app.Application
import com.example.data.local.PonjikaDatabase
import com.example.data.local.PonjikaRepository
import com.example.data.local.SettingsRepository
import com.example.data.remote.WeatherRepository
import com.example.notifications.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class PonjikaApplication : Application() {

  val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  val database: PonjikaDatabase by lazy { PonjikaDatabase.getInstance(this) }
  val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
  val ponjikaRepository: PonjikaRepository by lazy { PonjikaRepository(database, settingsRepository) }
  val weatherRepository: WeatherRepository by lazy { WeatherRepository(database.weatherCacheDao()) }

  override fun onCreate() {
    super.onCreate()
    NotificationScheduler.ensureChannels(this)
  }
}

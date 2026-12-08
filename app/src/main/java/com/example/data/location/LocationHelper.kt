package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.domain.model.GeoLocation
import com.example.domain.model.PresetLocations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class GpsFetchError {
  PERMISSION_REQUIRED,
  LOCATION_SERVICES_DISABLED,
  TIMEOUT_UNAVAILABLE,
}

object LocationHelper {

  fun hasCoarseLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED ||
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
      ) == PackageManager.PERMISSION_GRANTED
  }

  fun isDeviceLocationEnabled(context: Context): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
    return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
  }

  fun fetchBestCoarseLocation(
    context: Context,
    onSuccess: (Location) -> Unit,
    onFailure: (String) -> Unit,
  ) {
    fetchBestCoarseLocationWithStatus(
      context = context,
      onSuccess = onSuccess,
      onFailure = { _, messageBn -> onFailure(messageBn) },
    )
  }

  /**
   * Fast, deterministic location resolution:
   * 1. Returns immediately if a fresh (< 3 min) last-known location already exists.
   * 2. Verifies system Location toggle cleanly so the UI can open Location Settings in 1 tap.
   * 3. Races all enabled providers (FUSED / NETWORK / GPS) with a strict 4-second timeout and
   *    automatic fallback to any valid last-known fix so the button never hangs.
   */
  @SuppressLint("MissingPermission")
  fun fetchBestCoarseLocationWithStatus(
    context: Context,
    onSuccess: (Location) -> Unit,
    onFailure: (GpsFetchError, String) -> Unit,
  ) {
    if (!hasCoarseLocationPermission(context)) {
      onFailure(GpsFetchError.PERMISSION_REQUIRED, "লোকেশন অনুমতি প্রয়োজন।")
      return
    }

    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (lm == null) {
      onFailure(GpsFetchError.TIMEOUT_UNAVAILABLE, "লোকেশন সেবা পাওয়া যায়নি।")
      return
    }

    val lastKnown = bestLastKnownLocation(lm)
    val nowMs = System.currentTimeMillis()
    if (lastKnown != null && (nowMs - lastKnown.time) in 0L..180_000L) {
      onSuccess(lastKnown)
      return
    }

    val enabledProviders = buildList {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)
      ) {
        add(LocationManager.FUSED_PROVIDER)
      }
      if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
        add(LocationManager.NETWORK_PROVIDER)
      }
      if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        add(LocationManager.GPS_PROVIDER)
      }
    }

    val systemLocationOn = runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(enabledProviders.isNotEmpty())
    if (!systemLocationOn || enabledProviders.isEmpty()) {
      if (lastKnown != null) {
        onSuccess(lastKnown)
      } else {
        onFailure(
          GpsFetchError.LOCATION_SERVICES_DISABLED,
          "ফোনের লোকেশন (GPS) বন্ধ আছে — কুইক সেটিংস থেকে লোকেশন চালু করে 'আবার চেষ্টা' চাপুন।"
        )
      }
      return
    }

    val completed = AtomicBoolean(false)
    val pendingCount = AtomicInteger(enabledProviders.size)
    val signals = mutableListOf<CancellationSignal>()
    val mainHandler = Handler(Looper.getMainLooper())
    val mainExecutor = ContextCompat.getMainExecutor(context)

    fun cancelAll() {
      signals.forEach { sig -> runCatching { sig.cancel() } }
    }

    val timeoutRunnable = Runnable {
      if (completed.compareAndSet(false, true)) {
        cancelAll()
        if (lastKnown != null) {
          onSuccess(lastKnown)
        } else {
          onFailure(
            GpsFetchError.TIMEOUT_UNAVAILABLE,
            "বর্তমান অবস্থান নির্ণয় করা যায়নি; ওয়াই-ফাই/মোবাইল ডেটা বা খোলা আকাশের নিচে আবার চেষ্টা করুন।"
          )
        }
      }
    }
    mainHandler.postDelayed(timeoutRunnable, 4_000L)

    enabledProviders.forEach { provider ->
      val cancelSignal = CancellationSignal()
      signals += cancelSignal
      runCatching {
        LocationManagerCompat.getCurrentLocation(
          lm,
          provider,
          cancelSignal,
          mainExecutor,
        ) { loc ->
          if (loc != null && completed.compareAndSet(false, true)) {
            mainHandler.removeCallbacks(timeoutRunnable)
            cancelAll()
            onSuccess(loc)
          } else if (pendingCount.decrementAndGet() <= 0 && completed.compareAndSet(false, true)) {
            mainHandler.removeCallbacks(timeoutRunnable)
            if (lastKnown != null) {
              onSuccess(lastKnown)
            } else {
              onFailure(
                GpsFetchError.TIMEOUT_UNAVAILABLE,
                "বর্তমান অবস্থান পাওয়া যায়নি; ম্যানুয়াল শহর নির্বাচন করুন বা কিছুক্ষণ পর আবার চেষ্টা করুন।"
              )
            }
          }
        }
      }.onFailure {
        if (pendingCount.decrementAndGet() <= 0 && completed.compareAndSet(false, true)) {
          mainHandler.removeCallbacks(timeoutRunnable)
          if (lastKnown != null) {
            onSuccess(lastKnown)
          } else {
            onFailure(
              GpsFetchError.TIMEOUT_UNAVAILABLE,
              "বর্তমান অবস্থান পাওয়া যায়নি; অনুগ্রহ করে আবার চেষ্টা করুন।"
            )
          }
        }
      }
    }
  }

  @SuppressLint("MissingPermission")
  private fun bestLastKnownLocation(lm: LocationManager): Location? {
    val providers = buildList {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        add(LocationManager.FUSED_PROVIDER)
      }
      add(LocationManager.GPS_PROVIDER)
      add(LocationManager.NETWORK_PROVIDER)
      add(LocationManager.PASSIVE_PROVIDER)
    }
    var best: Location? = null
    for (p in providers) {
      val candidate = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
      if (candidate.latitude == 0.0 && candidate.longitude == 0.0) continue
      if (best == null || candidate.time > best.time) {
        best = candidate
      }
    }
    return best
  }

  /**
   * Resolves a readable Bengali locality/city name from GPS coordinates:
   * 1. Matches nearest preset city within 28 km for instant Bengali localization.
   * 2. Falls back to Android [Geocoder] in bn-BD / English locale on [Dispatchers.IO] (2.2s timeout).
   * 3. Falls back to formatted coordinates if offline outside preset cities.
   */
  suspend fun resolvePlaceNameBn(
    context: Context,
    latitude: Double,
    longitude: Double,
  ): GeoLocation = withContext(Dispatchers.IO) {
    val nearestPreset = PresetLocations.ALL
      .map { it to haversineKm(latitude, longitude, it.latitude, it.longitude) }
      .minByOrNull { it.second }

    if (nearestPreset != null && nearestPreset.second <= 28.0) {
      val city = nearestPreset.first
      return@withContext GeoLocation(
        id = "gps_current",
        nameBn = city.nameBn,
        nameEn = city.nameEn,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = java.time.ZoneId.systemDefault().id,
        isGps = true,
      )
    }

    val bnAddr = withTimeoutOrNull(2_200L) {
      reverseGeocode(context, latitude, longitude, Locale.forLanguageTag("bn-BD"))
    }
    val enAddr = bnAddr ?: withTimeoutOrNull(2_200L) {
      reverseGeocode(context, latitude, longitude, Locale.ENGLISH)
    }

    val placeBn = bnAddr?.let { extractLocality(it) }
      ?: enAddr?.let { extractLocality(it) }
      ?: "জিপিএস (${String.format(Locale.US, "%.2f", latitude)}, ${String.format(Locale.US, "%.2f", longitude)})"
    val placeEn = enAddr?.let { extractLocality(it) } ?: "Current GPS"

    GeoLocation(
      id = "gps_current",
      nameBn = placeBn,
      nameEn = placeEn,
      latitude = latitude,
      longitude = longitude,
      timeZoneId = java.time.ZoneId.systemDefault().id,
      isGps = true,
    )
  }

  private fun extractLocality(address: Address): String? {
    val parts = listOfNotNull(
      address.locality?.takeIf { it.isNotBlank() },
      address.subAdminArea?.takeIf { it.isNotBlank() },
      address.adminArea?.takeIf { it.isNotBlank() },
    )
    return parts.firstOrNull()
  }

  @Suppress("DEPRECATION")
  private suspend fun reverseGeocode(
    context: Context,
    lat: Double,
    lon: Double,
    locale: Locale,
  ): Address? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, locale)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      suspendCancellableCoroutine { cont ->
        runCatching {
          geocoder.getFromLocation(lat, lon, 1) { addresses ->
            if (cont.isActive) cont.resume(addresses.firstOrNull())
          }
        }.onFailure {
          if (cont.isActive) cont.resume(null)
        }
      }
    } else {
      runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
    }
  }

  private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
      cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
  }
}

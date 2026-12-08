package com.example.domain.panchang

import com.example.domain.model.AyanamshaMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure-Kotlin astronomical ephemeris based on Jean Meeus ("Astronomical Algorithms", 2nd ed.)
 * truncated VSOP87 solar series (Ch. 25) and ELP-2000/82 lunar series (Ch. 47).
 *
 * Typical accuracy for Sun/Moon ecliptic longitudes: ~0.5 to 1.5 arcminutes (~1-3 min in Tithi/Nakshatra).
 */
object AstronomicalEphemeris {

  private const val DEG_TO_RAD = PI / 180.0
  private const val RAD_TO_DEG = 180.0 / PI

  fun toJulianDay(instant: Instant): Double =
    2440587.5 + instant.epochSecond / 86400.0 + instant.nano / 86_400_000_000_000.0

  fun toInstant(jd: Double): Instant {
    val epochSecondsDouble = (jd - 2440587.5) * 86400.0
    val seconds = floor(epochSecondsDouble).toLong()
    val nanos = ((epochSecondsDouble - seconds) * 1_000_000_000.0).toLong().coerceIn(0L, 999_999_999L)
    return Instant.ofEpochSecond(seconds, nanos)
  }

  fun normalizeDeg(deg: Double): Double {
    val m = deg % 360.0
    return if (m < 0.0) m + 360.0 else m
  }

  fun wrapSigned180(deg: Double): Double {
    var d = normalizeDeg(deg)
    if (d > 180.0) d -= 360.0
    return d
  }

  /**
   * Approximate Delta-T (TT - UT) in seconds for modern epochs (1950-2050).
   */
  fun deltaTSeconds(jd: Double): Double {
    val approxYear = 2000.0 + (jd - 2451545.0) / 365.25
    val t = approxYear - 2000.0
    return 62.92 + 0.32217 * t + 0.005589 * t * t
  }

  fun toJde(jd: Double): Double = jd + deltaTSeconds(jd) / 86400.0

  fun solarApparentLongitudeDeg(jd: Double): Double {
    val jde = toJde(jd)
    val t = (jde - 2451545.0) / 36525.0
    val t2 = t * t
    val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t2)
    val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t2)
    val mRad = m * DEG_TO_RAD
    val c = (1.914602 - 0.004817 * t - 0.000014 * t2) * sin(mRad) +
      (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
      0.000289 * sin(3.0 * mRad)
    val trueLon = l0 + c
    val omega = (125.04 - 1934.136 * t) * DEG_TO_RAD
    return normalizeDeg(trueLon - 0.00569 - 0.00478 * sin(omega))
  }

  data class LunarPosition(
    val apparentLongitudeDeg: Double,
    val latitudeDeg: Double,
    val distanceKm: Double,
    val horizontalParallaxDeg: Double,
  )

  fun lunarPosition(jd: Double): LunarPosition {
    val jde = toJde(jd)
    val t = (jde - 2451545.0) / 36525.0
    val t2 = t * t
    val t3 = t2 * t
    val t4 = t3 * t

    val lPrime = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
    val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0)
    val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
    val mPrime = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0)
    val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0)

    val a1 = normalizeDeg(119.75 + 131.849 * t) * DEG_TO_RAD
    val a2 = normalizeDeg(53.09 + 479264.290 * t) * DEG_TO_RAD
    val a3 = normalizeDeg(313.45 + 481266.484 * t) * DEG_TO_RAD

    val e = 1.0 - 0.002516 * t - 0.0000074 * t2
    val e2 = e * e

    val dR = d * DEG_TO_RAD
    val mR = m * DEG_TO_RAD
    val mpR = mPrime * DEG_TO_RAD
    val fR = f * DEG_TO_RAD
    val lpR = lPrime * DEG_TO_RAD

    // Principal Meeus Table 47.A terms for longitude (0.000001 deg) and distance (0.001 km)
    var sumL = 0.0
    var sumR = 0.0

    fun addLon(cd: Int, cm: Int, cmp: Int, cf: Int, coeffL: Double, coeffR: Double = 0.0) {
      val arg = cd * dR + cm * mR + cmp * mpR + cf * fR
      val scale = when (kotlin.math.abs(cm)) {
        1 -> e
        2 -> e2
        else -> 1.0
      }
      sumL += coeffL * scale * sin(arg)
      if (coeffR != 0.0) sumR += coeffR * scale * cos(arg)
    }

    addLon(0, 0, 1, 0, 6288774.0, -20905355.0)
    addLon(2, 0, -1, 0, 1274027.0, -3699111.0)
    addLon(2, 0, 0, 0, 658314.0, -2955968.0)
    addLon(0, 0, 2, 0, 213618.0, -569925.0)
    addLon(0, 1, 0, 0, -185116.0, 48888.0)
    addLon(0, 0, 0, 2, -114332.0, -3149.0)
    addLon(2, 0, -2, 0, 58793.0, 246158.0)
    addLon(2, -1, -1, 0, 57066.0, -152138.0)
    addLon(2, 0, 1, 0, 53322.0, -170733.0)
    addLon(2, -1, 0, 0, 45758.0, -204586.0)
    addLon(0, 1, -1, 0, -40923.0, -129620.0)
    addLon(1, 0, 0, 0, -34720.0, 108743.0)
    addLon(0, 1, 1, 0, -30383.0, 104755.0)
    addLon(2, 0, 0, -2, 15327.0, 10321.0)
    addLon(0, 0, 1, 2, -12528.0, 0.0)
    addLon(0, 0, 1, -2, 10980.0, 79661.0)
    addLon(4, 0, -1, 0, 10675.0, -34782.0)
    addLon(0, 0, 3, 0, 10034.0, -23210.0)
    addLon(4, 0, -2, 0, 8548.0, -21636.0)
    addLon(2, 1, -1, 0, -7888.0, 24208.0)
    addLon(2, 1, 0, 0, -6766.0, 30824.0)
    addLon(1, 0, -1, 0, -5163.0, -8379.0)
    addLon(1, 1, 0, 0, 4987.0, -16675.0)
    addLon(2, -1, 1, 0, 4036.0, -12831.0)
    addLon(2, 0, 2, 0, 3994.0, -10445.0)
    addLon(4, 0, 0, 0, 3861.0, -11650.0)
    addLon(2, 0, -3, 0, 3665.0, 14403.0)
    addLon(0, 1, -2, 0, -2689.0, -7003.0)
    addLon(2, 0, -1, 2, -2602.0, 0.0)
    addLon(2, -1, -2, 0, 2390.0, 10056.0)
    addLon(1, 0, 1, 0, -2348.0, 6322.0)
    addLon(2, -2, 0, 0, 2236.0, -9884.0)
    addLon(0, 1, 2, 0, -2120.0, 5751.0)
    addLon(0, 2, 0, 0, -2069.0, 0.0)
    addLon(2, -2, -1, 0, 2048.0, -4950.0)
    addLon(2, 0, 1, -2, -1773.0, 4130.0)
    addLon(2, 0, 0, 2, -1595.0, 0.0)
    addLon(4, -1, -1, 0, 1215.0, -3958.0)
    addLon(0, 0, 2, 2, -1110.0, 0.0)
    addLon(3, 0, -1, 0, -892.0, 3258.0)
    addLon(2, 1, 1, 0, -810.0, 2616.0)
    addLon(4, -1, -2, 0, 759.0, -1897.0)
    addLon(0, 2, -1, 0, -713.0, -2117.0)
    addLon(2, 2, -1, 0, -700.0, 2354.0)

    sumL += 3958.0 * sin(a1) + 1962.0 * sin(lpR - fR) + 318.0 * sin(a2)

    // Principal latitude terms (0.000001 deg)
    var sumB = 0.0
    fun addLat(cd: Int, cm: Int, cmp: Int, cf: Int, coeffB: Double) {
      val arg = cd * dR + cm * mR + cmp * mpR + cf * fR
      val scale = when (kotlin.math.abs(cm)) {
        1 -> e
        2 -> e2
        else -> 1.0
      }
      sumB += coeffB * scale * sin(arg)
    }

    addLat(0, 0, 0, 1, 5128122.0)
    addLat(0, 0, 1, 1, 280602.0)
    addLat(0, 0, 1, -1, 277693.0)
    addLat(2, 0, 0, -1, 173237.0)
    addLat(2, 0, -1, 1, 55413.0)
    addLat(2, 0, -1, -1, 46271.0)
    addLat(2, 0, 0, 1, 32573.0)
    addLat(0, 0, 2, 1, 17198.0)
    addLat(2, 0, 1, -1, 9266.0)
    addLat(0, 0, 2, -1, 8822.0)
    addLat(2, -1, 0, -1, 8216.0)
    addLat(2, 0, -2, -1, 4324.0)
    addLat(2, 0, 1, 1, 4200.0)
    addLat(2, 1, 0, -1, -3359.0)
    addLat(2, -1, -1, 1, 2463.0)
    addLat(2, -1, 0, 1, 2211.0)

    sumB += -2235.0 * sin(lpR) + 382.0 * sin(a3) + 175.0 * sin(a1 - fR) + 175.0 * sin(a1 + fR)

    val omega = (125.04452 - 1934.136261 * t) * DEG_TO_RAD
    val nutationLonDeg = (-17.20 * sin(omega) - 1.32 * sin(2.0 * lPrime * DEG_TO_RAD)) / 3600.0

    val lon = normalizeDeg(lPrime + sumL / 1_000_000.0 + nutationLonDeg)
    val lat = sumB / 1_000_000.0
    val distKm = 385000.56 + sumR / 1000.0
    val parallaxDeg = asin(6378.14 / distKm) * RAD_TO_DEG

    return LunarPosition(lon, lat, distKm, parallaxDeg)
  }

  fun ayanamshaDeg(jd: Double, mode: AyanamshaMode): Double {
    val t = (toJde(jd) - 2451545.0) / 36525.0
    val omega = (125.04452 - 1934.136261 * t) * DEG_TO_RAD
    val nutationLonDeg = (-17.20 * sin(omega)) / 3600.0
    return mode.offsetAtJ2000Deg + 1.39697128 * t + 0.0003086 * t * t + nutationLonDeg
  }

  fun solarSiderealLongitudeDeg(jd: Double, mode: AyanamshaMode): Double =
    normalizeDeg(solarApparentLongitudeDeg(jd) - ayanamshaDeg(jd, mode))

  fun lunarSiderealLongitudeDeg(jd: Double, mode: AyanamshaMode): Double =
    normalizeDeg(lunarPosition(jd).apparentLongitudeDeg - ayanamshaDeg(jd, mode))

  /**
   * Elongation (Moon - Sun) in [0, 360) degrees.
   */
  fun lunarSolarElongationDeg(jd: Double): Double =
    normalizeDeg(lunarPosition(jd).apparentLongitudeDeg - solarApparentLongitudeDeg(jd))

  fun lunarIlluminationPercent(jd: Double): Int {
    val el = lunarSolarElongationDeg(jd) * DEG_TO_RAD
    return (((1.0 - cos(el)) / 2.0) * 100.0).toInt().coerceIn(0, 100)
  }

  fun lunarAgeDays(jd: Double): Double =
    (lunarSolarElongationDeg(jd) / 360.0) * 29.530588861

  private fun greenwichMeanSiderealTimeDeg(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    return normalizeDeg(
      280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t - t * t * t / 38710000.0
    )
  }

  private fun trueObliquityRad(jd: Double): Double {
    val t = (toJde(jd) - 2451545.0) / 36525.0
    val eps0 = 23.43929111 - 0.01300417 * t
    val omega = (125.04452 - 1934.136261 * t) * DEG_TO_RAD
    return (eps0 + (9.20 * cos(omega)) / 3600.0) * DEG_TO_RAD
  }

  fun solarAltitudeDeg(jd: Double, latDeg: Double, lonDeg: Double): Double {
    val lam = solarApparentLongitudeDeg(jd) * DEG_TO_RAD
    val eps = trueObliquityRad(jd)
    val ra = atan2(cos(eps) * sin(lam), cos(lam))
    val dec = asin(sin(eps) * sin(lam))
    val lst = (greenwichMeanSiderealTimeDeg(jd) + lonDeg) * DEG_TO_RAD
    val ha = lst - ra
    val latR = latDeg * DEG_TO_RAD
    return asin(sin(latR) * sin(dec) + cos(latR) * cos(dec) * cos(ha)) * RAD_TO_DEG
  }

  fun lunarTopocentricAltitudeDeg(jd: Double, latDeg: Double, lonDeg: Double): Double {
    val pos = lunarPosition(jd)
    val lam = pos.apparentLongitudeDeg * DEG_TO_RAD
    val bet = pos.latitudeDeg * DEG_TO_RAD
    val eps = trueObliquityRad(jd)
    val ra = atan2(sin(lam) * cos(eps) - tan(bet) * sin(eps), cos(lam))
    val dec = asin(sin(bet) * cos(eps) + cos(bet) * sin(eps) * sin(lam))
    val lst = (greenwichMeanSiderealTimeDeg(jd) + lonDeg) * DEG_TO_RAD
    val ha = lst - ra
    val latR = latDeg * DEG_TO_RAD
    val geoAlt = asin(sin(latR) * sin(dec) + cos(latR) * cos(dec) * cos(ha)) * RAD_TO_DEG
    return geoAlt - pos.horizontalParallaxDeg * cos(geoAlt * DEG_TO_RAD)
  }

  private fun bisectCrossing(
    jdA: Double,
    jdB: Double,
    targetAltitudeDeg: Double,
    altitudeFn: (Double) -> Double,
  ): Double {
    var lo = jdA
    var hi = jdB
    var fLo = altitudeFn(lo) - targetAltitudeDeg
    repeat(20) {
      val mid = 0.5 * (lo + hi)
      val fMid = altitudeFn(mid) - targetAltitudeDeg
      if ((fLo <= 0 && fMid <= 0) || (fLo >= 0 && fMid >= 0)) {
        lo = mid
        fLo = fMid
      } else {
        hi = mid
      }
    }
    return 0.5 * (lo + hi)
  }

  /**
   * Computes sunrise, sunset, solar noon, moonrise, and moonset for the given local civil date.
   */
  fun calculateSunriseSunset(
    date: LocalDate,
    latDeg: Double,
    lonDeg: Double,
    zoneId: ZoneId,
  ): Triple<ZonedDateTime, ZonedDateTime, ZonedDateTime> {
    val startOfDay = date.atStartOfDay(zoneId).toInstant()
    val jdStart = toJulianDay(startOfDay)
    val stepDays = 10.0 / 1440.0 // 10-minute resolution scan
    val targetSunAlt = -0.8333

    var sunriseJd: Double? = null
    var sunsetJd: Double? = null
    var prevJd = jdStart
    var prevAlt = solarAltitudeDeg(prevJd, latDeg, lonDeg)
    var maxAlt = prevAlt
    var noonJd = prevJd

    var curr = jdStart + stepDays
    while (curr <= jdStart + 1.005) {
      val alt = solarAltitudeDeg(curr, latDeg, lonDeg)
      if (alt > maxAlt) {
        maxAlt = alt
        noonJd = curr
      }
      if (sunriseJd == null && prevAlt < targetSunAlt && alt >= targetSunAlt) {
        sunriseJd = bisectCrossing(prevJd, curr, targetSunAlt) { solarAltitudeDeg(it, latDeg, lonDeg) }
      }
      if (sunsetJd == null && prevAlt >= targetSunAlt && alt < targetSunAlt) {
        sunsetJd = bisectCrossing(prevJd, curr, targetSunAlt) { solarAltitudeDeg(it, latDeg, lonDeg) }
      }
      prevJd = curr
      prevAlt = alt
      curr += stepDays
    }

    val sunrise = ZonedDateTime.ofInstant(toInstant(sunriseJd ?: (jdStart + 0.25)), zoneId)
    val sunset = ZonedDateTime.ofInstant(toInstant(sunsetJd ?: (jdStart + 0.75)), zoneId)
    val noon = ZonedDateTime.ofInstant(toInstant(noonJd), zoneId)
    return Triple(sunrise, sunset, noon)
  }

  fun calculateMoonriseMoonset(
    date: LocalDate,
    latDeg: Double,
    lonDeg: Double,
    zoneId: ZoneId,
  ): Pair<ZonedDateTime?, ZonedDateTime?> {
    val startOfDay = date.atStartOfDay(zoneId).toInstant()
    val jdStart = toJulianDay(startOfDay)
    val stepDays = 15.0 / 1440.0
    val targetLunarAlt = -0.5667 // topocentric lunar center at refraction + semi-diameter

    var moonriseJd: Double? = null
    var moonsetJd: Double? = null
    var prevJd = jdStart
    var prevAlt = lunarTopocentricAltitudeDeg(prevJd, latDeg, lonDeg)

    var curr = jdStart + stepDays
    while (curr <= jdStart + 1.001) {
      val alt = lunarTopocentricAltitudeDeg(curr, latDeg, lonDeg)
      if (moonriseJd == null && prevAlt < targetLunarAlt && alt >= targetLunarAlt) {
        moonriseJd = bisectCrossing(prevJd, curr, targetLunarAlt) {
          lunarTopocentricAltitudeDeg(it, latDeg, lonDeg)
        }
      }
      if (moonsetJd == null && prevAlt >= targetLunarAlt && alt < targetLunarAlt) {
        moonsetJd = bisectCrossing(prevJd, curr, targetLunarAlt) {
          lunarTopocentricAltitudeDeg(it, latDeg, lonDeg)
        }
      }
      prevJd = curr
      prevAlt = alt
      curr += stepDays
    }

    return Pair(
      moonriseJd?.let { ZonedDateTime.ofInstant(toInstant(it), zoneId) },
      moonsetJd?.let { ZonedDateTime.ofInstant(toInstant(it), zoneId) },
    )
  }

  /**
   * Finds the exact Julian Day near [anchorJd] when a monotonically increasing angular function
   * crosses [targetDeg]. Searches backward or forward in 1-hour steps, then bisects.
   */
  fun findAngleCrossingJd(
    anchorJd: Double,
    targetDeg: Double,
    searchForward: Boolean,
    maxHours: Int = 42,
    angleFn: (Double) -> Double,
  ): Double {
    val step = (if (searchForward) 1.0 else -1.0) / 24.0
    var prevJd = anchorJd
    var prevDiff = wrapSigned180(angleFn(prevJd) - targetDeg)

    for (h in 1..maxHours) {
      val currJd = anchorJd + h * step
      val currDiff = wrapSigned180(angleFn(currJd) - targetDeg)
      val crossed = if (searchForward) (prevDiff <= 0.0 && currDiff >= 0.0) else (prevDiff >= 0.0 && currDiff <= 0.0)
      if (crossed && kotlin.math.abs(currDiff - prevDiff) < 90.0) {
        var lo = if (searchForward) prevJd else currJd
        var hi = if (searchForward) currJd else prevJd
        repeat(20) {
          val mid = 0.5 * (lo + hi)
          val d = wrapSigned180(angleFn(mid) - targetDeg)
          if (d < 0.0) lo = mid else hi = mid
        }
        return 0.5 * (lo + hi)
      }
      prevJd = currJd
      prevDiff = currDiff
    }
    return anchorJd + (if (searchForward) 0.5 else -0.5)
  }
}

package com.example.domain.calendar

import com.example.domain.model.AyanamshaMode
import com.example.domain.model.BengaliDate
import com.example.domain.model.CalendarConvention
import com.example.domain.panchang.AstronomicalEphemeris
import java.time.LocalDate
import java.time.Month
import java.time.Year
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Dual Bengali Calendar Engine:
 * 1. Official Bangladesh Revised Civil Calendar (Bangla Academy 2019 revision)
 * 2. Traditional Sanatan Solar Sankranti Calendar (Drik Sidereal Sankranti)
 */
object BengaliCalendarEngine {

  /**
   * Converts a Gregorian [LocalDate] to [BengaliDate] under the selected [convention].
   */
  fun fromGregorian(
    date: LocalDate,
    convention: CalendarConvention = CalendarConvention.BANGLADESH_REVISED,
    zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
  ): BengaliDate = when (convention) {
    CalendarConvention.BANGLADESH_REVISED -> fromGregorianBangladeshRevised(date)
    CalendarConvention.TRADITIONAL_SOLAR -> fromGregorianTraditionalSolar(date, zoneId, ayanamshaMode)
  }

  /**
   * Converts a Bengali year/month/day back to Gregorian [LocalDate].
   */
  fun toGregorian(
    year: Int,
    month: Int,
    day: Int,
    convention: CalendarConvention = CalendarConvention.BANGLADESH_REVISED,
    zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
  ): LocalDate {
    require(month in 1..12) { "Bengali month must be between 1 and 12" }
    val safeDay = day.coerceIn(1, daysInMonth(year, month, convention, zoneId, ayanamshaMode))
    return when (convention) {
      CalendarConvention.BANGLADESH_REVISED -> toGregorianBangladeshRevised(year, month, safeDay)
      CalendarConvention.TRADITIONAL_SOLAR -> toGregorianTraditionalSolar(year, month, safeDay, zoneId, ayanamshaMode)
    }
  }

  fun daysInMonth(
    year: Int,
    month: Int,
    convention: CalendarConvention = CalendarConvention.BANGLADESH_REVISED,
    zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
  ): Int = when (convention) {
    CalendarConvention.BANGLADESH_REVISED -> bangladeshMonthLength(year, month)
    CalendarConvention.TRADITIONAL_SOLAR -> {
      val start = sankrantiCivilStartDate(year, month, zoneId, ayanamshaMode)
      val nextMonthYear = if (month == 12) year + 1 else year
      val nextMonth = if (month == 12) 1 else month + 1
      val end = sankrantiCivilStartDate(nextMonthYear, nextMonth, zoneId, ayanamshaMode)
      ChronoUnit.DAYS.between(start, end).toInt().coerceIn(28, 32)
    }
  }

  // --- 1. Official Bangladesh Revised Calendar (2019 Bangla Academy) ---

  private fun bangladeshMonthLength(banglaYear: Int, month: Int): Int = when (month) {
    in 1..6 -> 31 // বৈশাখ..আশ্বিন (6 months × 31 = 186 days)
    7, 8, 9, 10, 12 -> 30 // কার্তিক, অগ্রহায়ণ, পৌষ, মাঘ, চৈত্র
    11 -> {
      // Phalgun spans Feb-Mar of (banglaYear + 594)
      val gregorianYearForPhalgun = banglaYear + 594
      if (Year.isLeap(gregorianYearForPhalgun.toLong())) 30 else 29
    }
    else -> 30
  }

  private fun fromGregorianBangladeshRevised(date: LocalDate): BengaliDate {
    val pohelaBoishakhThisYear = LocalDate.of(date.year, Month.APRIL, 14)
    val banglaYear: Int
    val epochDate: LocalDate
    if (!date.isBefore(pohelaBoishakhThisYear)) {
      banglaYear = date.year - 593
      epochDate = pohelaBoishakhThisYear
    } else {
      banglaYear = date.year - 594
      epochDate = LocalDate.of(date.year - 1, Month.APRIL, 14)
    }

    var remainingDays = ChronoUnit.DAYS.between(epochDate, date).toInt()
    var m = 1
    while (m <= 12) {
      val len = bangladeshMonthLength(banglaYear, m)
      if (remainingDays < len) {
        return BengaliDate(
          year = banglaYear,
          month = m,
          day = remainingDays + 1,
          gregorianDate = date,
          convention = CalendarConvention.BANGLADESH_REVISED,
        )
      }
      remainingDays -= len
      m++
    }
    return BengaliDate(banglaYear, 12, 30, date, CalendarConvention.BANGLADESH_REVISED)
  }

  private fun toGregorianBangladeshRevised(year: Int, month: Int, day: Int): LocalDate {
    val epochGregorianYear = year + 593
    var offsetDays = 0L
    for (m in 1 until month) {
      offsetDays += bangladeshMonthLength(year, m)
    }
    offsetDays += (day - 1)
    return LocalDate.of(epochGregorianYear, Month.APRIL, 14).plusDays(offsetDays)
  }

  // --- 2. Traditional Sanatan Solar Sankranti Calendar ---

  private val sankrantiCache = HashMap<Long, LocalDate>()

  /**
   * Computes the civil start date (1st day) of a Traditional Bengali Solar month [1..12]
   * using sidereal solar ingress (Sankranti) at 0°, 30°, ..., 330° before local midnight/sunset rule.
   */
  fun sankrantiCivilStartDate(
    banglaYear: Int,
    month: Int,
    zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    ayanamshaMode: AyanamshaMode = AyanamshaMode.LAHIRI,
  ): LocalDate {
    val cacheKey = (banglaYear.toLong() shl 16) or (month.toLong() shl 8) or ayanamshaMode.ordinal.toLong()
    sankrantiCache[cacheKey]?.let { return it }

    // Approximate Gregorian date for Mesha Sankranti + (month - 1) solar months
    val approxBoishakh = LocalDate.of(banglaYear + 593, Month.APRIL, 14)
    val approxTarget = approxBoishakh.plusDays(((month - 1) * 30.4368).toLong())
    val targetLongitude = ((month - 1) * 30.0) % 360.0

    val anchorJd = AstronomicalEphemeris.toJulianDay(
      approxTarget.atTime(12, 0).atZone(zoneId).toInstant()
    )

    val currentLon = AstronomicalEphemeris.solarSiderealLongitudeDeg(anchorJd, ayanamshaMode)
    val diffDeg = AstronomicalEphemeris.wrapSigned180(targetLongitude - currentLon)
    // Sun moves ~0.9856 deg/day; adjust anchor close to Sankranti
    val refinedAnchorJd = anchorJd + diffDeg / 0.9856
    val exactCrossingJd = AstronomicalEphemeris.findAngleCrossingJd(
      anchorJd = refinedAnchorJd - 1.5,
      targetDeg = targetLongitude,
      searchForward = true,
      maxHours = 96,
    ) { AstronomicalEphemeris.solarSiderealLongitudeDeg(it, ayanamshaMode) }

    val crossingZoned = AstronomicalEphemeris.toInstant(exactCrossingJd).atZone(zoneId)
    // Standard Bengal Panchang rule: if Sankranti occurs before sunset (~18:00), month starts next sunrise?
    // Actually in Bengal Surya Siddhanta / Drik civil calendar: if Sankranti happens before midnight (23:59),
    // the new solar month begins the following civil sunrise; if before sunrise, same day.
    val civilStart = if (crossingZoned.hour < 6) {
      crossingZoned.toLocalDate()
    } else {
      crossingZoned.toLocalDate().plusDays(1)
    }

    sankrantiCache[cacheKey] = civilStart
    return civilStart
  }

  private fun fromGregorianTraditionalSolar(
    date: LocalDate,
    zoneId: ZoneId,
    ayanamshaMode: AyanamshaMode,
  ): BengaliDate {
    val approxYear = if (date.monthValue > 4 || (date.monthValue == 4 && date.dayOfMonth >= 13)) {
      date.year - 593
    } else {
      date.year - 594
    }

    var banglaYear = approxYear
    if (date.isBefore(sankrantiCivilStartDate(banglaYear, 1, zoneId, ayanamshaMode))) {
      banglaYear -= 1
    } else if (!date.isBefore(sankrantiCivilStartDate(banglaYear + 1, 1, zoneId, ayanamshaMode))) {
      banglaYear += 1
    }

    var matchedMonth = 12
    var monthStart = sankrantiCivilStartDate(banglaYear, 12, zoneId, ayanamshaMode)
    for (m in 1..12) {
      val nextStart = if (m == 12) {
        sankrantiCivilStartDate(banglaYear + 1, 1, zoneId, ayanamshaMode)
      } else {
        sankrantiCivilStartDate(banglaYear, m + 1, zoneId, ayanamshaMode)
      }
      val currStart = sankrantiCivilStartDate(banglaYear, m, zoneId, ayanamshaMode)
      if (!date.isBefore(currStart) && date.isBefore(nextStart)) {
        matchedMonth = m
        monthStart = currStart
        break
      }
    }

    val day = ChronoUnit.DAYS.between(monthStart, date).toInt() + 1
    return BengaliDate(
      year = banglaYear,
      month = matchedMonth,
      day = day,
      gregorianDate = date,
      convention = CalendarConvention.TRADITIONAL_SOLAR,
    )
  }

  private fun toGregorianTraditionalSolar(
    year: Int,
    month: Int,
    day: Int,
    zoneId: ZoneId,
    ayanamshaMode: AyanamshaMode,
  ): LocalDate {
    val start = sankrantiCivilStartDate(year, month, zoneId, ayanamshaMode)
    return start.plusDays((day - 1).toLong())
  }

  // --- Date Difference & Age Utilities ---

  data class DateDifference(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingWeekDays: Int,
  )

  fun calculateDifference(startDate: LocalDate, endDate: LocalDate): DateDifference {
    val (from, to) = if (startDate.isAfter(endDate)) endDate to startDate else startDate to endDate
    val period = java.time.Period.between(from, to)
    val totalDays = ChronoUnit.DAYS.between(from, to)
    return DateDifference(
      years = period.years,
      months = period.months,
      days = period.days,
      totalDays = totalDays,
      totalWeeks = totalDays / 7L,
      remainingWeekDays = (totalDays % 7L).toInt(),
    )
  }
}

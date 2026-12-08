package com.example

import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.EclipseDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.PresetLocations
import com.example.domain.model.formatBengaliDateTime
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.formatBengaliTimeRange
import com.example.domain.model.toBengaliDigits
import com.example.domain.panchang.AstronomicalEphemeris
import com.example.domain.panchang.PanchangEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class BengaliCalendarAndPanchangTest {

  private val dhakaZone = ZoneId.of("Asia/Dhaka")

  @Test
  fun `bangladesh revised calendar matches official national anchor dates`() {
    // 14 April 2026 = 1 Boishakh 1433
    val pohela = BengaliCalendarEngine.fromGregorian(LocalDate.of(2026, 4, 14))
    assertEquals(1433, pohela.year)
    assertEquals(1, pohela.month)
    assertEquals(1, pohela.day)

    // 21 February 2026 = 8 Phalgun 1432 (Ekushey February)
    val ekushey = BengaliCalendarEngine.fromGregorian(LocalDate.of(2026, 2, 21))
    assertEquals(1432, ekushey.year)
    assertEquals(11, ekushey.month)
    assertEquals(8, ekushey.day)

    // 26 March 2026 = 12 Chaitra 1432 (Independence Day)
    val independence = BengaliCalendarEngine.fromGregorian(LocalDate.of(2026, 3, 26))
    assertEquals(1432, independence.year)
    assertEquals(12, independence.month)
    assertEquals(12, independence.day)

    // 16 December 2026 = 1 Poush 1433 (Victory Day)
    val victory = BengaliCalendarEngine.fromGregorian(LocalDate.of(2026, 12, 16))
    assertEquals(1433, victory.year)
    assertEquals(9, victory.month)
    assertEquals(1, victory.day)
  }

  @Test
  fun `bangladesh revised leap year phalgun length is 30 in 1430 BS and 29 in 1432 BS`() {
    assertEquals(30, BengaliCalendarEngine.daysInMonth(1430, 11, CalendarConvention.BANGLADESH_REVISED))
    assertEquals(29, BengaliCalendarEngine.daysInMonth(1432, 11, CalendarConvention.BANGLADESH_REVISED))
  }

  @Test
  fun `bidirectional conversion round-trip holds for 730 days in both conventions`() {
    val start = LocalDate.of(2025, 1, 1)
    for (i in 0 until 730) {
      val g = start.plusDays(i.toLong())
      val bnCivil = BengaliCalendarEngine.fromGregorian(g, CalendarConvention.BANGLADESH_REVISED)
      val backCivil = BengaliCalendarEngine.toGregorian(bnCivil.year, bnCivil.month, bnCivil.day, CalendarConvention.BANGLADESH_REVISED)
      assertEquals("Civil round-trip failed for $g", g, backCivil)

      val bnSolar = BengaliCalendarEngine.fromGregorian(g, CalendarConvention.TRADITIONAL_SOLAR, dhakaZone, AyanamshaMode.LAHIRI)
      val backSolar = BengaliCalendarEngine.toGregorian(bnSolar.year, bnSolar.month, bnSolar.day, CalendarConvention.TRADITIONAL_SOLAR, dhakaZone, AyanamshaMode.LAHIRI)
      assertEquals("Solar round-trip failed for $g", g, backSolar)
    }
  }

  @Test
  fun `panchang engine produces valid sunrise sunset tithi nakshatra and timezone behavior`() {
    val date = LocalDate.of(2026, 11, 15)
    val dhakaDay = PanchangEngine.calculateDay(date, PresetLocations.DHAKA, AyanamshaMode.LAHIRI, EkadashiSchool.VAISHNAVA)
    assertTrue("Sunrise hour in Dhaka Nov should be 5 or 6", dhakaDay.sunMoon.sunrise.hour in 5..6)
    assertTrue("Sunset hour in Dhaka Nov should be 17", dhakaDay.sunMoon.sunset.hour == 17)
    assertTrue("Tithi must be 1..30", dhakaDay.tithi.number in 1..30)
    assertTrue("Nakshatra must be 1..27", dhakaDay.nakshatra.number in 1..27)
    assertTrue("Tithi end after start", dhakaDay.tithi.endTime.isAfter(dhakaDay.tithi.startTime))
    assertTrue("Rahu Kaal within sunrise..sunset", !dhakaDay.rahuKaal.start.isBefore(dhakaDay.sunMoon.sunrise))

    // Verify different location & timezone (London)
    val london = PresetLocations.ALL.first { it.id == "london" }
    val londonDay = PanchangEngine.calculateDay(date, london, AyanamshaMode.LAHIRI, EkadashiSchool.VAISHNAVA)
    assertEquals(ZoneId.of("Europe/London"), londonDay.sunMoon.sunrise.zone)
    assertTrue("London Nov sunrise should be ~7 AM", londonDay.sunMoon.sunrise.hour in 6..8)
  }

  @Test
  fun `ekadashi finder locates valid fasting and parana window within 32 days`() {
    val from = LocalDate.of(2026, 11, 1)
    val found = PanchangEngine.findNextEkadashi(from, PresetLocations.DHAKA, AyanamshaMode.LAHIRI, EkadashiSchool.VAISHNAVA)
    assertNotNull("Next Ekadashi should be found within 35 days", found)
    val (ekDate, obs) = found!!
    assertTrue(obs.isFastingDay)
    assertNotNull(obs.paranaStart)
    assertNotNull(obs.paranaEnd)
    assertTrue(obs.paranaEnd!!.isAfter(obs.paranaStart))
    assertTrue(!ekDate.isBefore(from))
  }

  @Test
  fun `lunar illumination aligns with purnima and amavasya boundaries`() {
    // 2026-10-25 Kojagari Purnima, 2026-11-08 Kali Puja Amavasya
    val purnimaJd = AstronomicalEphemeris.toJulianDay(LocalDate.of(2026, 10, 26).atTime(0, 0).atZone(dhakaZone).toInstant())
    val amavasyaJd = AstronomicalEphemeris.toJulianDay(LocalDate.of(2026, 11, 9).atTime(12, 0).atZone(dhakaZone).toInstant())
    assertTrue(AstronomicalEphemeris.lunarIlluminationPercent(purnimaJd) >= 92)
    assertTrue(AstronomicalEphemeris.lunarIlluminationPercent(amavasyaJd) <= 8)
  }

  @Test
  fun `offline databases and bengali numeral formatting are intact`() {
    assertEquals("১৪৩৩", 1433.toBengaliDigits())
    assertTrue(FestivalDatabase.CURATED_FESTIVALS.any { it.id == "durga_ashtami_2026" })
    assertTrue(BangladeshHolidayDatabase.HOLIDAYS.any { it.date == LocalDate.of(2026, 2, 21) })
    assertTrue(EclipseDatabase.ECLIPSES.isNotEmpty())
  }

  @Test
  fun `all devotional mantras have mapped audio source files`() {
    val mantras = com.example.domain.data.DevotionalMantraDatabase.MANTRAS
    assertEquals(8, mantras.size)
    mantras.forEach { mantra ->
      assertNotNull(mantra.audioSrc)
      assertTrue(mantra.audioSrc!!.startsWith("/audio/mantras/"))
      assertTrue(mantra.audioSrc!!.endsWith(".mp3"))
    }
  }

  @Test
  fun `bangladeshi time formatting outputs period prefix and bengali digits`() {
    val morning = com.example.notifications.NotificationScheduler.formatBangladeshiTime(6, 15)
    assertTrue(morning.contains("সকাল"))
    assertTrue(morning.contains("০৬:১৫"))

    val night = com.example.notifications.NotificationScheduler.formatBangladeshiTime(20, 0)
    assertTrue(night.contains("রাত"))
    assertTrue(night.contains("০৮:০০"))
  }

  @Test
  fun `centralized bengali time formatter outputs authentic bengali periods and numerals without english am pm`() {
    val zdtMorning = LocalDate.of(2026, 11, 17).atTime(6, 15).atZone(dhakaZone)
    val zdtAfternoon = LocalDate.of(2026, 11, 17).atTime(14, 30).atZone(dhakaZone)
    val zdtNight = LocalDate.of(2026, 11, 17).atTime(21, 5).atZone(dhakaZone)

    val morningTime = zdtMorning.formatBengaliTime()
    assertTrue(morningTime.startsWith("সকাল"))
    assertTrue(morningTime.endsWith("০৬:১৫"))
    assertTrue(!morningTime.contains("AM") && !morningTime.contains("PM"))

    val afternoonTime = zdtAfternoon.formatBengaliTime()
    assertTrue(afternoonTime.startsWith("দুপুর"))
    assertTrue(afternoonTime.endsWith("০২:৩০"))

    val nightDateTime = zdtNight.formatBengaliDateTime()
    assertTrue(nightDateTime.contains("১৭ নভেম্বর"))
    assertTrue(nightDateTime.contains("রাত ০৯:০৫"))
    assertTrue(!nightDateTime.contains("Nov") && !nightDateTime.contains("PM"))

    val rangeSamePeriod = formatBengaliTimeRange(
      zdtMorning,
      zdtMorning.plusHours(1).plusMinutes(15),
    )
    assertEquals("সকাল ০৬:১৫ – ০৭:৩০", rangeSamePeriod)

    val rangeCrossPeriod = formatBengaliTimeRange(
      zdtMorning.plusHours(5), // 11:15 সকাল
      zdtAfternoon, // 14:30 দুপুর
    )
    assertEquals("সকাল ১১:১৫ – দুপুর ০২:৩০", rangeCrossPeriod)
  }

  @Test
  fun `bangladesh holidays database covers general executive and community optional observances`() {
    val holidays2026 = BangladeshHolidayDatabase.holidaysForYear(2026)
    assertTrue("Should have holidays in 2026", holidays2026.isNotEmpty())

    val general = holidays2026.filter { it.type == com.example.domain.model.HolidayType.GENERAL }
    val executive = holidays2026.filter { it.type == com.example.domain.model.HolidayType.EXECUTIVE_ORDER }
    val hindu = holidays2026.filter { it.type == com.example.domain.model.HolidayType.OPTIONAL_HINDU }
    val muslim = holidays2026.filter { it.type == com.example.domain.model.HolidayType.OPTIONAL_MUSLIM }
    val christian = holidays2026.filter { it.type == com.example.domain.model.HolidayType.OPTIONAL_CHRISTIAN }
    val buddhist = holidays2026.filter { it.type == com.example.domain.model.HolidayType.OPTIONAL_BUDDHIST }

    assertTrue("Must contain national general holidays", general.isNotEmpty())
    assertTrue("Must contain executive order holidays", executive.isNotEmpty())
    assertTrue("Must contain Hindu optional holidays", hindu.isNotEmpty())
    assertTrue("Must contain Muslim optional holidays", muslim.isNotEmpty())
    assertTrue("Must contain Christian optional holidays", christian.isNotEmpty())
    assertTrue("Must contain Buddhist optional holidays", buddhist.isNotEmpty())
    assertTrue("Must contain Eid-ul-Fitr", holidays2026.any { it.nameBn.contains("ঈদ-উল-ফিতর") })
  }

  @Test
  fun `light and dark theme palettes ensure high contrast and non-faded surfaces`() {
    val light = com.example.ui.theme.LightGlassPalette
    val dark = com.example.ui.theme.DarkGlassPalette

    // Verify Light palette attributes
    org.junit.Assert.assertFalse(light.isDark)
    assertEquals(androidx.compose.ui.graphics.Color(0xB8FFFFFF), light.glassFillTop)
    assertEquals(androidx.compose.ui.graphics.Color(0x470F5C3A), light.specularBorderTop)

    // Verify Dark palette attributes
    assertTrue(dark.isDark)
    assertTrue("Dark card shadow must be darker than light", dark.cardShadow.alpha > light.cardShadow.alpha)
  }

  @Test
  fun `bengali month short names are ligature safe and never end with virama`() {
    assertEquals(12, com.example.domain.model.BengaliDate.BENGALI_MONTHS_SHORT_BN.size)
    com.example.domain.model.BengaliDate.BENGALI_MONTHS_SHORT_BN.forEach { shortName ->
      assertTrue("Short month '$shortName' must not be empty", shortName.isNotBlank())
      assertTrue("Short month '$shortName' must not end with dangling virama", !shortName.endsWith('\u09CD'))
    }
  }
}

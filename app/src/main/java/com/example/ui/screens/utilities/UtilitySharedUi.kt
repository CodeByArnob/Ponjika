package com.example.ui.screens.utilities

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

val SUPPORTED_CALENDAR_YEARS = listOf(2025, 2026, 2027, 2028, 2029, 2030)

@Composable
fun ponjikaUtilityChipColors(): androidx.compose.material3.SelectableChipColors {
  val glass = com.example.ui.theme.LocalPonjikaGlass.current
  return FilterChipDefaults.filterChipColors(
    containerColor = if (glass.isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else glass.tileSurface,
    labelColor = MaterialTheme.colorScheme.onSurface,
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
  )
}

data class CountdownUi(val labelBn: String, val isUpcomingOrToday: Boolean)

fun formatDaysDeltaBn(today: LocalDate, target: LocalDate): CountdownUi {
  val delta = ChronoUnit.DAYS.between(today, target).toInt()
  return when {
    delta == 0 -> CountdownUi("আজ", true)
    delta == 1 -> CountdownUi("আগামীকাল", true)
    delta > 1 -> CountdownUi("${delta.toBengaliDigits()} দিন বাকি", true)
    delta == -1 -> CountdownUi("গতকাল", false)
    else -> CountdownUi("সম্পন্ন", false)
  }
}

fun LocalDate.formatBengaliDate(): String =
  "${dayOfMonth.toBengaliDigits()} ${month.toBengaliName()} ${year.toBengaliDigits()}"

fun DayOfWeek.toBengaliWeekday(): String = when (this) {
  DayOfWeek.MONDAY -> "সোমবার"
  DayOfWeek.TUESDAY -> "মঙ্গলবার"
  DayOfWeek.WEDNESDAY -> "বুধবার"
  DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
  DayOfWeek.FRIDAY -> "শুক্রবার"
  DayOfWeek.SATURDAY -> "শনিবার"
  DayOfWeek.SUNDAY -> "রবিবার"
}

fun tryWithMonthDay(year: Int, month: Int, dayOfMonth: Int): LocalDate {
  val safeDay = dayOfMonth.coerceAtMost(YearMonth.of(year, month).lengthOfMonth())
  return LocalDate.of(year, month, safeDay)
}

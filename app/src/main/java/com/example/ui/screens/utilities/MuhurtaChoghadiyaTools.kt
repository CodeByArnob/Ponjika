package com.example.ui.screens.utilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.formatBengaliTimeRange
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.domain.panchang.ChoghadiyaAndHoraEngine
import com.example.domain.panchang.ChoghadiyaQuality
import com.example.domain.panchang.MuhurtaActivity
import com.example.domain.panchang.MuhurtaCandidate
import com.example.domain.panchang.ShubhaMuhurtaEngine
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShubhaMuhurtaView(
  settings: PonjikaSettings,
  onOpenDateInPanchang: (LocalDate) -> Unit,
) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)

  var selectedActivity by remember { mutableStateOf(MuhurtaActivity.BIBAHA) }
  var selectedYear by remember { mutableIntStateOf(today.year.coerceIn(2025, 2030)) }
  var selectedMonth by remember { mutableIntStateOf(today.monthValue) }
  var isComputing by remember { mutableStateOf(true) }
  var candidates by remember { mutableStateOf<List<MuhurtaCandidate>>(emptyList()) }

  LaunchedEffect(
    selectedActivity,
    selectedYear,
    selectedMonth,
    settings.selectedLocation,
    settings.ayanamshaMode,
    settings.ekadashiSchool,
  ) {
    isComputing = true
    candidates = withContext(Dispatchers.Default) {
      ShubhaMuhurtaEngine.findMuhurtasForMonth(
        year = selectedYear,
        month = selectedMonth,
        activity = selectedActivity,
        location = settings.selectedLocation,
        ayanamshaMode = settings.ayanamshaMode,
        ekadashiSchool = settings.ekadashiSchool,
      )
    }
    isComputing = false
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("muhurta_list"),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          GlassPillBadge(text = "লাইভ পঞ্জিকা-ভিত্তিক শুভ লগ্ন সন্ধানী")
          Text(selectedActivity.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            "লোকেশন: ${settings.selectedLocation.nameBn} · চূড়ান্ত সামাজিক অনুষ্ঠানের জন্য স্থানীয় পুরোহিত/পঞ্জিকাকারের পরামর্শ নিন।",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(MuhurtaActivity.entries, key = { it.name }) { activity ->
          FilterChip(
            selected = selectedActivity == activity,
            onClick = {
              performHaptic(PonjikaHapticStyle.TICK)
              selectedActivity = activity
            },
            label = { Text(activity.titleBn) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(SUPPORTED_CALENDAR_YEARS) { y ->
          FilterChip(
            selected = selectedYear == y,
            onClick = { selectedYear = y },
            label = { Text(y.toBengaliDigits()) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items((1..12).toList()) { m ->
          FilterChip(
            selected = selectedMonth == m,
            onClick = { selectedMonth = m },
            label = { Text(Month.of(m).toBengaliName()) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }

    if (isComputing) {
      item {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      }
    } else if (candidates.isEmpty()) {
      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              "এই মাসে নির্বাচিত কর্মের উপযুক্ত শুদ্ধ দিন নেই",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
              "চতুর্মাস্যা, মলমাস বা খরমাস (ধনু/মীন সংক্রান্তি) কারণে এই মাসে অনুকূল বিবাহ/গৃহপ্রবেশ মুহুর্ত অনুপস্থিত থাকতে পারে। অন্য মাস বাছাই করে দেখুন।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(candidates, key = { it.day.gregorianDate.toString() }) { cand ->
        val date = cand.day.gregorianDate
        val countdown = formatDaysDeltaBn(today, date)
        val glass = LocalPonjikaGlass.current
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            onOpenDateInPanchang(date)
          },
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                GlassPillBadge(
                  text = "${cand.gradeBn} (${cand.scoreOutOf100.toBengaliDigits()}%)",
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                GlassPillBadge(
                  text = countdown.labelBn,
                  containerColor = if (countdown.isUpcomingOrToday) glass.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = if (countdown.isUpcomingOrToday) glass.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                date.formatBengaliDate(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
              )
            }
            Text(
              "${cand.day.bengaliCivilDate.formattedShortBn()} · ${date.dayOfWeek.toBengaliWeekday()}",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(cand.summaryReasonBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(cand.primaryWindowBn, style = MaterialTheme.typography.labelMedium, color = glass.auspiciousTint)
            cand.advisoryNoteBn?.let { note ->
              Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("সম্পূর্ণ পঞ্জিকা দেখুন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
              Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoghadiyaHoraView(settings: PonjikaSettings) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  val now = ZonedDateTime.now(zone)
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)

  var dayOffset by remember { mutableIntStateOf(0) }
  var activeTab by remember { mutableIntStateOf(0) }

  val targetDate = remember(today, dayOffset) { today.plusDays(dayOffset.toLong()) }
  val schedule = remember(targetDate, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool) {
    ChoghadiyaAndHoraEngine.calculate(
      date = targetDate,
      location = settings.selectedLocation,
      ayanamshaMode = settings.ayanamshaMode,
      ekadashiSchool = settings.ekadashiSchool,
    )
  }

  val glass = LocalPonjikaGlass.current

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("choghadiya_hora_list"),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
              "${targetDate.formatBengaliDate()} (${targetDate.dayOfWeek.toBengaliWeekday()})",
              style = MaterialTheme.typography.titleMedium,
            )
          }
          Text(
            "সূর্যোদয়: ${schedule.sunrise.formatBengaliTime()} · সূর্যাস্ত: ${schedule.sunset.formatBengaliTime()} · পরবর্তী সূর্যোদয়: ${schedule.nextSunrise.formatBengaliTime()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(-1 to "গতকাল", 0 to "আজ", 1 to "আগামীকাল").forEach { (offset, label) ->
          FilterChip(
            selected = dayOffset == offset,
            onClick = {
              performHaptic(PonjikaHapticStyle.TICK)
              dayOffset = offset
            },
            label = { Text(label) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val tabs = listOf(0 to "দিবা চৌঘড়িয়া (৮)", 1 to "রাত্রি চৌঘড়িয়া (৮)", 2 to "২৪ গ্রহ হোরা")
        items(tabs, key = { it.first }) { (idx, label) ->
          FilterChip(
            selected = activeTab == idx,
            onClick = {
              performHaptic(PonjikaHapticStyle.TICK)
              activeTab = idx
            },
            label = { Text(label) },
            colors = ponjikaUtilityChipColors(),
            modifier = Modifier.testTag("chog_tab_$idx"),
          )
        }
      }
    }

    if (activeTab == 0 || activeTab == 1) {
      val list = if (activeTab == 0) schedule.dayChoghadiyas else schedule.nightChoghadiyas
      items(list, key = { "${it.isDay}_${it.index}" }) { slot ->
        val isLive = dayOffset == 0 && slot.contains(now)
        val badgeBg = when (slot.quality) {
          ChoghadiyaQuality.LABHA_AMRITA -> MaterialTheme.colorScheme.primaryContainer
          ChoghadiyaQuality.SHUBHA -> glass.goldContainer
          ChoghadiyaQuality.CHALA -> MaterialTheme.colorScheme.secondaryContainer
          ChoghadiyaQuality.ASHUBHA -> MaterialTheme.colorScheme.errorContainer
        }
        val badgeFg = when (slot.quality) {
          ChoghadiyaQuality.LABHA_AMRITA -> MaterialTheme.colorScheme.onPrimaryContainer
          ChoghadiyaQuality.SHUBHA -> glass.goldAccent
          ChoghadiyaQuality.CHALA -> MaterialTheme.colorScheme.onSecondaryContainer
          ChoghadiyaQuality.ASHUBHA -> MaterialTheme.colorScheme.onErrorContainer
        }
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                "${slot.index.toBengaliDigits()}. ${slot.nameBn}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.CenterVertically),
              )
              GlassPillBadge(text = slot.quality.labelBn, containerColor = badgeBg, contentColor = badgeFg)
              if (isLive) {
                GlassPillBadge(
                  text = "চলমান",
                  containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                  contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
            Text(
              formatBengaliTimeRange(slot.start, slot.end),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(slot.guidanceBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(schedule.horas, key = { it.index }) { hora ->
        val isLive = dayOffset == 0 && hora.contains(now)
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  "${hora.index.toBengaliDigits()}. ${hora.planetBn} হোরা",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (hora.isAuspicious) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.align(Alignment.CenterVertically),
                )
                GlassPillBadge(text = if (hora.isDay) "দিবা" else "রাত্রি")
                if (isLive) {
                  GlassPillBadge(
                    text = "চলমান",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
              Spacer(Modifier.width(8.dp))
              Text(
                formatBengaliTimeRange(hora.start, hora.end),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
            HorizontalDivider(thickness = 0.6.dp, color = glass.subtleDivider)
            Text(hora.guidanceBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }
}

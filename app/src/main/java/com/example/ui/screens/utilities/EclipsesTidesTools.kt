package com.example.ui.screens.utilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.data.EclipseDatabase
import com.example.domain.data.TideAndFolkloreDatabase
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.TideStationInfo
import com.example.domain.model.toBengaliDigits
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private enum class EclipseFilter(val labelBn: String) {
  ALL("সব গ্রহণ"),
  VISIBLE_BD("বাংলাদেশে দৃশ্যমান"),
  SOLAR("সূর্যগ্রহণ"),
  LUNAR("চন্দ্রগ্রহণ"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EclipsesView(
  settings: PonjikaSettings,
  onOpenDate: (LocalDate) -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  var filter by remember { mutableStateOf(EclipseFilter.ALL) }

  val eclipses = remember(filter) {
    EclipseDatabase.ECLIPSES.filter { e ->
      when (filter) {
        EclipseFilter.ALL -> true
        EclipseFilter.VISIBLE_BD -> e.visibleInBangladesh
        EclipseFilter.SOLAR -> e.titleBn.contains("সূর্য")
        EclipseFilter.LUNAR -> e.titleBn.contains("চন্দ্র")
      }
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
          "NASA / Fred Espenak ক্যাটালগ অনুসারে ২০২৫–২০২৮ সালের সূর্য ও চন্দ্রগ্রহণ বাংলাদেশ সময় (BDT, UTC+৬) অনুযায়ী প্রদর্শিত হলো।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(EclipseFilter.entries) { f ->
          FilterChip(
            selected = filter == f,
            onClick = { filter = f },
            label = { Text(f.labelBn) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }
    items(eclipses, key = { it.id }) { e ->
      val countdown = formatDaysDeltaBn(today, e.date)
      FrostedGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenDate(e.date) },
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
                text = if (e.visibleInBangladesh) "বাংলাদেশ থেকে দৃশ্যমান" else "বাংলাদেশে অদৃশ্য",
                containerColor = if (e.visibleInBangladesh) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (e.visibleInBangladesh) glass.success else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              GlassPillBadge(
                text = countdown.labelBn,
                containerColor = if (countdown.isUpcomingOrToday) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (countdown.isUpcomingOrToday) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(8.dp))
            Text(
              e.date.formatBengaliDate(),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
          }
          Text("${e.titleBn} (${e.typeBn})", style = MaterialTheme.typography.titleMedium)
          Text(
            "শুরু: ${e.startBdt.toBengaliDigits()} · সর্বোচ্চ: ${e.peakBdt.toBengaliDigits()} · শেষ: ${e.endBdt.toBengaliDigits()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            e.visibilityNotesBn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun TidesView(settings: PonjikaSettings) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  var targetDate by remember { mutableStateOf(today) }
  val nowTime = remember(zone) { LocalTime.now(zone) }
  val stations = remember(targetDate) { TideAndFolkloreDatabase.estimateTides(targetDate) }
  val bnDate = remember(targetDate, settings.calendarConvention, settings.ayanamshaMode) {
    BengaliCalendarEngine.fromGregorian(targetDate, settings.calendarConvention, zone, settings.ayanamshaMode)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("গুরুত্বপূর্ণ সতর্কতা", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
          }
          Text(
            "এটি চান্দ্র বয়স-ভিত্তিক জ্যোতির্বিজ্ঞানিক হারমোনিক আনুমানিক হিসাব। নদী ও সমুদ্র-চলাচলের জন্য আবহাওয়া ও BIWTA-এর সরকারি জোয়ার-ভাটা সারণি অনুসরণ করুন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            "${targetDate.formatBengaliDate()} · ${targetDate.dayOfWeek.toBengaliWeekday()}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            "বাংলা: ${bnDate.formattedFullBn()}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { targetDate = targetDate.minusDays(1) },
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
            ) { Text("গতকাল") }
            Button(
              onClick = { targetDate = today },
              enabled = targetDate != today,
              modifier = Modifier.defaultMinSize(minWidth = 72.dp, minHeight = 46.dp),
            ) { Text("আজ") }
            OutlinedButton(
              onClick = { targetDate = targetDate.plusDays(1) },
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
            ) { Text("আগামীকাল") }
          }
        }
      }
    }
    items(stations, key = { it.id }) { st ->
      val livePhase = if (targetDate == today) currentTidalPhaseLabel(st, nowTime) else null
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(st.stationNameBn, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            GlassPillBadge(text = st.tidalStateBn)
          }
          Text(st.riverOrCoastBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          if (livePhase != null) {
            GlassPillBadge(
              text = livePhase,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GlassInnerCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("জোয়ার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("১ম: ${formatTideTimeBn(st.highTide1)}", style = MaterialTheme.typography.bodySmall)
                Text("২য়: ${formatTideTimeBn(st.highTide2)}", style = MaterialTheme.typography.bodySmall)
              }
            }
            GlassInnerCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ভাটা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text("১ম: ${formatTideTimeBn(st.lowTide1)}", style = MaterialTheme.typography.bodySmall)
                Text("২য়: ${formatTideTimeBn(st.lowTide2)}", style = MaterialTheme.typography.bodySmall)
              }
            }
          }
          Text("আনুমানিক পরিসীমা: ${st.estimatedRangeMeters}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
      }
    }
  }
}

private fun formatTideTimeBn(rawUsTime: String): String {
  val formatted = rawUsTime.replace("AM", "সকাল/ভোর").replace("PM", "দুপুর/রাত")
  return runCatching {
    val parsed = LocalTime.parse(rawUsTime, DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
    val prefix = when (parsed.hour) {
      in 4..5 -> "ভোর "
      in 6..11 -> "সকাল "
      in 12..15 -> "দুপুর "
      in 16..17 -> "বিকেল "
      in 18..19 -> "সন্ধ্যা "
      else -> "রাত "
    }
    val h12 = when {
      parsed.hour == 0 -> 12
      parsed.hour > 12 -> parsed.hour - 12
      else -> parsed.hour
    }
    val minStr = parsed.minute.toString().padStart(2, '0')
    "$prefix${h12.toBengaliDigits()}:${minStr.toBengaliDigits()}"
  }.getOrDefault(formatted.toBengaliDigits())
}

private fun currentTidalPhaseLabel(station: TideStationInfo, now: LocalTime): String? {
  val fmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
  return runCatching {
    val events = listOf(
      LocalTime.parse(station.highTide1, fmt) to true,
      LocalTime.parse(station.lowTide1, fmt) to false,
      LocalTime.parse(station.highTide2, fmt) to true,
      LocalTime.parse(station.lowTide2, fmt) to false,
    ).sortedBy { it.first }
    val next = events.firstOrNull { !it.first.isBefore(now) } ?: events.first()
    val minsToNext = if (!next.first.isBefore(now)) {
      ChronoUnit.MINUTES.between(now, next.first)
    } else {
      ChronoUnit.MINUTES.between(now, LocalTime.MAX) + 1 + ChronoUnit.MINUTES.between(LocalTime.MIN, next.first)
    }
    val h = (minsToNext / 60).toInt()
    val m = (minsToNext % 60).toInt()
    val rel = if (h > 0) "${h.toBengaliDigits()}ঘ ${m.toBengaliDigits()}মি পর" else "${m.toBengaliDigits()}মি পর"
    if (next.second) "এখন জোয়ার বাড়ছে · পূর্ণ জোয়ার $rel" else "এখন ভাটা নামছে · সর্বনিম্ন ভাটা $rel"
  }.getOrNull()
}

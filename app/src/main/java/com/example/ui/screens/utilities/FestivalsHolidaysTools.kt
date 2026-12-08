package com.example.ui.screens.utilities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.FestivalCategory
import com.example.domain.model.FestivalObservance
import com.example.domain.model.HolidayType
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.PonjikaEmptyState
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.theme.LocalPonjikaGlass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

private enum class FestivalSortOption(val labelBn: String) {
  DATE("কালানুক্রমিক"),
  NAME("বর্ণানুক্রমিক"),
  FASTING_ONLY("ব্রত ও উপবাস"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FestivalDirectoryView(
  settings: PonjikaSettings,
  onSelectFestival: (FestivalObservance) -> Unit,
) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  var selectedYear by remember { mutableIntStateOf(today.year.coerceIn(2025, 2030)) }
  var selectedCategory by remember { mutableStateOf<FestivalCategory?>(null) }
  var sortOption by remember { mutableStateOf(FestivalSortOption.DATE) }
  var searchQuery by remember { mutableStateOf("") }
  var isComputingLunar by remember { mutableStateOf(true) }
  var allForYear by remember(selectedYear) {
    mutableStateOf(FestivalDatabase.curatedForYear(selectedYear))
  }

  LaunchedEffect(selectedYear, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool) {
    isComputingLunar = true
    allForYear = withContext(Dispatchers.Default) {
      FestivalDatabase.allObservancesForYear(
        year = selectedYear,
        location = settings.selectedLocation,
        ayanamshaMode = settings.ayanamshaMode,
        ekadashiSchool = settings.ekadashiSchool,
      )
    }
    isComputingLunar = false
  }

  val filtered = remember(allForYear, selectedCategory, searchQuery, sortOption) {
    val q = searchQuery.trim()
    val base = allForYear.filter { fest ->
      val catMatch = selectedCategory == null || fest.category == selectedCategory
      val queryMatch = q.isEmpty() ||
        fest.nameBn.contains(q, ignoreCase = true) ||
        fest.nameEn.contains(q, ignoreCase = true) ||
        fest.shortNoteBn.contains(q, ignoreCase = true)
      val fastingMatch = if (sortOption == FestivalSortOption.FASTING_ONLY) fest.fastingRulesBn.isNotBlank() && !fest.fastingRulesBn.contains("নিয়ম প্রযোজ্য নয়") else true
      catMatch && queryMatch && fastingMatch
    }
    when (sortOption) {
      FestivalSortOption.DATE, FestivalSortOption.FASTING_ONLY -> base.sortedBy { it.date }
      FestivalSortOption.NAME -> base.sortedBy { it.nameBn }
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("festival_search_input"),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Outlined.Close, contentDescription = "অনুসন্ধান মুছুন")
            }
          }
        },
        placeholder = { Text("উৎসব, ব্রত বা একাদশী খুঁজুন...") },
      )
    }
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(SUPPORTED_CALENDAR_YEARS) { y ->
            FilterChip(
              selected = selectedYear == y,
              onClick = { selectedYear = y },
              label = { Text(y.toBengaliDigits()) },
              colors = ponjikaUtilityChipColors(),
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        Text(
          "${filtered.size.toBengaliDigits()}টি ব্রত",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(FestivalSortOption.entries) { opt ->
          FilterChip(
            selected = sortOption == opt,
            onClick = { sortOption = opt },
            label = { Text(opt.labelBn) },
            leadingIcon = {
              if (sortOption == opt) {
                Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
              }
            },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("সব বিভাগ") },
            colors = ponjikaUtilityChipColors(),
          )
        }
        items(FestivalCategory.entries) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = cat },
            label = { Text(cat.labelBn) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }

    if (isComputingLunar) {
      item {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      }
    }

    if (filtered.isEmpty() && !isComputingLunar) {
      item {
        PonjikaEmptyState(
          titleBn = "কোনো উৎসব পাওয়া যায়নি",
          descriptionBn = "অনুসন্ধানের শর্ত পরিবর্তন করে দেখুন অথবা অন্য বছর নির্বাচন করুন।",
        )
      }
    } else {
      items(filtered, key = { "${it.date}_${it.id}" }) { fest ->
        val countdown = formatDaysDeltaBn(today, fest.date)
        val bnDate = remember(fest.date, settings.calendarConvention, settings.ayanamshaMode) {
          BengaliCalendarEngine.fromGregorian(fest.date, settings.calendarConvention, zone, settings.ayanamshaMode)
        }
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = { onSelectFestival(fest) },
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
                GlassPillBadge(text = fest.category.labelBn)
                GlassPillBadge(
                  text = countdown.labelBn,
                  containerColor = if (countdown.isUpcomingOrToday) {
                    MaterialTheme.colorScheme.primaryContainer
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
                  contentColor = if (countdown.isUpcomingOrToday) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                fest.date.formatBengaliDate(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
              )
            }
            Text(fest.nameBn, style = MaterialTheme.typography.titleMedium)
            Text(
              "বাংলা: ${bnDate.formattedShortBn()} · ${fest.date.dayOfWeek.toBengaliWeekday()}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              fest.shortNoteBn,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("বিস্তারিত আচার ও নিয়ম", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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

@Composable
fun FestivalDetailDialog(
  festival: FestivalObservance,
  onDismiss: () -> Unit,
  onRemind: () -> Unit,
  onViewPanchang: () -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = glass.solidModalSurface,
        border = BorderStroke(1.dp, glass.specularBorderTop),
        shadowElevation = 14.dp,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              GlassPillBadge(text = festival.category.labelBn)
              Text(festival.nameBn, style = MaterialTheme.typography.titleLarge)
              Text(
                festival.date.formatBengaliDate(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
              Icon(Icons.Outlined.Close, contentDescription = "বন্ধ")
            }
          }

          GlassInnerCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              DetailSectionBlock("তাৎপর্য", festival.significanceBn)
              DetailSectionBlock("পূজা ও আচার", festival.ritualsBn)
              DetailSectionBlock("উপবাস ও পারণ", festival.fastingRulesBn)
              DetailSectionBlock("আঞ্চলিক তথ্য", festival.regionalNotesBn)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onViewPanchang,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
            ) { Text("পঞ্জিকা দেখুন", maxLines = 1) }
            Button(
              onClick = onRemind,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
            ) {
              Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("রিমাইন্ডার", maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailSectionBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BangladeshHolidaysView(
  settings: PonjikaSettings,
  onOpenDate: (LocalDate) -> Unit,
) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  val today = remember(zone) { LocalDate.now(zone) }
  var year by remember { mutableIntStateOf(today.year.coerceIn(2025, 2030)) }
  var typeFilter by remember { mutableStateOf<HolidayType?>(null) }
  var searchQuery by remember { mutableStateOf("") }

  val holidays = remember(year, typeFilter, searchQuery) {
    val q = searchQuery.trim()
    BangladeshHolidayDatabase.holidaysForYear(year)
      .filter { typeFilter == null || it.type == typeFilter }
      .filter {
        q.isEmpty() ||
          it.nameBn.contains(q, ignoreCase = true) ||
          it.nameEn.contains(q, ignoreCase = true) ||
          it.descriptionBn.contains(q, ignoreCase = true)
      }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Outlined.Close, contentDescription = "অনুসন্ধান মুছুন")
            }
          }
        },
        placeholder = { Text("ছুটির নাম বা বিবরণ খুঁজুন...") },
      )
    }
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(SUPPORTED_CALENDAR_YEARS) { y ->
            FilterChip(
              selected = year == y,
              onClick = { year = y },
              label = { Text(y.toBengaliDigits()) },
              colors = ponjikaUtilityChipColors(),
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        Text(
          "${holidays.size.toBengaliDigits()}টি ছুটি",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = typeFilter == null,
            onClick = { typeFilter = null },
            label = { Text("সব ছুটি") },
            colors = ponjikaUtilityChipColors(),
          )
        }
        items(HolidayType.entries) { t ->
          FilterChip(
            selected = typeFilter == t,
            onClick = { typeFilter = t },
            label = { Text(t.labelBn) },
            colors = ponjikaUtilityChipColors(),
          )
        }
      }
    }
    if (holidays.isEmpty()) {
      item {
        PonjikaEmptyState(
          titleBn = "কোনো ছুটি পাওয়া যায়নি",
          descriptionBn = "নির্বাচিত বছর বা ফিল্টারে কোনো ছুটি অন্তর্ভুক্ত নেই।",
        )
      }
    } else {
      items(holidays, key = { it.id }) { hol ->
        val countdown = formatDaysDeltaBn(today, hol.date)
        val bnDate = remember(hol.date, settings.calendarConvention, settings.ayanamshaMode) {
          BengaliCalendarEngine.fromGregorian(hol.date, settings.calendarConvention, zone, settings.ayanamshaMode)
        }
        FrostedGlassCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenDate(hol.date) }) {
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
                GlassPillBadge(text = hol.type.labelBn)
                GlassPillBadge(
                  text = countdown.labelBn,
                  containerColor = if (countdown.isUpcomingOrToday) {
                    MaterialTheme.colorScheme.tertiaryContainer
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
                  contentColor = if (countdown.isUpcomingOrToday) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                hol.date.formatBengaliDate(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
              )
            }
            Text(hol.nameBn, style = MaterialTheme.typography.titleMedium)
            Text(
              "বাংলা তারিখ: ${bnDate.formattedFullBn()} (${bnDate.weekdayBn})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              hol.descriptionBn,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("পঞ্জিকায় দেখুন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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

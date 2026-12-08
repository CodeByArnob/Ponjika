package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.BengaliDate
import com.example.domain.model.BengaliSeason
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.ui.BengaliSpotlightFilter
import com.example.ui.CalendarDayCell
import com.example.ui.components.CalmMotionEase
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.LiquidCalendarDayCell
import com.example.ui.components.LiquidCalendarHeaderCard
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.PonjikaEmptyState
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.SectionHeader
import com.example.ui.components.SynchronizedCalendarLegendRow
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BengaliCalendarScreen(
  viewedMonth: Pair<Int, Int>,
  cells: List<CalendarDayCell>,
  leadingBlanks: Int,
  spotlightFilter: BengaliSpotlightFilter,
  settings: PonjikaSettings,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpMonthYear: (Int, Int) -> Unit,
  onJumpToday: () -> Unit,
  onSelectSpotlight: (BengaliSpotlightFilter) -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val (bnYear, bnMonth) = viewedMonth
  val season = BengaliSeason.fromMonthIndex(bnMonth)
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val glass = LocalPonjikaGlass.current
  val dockInset = LocalLiquidDockInset.current
  var showMonthPicker by remember { mutableStateOf(false) }

  val specialEvents = remember(cells) {
    cells.filter { it.isSpecialDay }
  }
  val monthIndexKey = bnYear * 12 + bnMonth

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("bengali_calendar_list"),
    contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp + dockInset),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Symmetrical Seasonal Liquid Glass Calendar Header + Month Navigation
    item {
      LiquidCalendarHeaderCard(
        titleText = "${BengaliDate.BENGALI_MONTHS_BN[bnMonth - 1]} ${bnYear.toBengaliDigits()}",
        subtitleText = "${season.nameBn} ঋতু · ${settings.calendarConvention.displayNameBn}",
        season = season,
        spotlightFilter = spotlightFilter,
        animationQuality = settings.animationQuality,
        reducedMotion = settings.reducedMotion,
        prevButtonTag = "bn_prev_month",
        nextButtonTag = "bn_next_month",
        pickerTriggerTag = "bn_month_picker_trigger",
        todayButtonTag = "bn_today_button",
        filterTagPrefix = "spotlight",
        onPrevMonth = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onPrevMonth()
        },
        onNextMonth = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onNextMonth()
        },
        onOpenPicker = { showMonthPicker = true },
        onSelectSpotlight = { filter ->
          performHaptic(PonjikaHapticStyle.CLICK)
          onSelectSpotlight(filter)
        },
        onJumpToday = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onJumpToday()
        },
      )
    }

    // 2. Seven-Column Bengali Calendar Grid (synchronized layout + smooth month slide)
    item {
      val cellAspectRatio = 0.78f
      FrostedGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 2.dp),
          ) {
            BengaliDate.WEEKDAYS_SUN_FIRST_BN.forEachIndexed { idx, wd ->
              val isWeekend = idx == 5 || idx == 6
              Text(
                text = wd,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isWeekend) glass.inauspiciousTint else MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          AnimatedContent(
            targetState = Triple(monthIndexKey, leadingBlanks, cells),
            transitionSpec = {
              val dur = if (settings.reducedMotion) 80 else 230
              if (settings.reducedMotion || targetState.first == initialState.first) {
                (fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))).using(SizeTransform(clip = false))
              } else {
                val forward = targetState.first > initialState.first
                val enter = slideInHorizontally(tween(dur, easing = CalmMotionEase)) { w -> if (forward) w / 4 else -w / 4 } +
                  fadeIn(tween(dur))
                val exit = slideOutHorizontally(tween(dur - 40, easing = CalmMotionEase)) { w -> if (forward) -w / 4 else w / 4 } +
                  fadeOut(tween(dur - 40))
                (enter togetherWith exit).using(SizeTransform(clip = false))
              }
            },
            contentKey = { it.first },
            label = "bn_month_grid_slide",
          ) { (_, activeLeading, activeCells) ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              val totalSlots = activeLeading + activeCells.size
              val rows = (totalSlots + 6) / 7
              for (r in 0 until rows) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  for (c in 0 until 7) {
                    val idx = r * 7 + c - activeLeading
                    if (idx in activeCells.indices) {
                      val cell = activeCells[idx]
                      val dimmed = spotlightFilter == BengaliSpotlightFilter.SPECIAL_DAYS && !cell.isSpecialDay
                      LiquidCalendarDayCell(
                        cell = cell,
                        primaryText = cell.bengaliDate.dayBn,
                        secondaryText = cell.gregorianDate.dayOfMonth.toString(),
                        secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cellTag = "bn_cell_${cell.bengaliDate.day}",
                        dimmed = dimmed,
                        aspectRatio = cellAspectRatio,
                        onClick = {
                          performHaptic(PonjikaHapticStyle.CLICK)
                          onSelectDate(cell.gregorianDate)
                        },
                        modifier = Modifier.weight(1f),
                      )
                    } else {
                      Spacer(
                        modifier = Modifier
                          .weight(1f)
                          .aspectRatio(cellAspectRatio),
                      )
                    }
                  }
                }
              }
            }
          }

          SynchronizedCalendarLegendRow()
        }
      }
    }

    // 3. Monthly Special Days & Festivals Summary
    item {
      SectionHeader(
        titleBn = "এই মাসের বিশেষ দিন ও তিথি",
        subtitleBn = "বিস্তারিত পঞ্জিকা দেখতে যেকোনো দিনে ট্যাপ করুন",
        icon = Icons.Outlined.EventAvailable,
      )
    }

    if (specialEvents.isEmpty()) {
      item {
        PonjikaEmptyState(
          titleBn = "কোনো বিশেষ দিন নেই",
          descriptionBn = "এই মাসে কোনো সরকারি ছুটি বা বিশেষ ব্রত উৎসব অন্তর্ভুক্ত নেই।",
          icon = Icons.Outlined.EventAvailable,
        )
      }
    } else {
      items(specialEvents, key = { it.gregorianDate.toString() }) { cell ->
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            onSelectDate(cell.gregorianDate)
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(0.75.dp, glass.tileBorder),
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = cell.bengaliDate.dayBn,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              val headline = buildList {
                cell.festivals.forEach { add(it.nameBn) }
                if (cell.isEkadashi) add("একাদশী ব্রত")
                if (cell.isPurnima) add("পূর্ণিমা")
                if (cell.isAmavasya) add("অমাবস্যা")
                if (cell.isSankranti) add("সংক্রান্তি")
                cell.holidays.forEach { add(it.nameBn) }
              }.distinct().joinToString(" · ")
              Text(
                headline,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${cell.bengaliDate.formattedShortBn()} · ${cell.gregorianDate.dayOfMonth.toBengaliDigits()} ${cell.gregorianDate.month.toBengaliName()} (${cell.tithiNameBn})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }

  if (showMonthPicker) {
    BengaliMonthYearPickerDialog(
      currentYear = bnYear,
      currentMonth = bnMonth,
      onDismiss = { showMonthPicker = false },
      onConfirm = { y, m ->
        onJumpMonthYear(y, m)
        showMonthPicker = false
      },
    )
  }
}

@Composable
private fun BengaliMonthYearPickerDialog(
  currentYear: Int,
  currentMonth: Int,
  onDismiss: () -> Unit,
  onConfirm: (Int, Int) -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  var pickedYear by remember { mutableIntStateOf(currentYear) }
  var pickedMonth by remember { mutableIntStateOf(currentMonth) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = glass.solidModalSurface,
    title = { Text("বাংলা মাস ও সাল নির্বাচন", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = { pickedYear-- }, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "আগের বছর")
          }
          Text("${pickedYear.toBengaliDigits()} বঙ্গাব্দ", style = MaterialTheme.typography.titleMedium)
          IconButton(onClick = { pickedYear++ }, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "পরের বছর")
          }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          for (row in 0..3) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (col in 0..2) {
                val m = row * 3 + col + 1
                val selected = pickedMonth == m
                Surface(
                  onClick = { pickedMonth = m },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(10.dp),
                  color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                  Text(
                    text = BengaliDate.BENGALI_MONTHS_BN[m - 1],
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(pickedYear, pickedMonth) }) { Text("যান") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("বাতিল") }
    },
  )
}

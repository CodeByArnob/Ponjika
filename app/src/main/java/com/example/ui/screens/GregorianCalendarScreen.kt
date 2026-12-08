package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.model.BengaliDate
import com.example.domain.model.CalendarConvention
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.ui.BengaliSpotlightFilter
import com.example.ui.CalendarDayCell
import com.example.ui.components.CalmMotionEase
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.LiquidCalendarDayCell
import com.example.ui.components.LiquidCalendarHeaderCard
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.SectionHeader
import com.example.ui.components.SynchronizedCalendarLegendRow
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GregorianCalendarScreen(
  viewedMonth: YearMonth,
  cells: List<CalendarDayCell>,
  settings: PonjikaSettings,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToMonth: (YearMonth) -> Unit,
  onJumpToday: () -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val glass = LocalPonjikaGlass.current
  val dockInset = LocalLiquidDockInset.current
  val context = LocalContext.current
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }

  var showGregPicker by remember { mutableStateOf(false) }
  var gregSpotlight by remember { mutableStateOf(BengaliSpotlightFilter.ALL_MONTH) }

  var gregToBnMode by remember { mutableStateOf(true) }
  var convGDate by remember { mutableStateOf(LocalDate.now(zone)) }
  var convBnYear by remember { mutableIntStateOf(1433) }
  var convBnMonth by remember { mutableIntStateOf(8) }
  var convBnDay by remember { mutableIntStateOf(1) }

  var diffStart by remember { mutableStateOf(LocalDate.now(zone).minusMonths(1)) }
  var diffEnd by remember { mutableStateOf(LocalDate.now(zone)) }
  var pickingDateFor by remember { mutableStateOf<String?>(null) }

  val firstOfMonth = viewedMonth.atDay(1)
  val leadingBlanks = firstOfMonth.dayOfWeek.value % 7
  val cellAspectRatio = 0.78f
  val monthIndexKey = viewedMonth.year * 12 + viewedMonth.monthValue
  val monthSeason = remember(viewedMonth, settings.calendarConvention, settings.ayanamshaMode) {
    BengaliCalendarEngine.fromGregorian(
      viewedMonth.atDay(15.coerceAtMost(viewedMonth.lengthOfMonth())),
      settings.calendarConvention,
      zone,
      settings.ayanamshaMode,
    ).season
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("gregorian_calendar_list"),
    contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp + dockInset),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Symmetrical Seasonal Liquid Glass Calendar Header (exact layout match with Bengali screen)
    item {
      LiquidCalendarHeaderCard(
        titleText = "${viewedMonth.month.toBengaliName()} ${viewedMonth.year.toBengaliDigits()}",
        subtitleText = "${viewedMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${viewedMonth.year} · ${monthSeason.nameBn} ঋতু",
        season = monthSeason,
        spotlightFilter = gregSpotlight,
        animationQuality = settings.animationQuality,
        reducedMotion = settings.reducedMotion,
        prevButtonTag = "en_prev_month",
        nextButtonTag = "en_next_month",
        pickerTriggerTag = "en_month_picker_trigger",
        todayButtonTag = "en_today_button",
        filterTagPrefix = "en_spotlight",
        onPrevMonth = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onPrevMonth()
        },
        onNextMonth = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onNextMonth()
        },
        onOpenPicker = { showGregPicker = true },
        onSelectSpotlight = { filter ->
          performHaptic(PonjikaHapticStyle.CLICK)
          gregSpotlight = filter
        },
        onJumpToday = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onJumpToday()
        },
      )
    }

    // 2. Gregorian 7-column Grid with safe Bengali sub-dates, smooth month slide, and synchronized Legend
    item {
      FrostedGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          val headers = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 2.dp),
          ) {
            headers.forEachIndexed { i, h ->
              Text(
                text = h,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (i == 5 || i == 6) glass.inauspiciousTint else MaterialTheme.colorScheme.onSurface,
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
            label = "en_month_grid_slide",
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
                      val dimmed = gregSpotlight == BengaliSpotlightFilter.SPECIAL_DAYS && !cell.isSpecialDay
                      LiquidCalendarDayCell(
                        cell = cell,
                        primaryText = cell.gregorianDate.dayOfMonth.toString(),
                        secondaryText = "${cell.bengaliDate.dayBn} ${cell.bengaliDate.monthShortNameBn}",
                        secondaryColor = MaterialTheme.colorScheme.primary,
                        cellTag = "en_cell_${cell.gregorianDate.dayOfMonth}",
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

    // 3. Bidirectional Date Converter
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth().testTag("date_converter_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SectionHeader(
            titleBn = "বাংলা ↔ ইংরেজী তারিখ রূপান্তর",
            subtitleBn = "উভয় পঞ্জিকা রীতিতে সঠিক রূপান্তর",
            icon = Icons.AutoMirrored.Outlined.CompareArrows,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            val chipColors = FilterChipDefaults.filterChipColors(
              containerColor = if (glass.isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else glass.tileSurface,
              labelColor = MaterialTheme.colorScheme.onSurface,
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            FilterChip(
              selected = gregToBnMode,
              onClick = { gregToBnMode = true },
              label = { Text("ইংরেজী → বাংলা") },
              colors = chipColors,
              modifier = Modifier.testTag("conv_mode_g2b"),
            )
            FilterChip(
              selected = !gregToBnMode,
              onClick = { gregToBnMode = false },
              label = { Text("বাংলা → ইংরেজী") },
              colors = chipColors,
              modifier = Modifier.testTag("conv_mode_b2g"),
            )
          }

          if (gregToBnMode) {
            GlassInnerCard(
              modifier = Modifier.fillMaxWidth(),
              onClick = { pickingDateFor = "conv" },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      "নির্বাচিত ইংরেজী তারিখ",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      "${convGDate.dayOfMonth.toBengaliDigits()} ${convGDate.month.toBengaliName()} ${convGDate.year.toBengaliDigits()} (${convGDate.dayOfWeek.toBengaliName()})",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
                Text(
                  "পরিবর্তন",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            val civil = BengaliCalendarEngine.fromGregorian(convGDate, CalendarConvention.BANGLADESH_REVISED, zone, settings.ayanamshaMode)
            val solar = BengaliCalendarEngine.fromGregorian(convGDate, CalendarConvention.TRADITIONAL_SOLAR, zone, settings.ayanamshaMode)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.60f else 0.78f),
              border = BorderStroke(0.85.dp, glass.tileBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("বাংলা একাডেমি: ${civil.formattedFullBn()} (${civil.weekdayBn})", style = MaterialTheme.typography.titleSmall)
                Text("সনাতন সৌর পঞ্জিকা: ${solar.formattedFullBn()} · ${solar.season.nameBn} ঋতু", style = MaterialTheme.typography.bodySmall)
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.CONFIRM)
                  val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  cb.setPrimaryClip(ClipData.newPlainText("বাংলা তারিখ", "${civil.formattedFullBn()} (${civil.weekdayBn})"))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
              ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("তারিখ কপি", maxLines = 1)
              }
              Button(
                onClick = { onSelectDate(convGDate) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.2f).defaultMinSize(minHeight = 46.dp),
              ) {
                Text("পঞ্জিকায় দেখুন", maxLines = 1)
              }
            }
          } else {
            // Bengali -> Gregorian stepper controls
            CalendarStepperRow(
              label = "বঙ্গাব্দ সাল",
              valueText = "${convBnYear.toBengaliDigits()} বঙ্গাব্দ",
              onMinus = { convBnYear-- },
              onPlus = { convBnYear++ },
            )

            var monthExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
              expanded = monthExpanded,
              onExpandedChange = { monthExpanded = it },
            ) {
              OutlinedTextField(
                value = BengaliDate.BENGALI_MONTHS_BN[convBnMonth - 1],
                onValueChange = {},
                readOnly = true,
                label = { Text("বাংলা মাস") },
                shape = RoundedCornerShape(14.dp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                modifier = Modifier
                  .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                  .fillMaxWidth(),
              )
              ExposedDropdownMenu(
                expanded = monthExpanded,
                onDismissRequest = { monthExpanded = false },
              ) {
                BengaliDate.BENGALI_MONTHS_BN.forEachIndexed { index, name ->
                  DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                      convBnMonth = index + 1
                      monthExpanded = false
                    },
                  )
                }
              }
            }

            val maxDay = BengaliCalendarEngine.daysInMonth(
              convBnYear, convBnMonth, settings.calendarConvention, zone, settings.ayanamshaMode
            )
            if (convBnDay > maxDay) convBnDay = maxDay
            CalendarStepperRow(
              label = "বাংলা দিন",
              valueText = "${convBnDay.toBengaliDigits()} তারিখ",
              onMinus = { convBnDay = if (convBnDay > 1) convBnDay - 1 else maxDay },
              onPlus = { convBnDay = if (convBnDay < maxDay) convBnDay + 1 else 1 },
            )

            val convertedGreg = BengaliCalendarEngine.toGregorian(
              convBnYear, convBnMonth, convBnDay, settings.calendarConvention, zone, settings.ayanamshaMode
            )
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.60f else 0.78f),
              border = BorderStroke(0.85.dp, glass.tileBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "ইংরেজী তারিখ: ${convertedGreg.dayOfMonth.toBengaliDigits()} ${convertedGreg.month.toBengaliName()} ${convertedGreg.year.toBengaliDigits()}",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "${convertedGreg.dayOfWeek.toBengaliName()} · $convertedGreg",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.CONFIRM)
                  val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  cb.setPrimaryClip(ClipData.newPlainText("ইংরেজী তারিখ", "${convertedGreg.dayOfMonth.toBengaliDigits()} ${convertedGreg.month.toBengaliName()} ${convertedGreg.year.toBengaliDigits()} ($convertedGreg)"))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
              ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("তারিখ কপি", maxLines = 1)
              }
              Button(
                onClick = { onSelectDate(convertedGreg) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.2f).defaultMinSize(minHeight = 46.dp),
              ) {
                Text("পঞ্জিকায় দেখুন", maxLines = 1)
              }
            }
          }
        }
      }
    }

    // 4. Date Difference Calculator
    item {
      val diff = remember(diffStart, diffEnd) {
        BengaliCalendarEngine.calculateDifference(diffStart, diffEnd)
      }
      FrostedGlassCard(modifier = Modifier.fillMaxWidth().testTag("date_diff_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SectionHeader(
            titleBn = "তারিখের ব্যবধান ক্যালকুলেটর",
            subtitleBn = "যেকোনো দুটি তারিখের মধ্যে বছর, মাস ও দিনের পার্থক্য",
            icon = Icons.Outlined.Calculate,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassInnerCard(
              modifier = Modifier.weight(1f),
              onClick = { pickingDateFor = "diffStart" },
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("শুরুর তারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  "${diffStart.dayOfMonth.toBengaliDigits()} ${diffStart.month.toBengaliName()} ${diffStart.year.toBengaliDigits()}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            GlassInnerCard(
              modifier = Modifier.weight(1f),
              onClick = { pickingDateFor = "diffEnd" },
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("শেষ তারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  "${diffEnd.dayOfMonth.toBengaliDigits()} ${diffEnd.month.toBengaliName()} ${diffEnd.year.toBengaliDigits()}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            border = BorderStroke(0.85.dp, glass.tileBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "${diff.years.toBengaliDigits()} বছর ${diff.months.toBengaliDigits()} মাস ${diff.days.toBengaliDigits()} দিন",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "মোট ${diff.totalDays.toInt().toBengaliDigits()} দিন (${diff.totalWeeks.toInt().toBengaliDigits()} সপ্তাহ ${diff.remainingWeekDays.toBengaliDigits()} দিন)",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }

  if (showGregPicker) {
    var y by remember { mutableIntStateOf(viewedMonth.year) }
    var m by remember { mutableIntStateOf(viewedMonth.monthValue) }
    AlertDialog(
      onDismissRequest = { showGregPicker = false },
      containerColor = glass.solidModalSurface,
      title = { Text("ইংরেজী মাস ও সাল", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { y-- }, modifier = Modifier.size(44.dp)) {
              Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "পূর্ববর্তী বছর")
            }
            Text(y.toBengaliDigits(), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { y++ }, modifier = Modifier.size(44.dp)) {
              Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "পরবর্তী বছর")
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0..3) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0..2) {
                  val mv = r * 3 + c + 1
                  Surface(
                    onClick = { m = mv },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (m == mv) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                  ) {
                    Text(
                      text = Month.of(mv).toBengaliName(),
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(vertical = 9.dp, horizontal = 3.dp),
                      textAlign = TextAlign.Center,
                      color = if (m == mv) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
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
        TextButton(onClick = {
          onJumpToMonth(YearMonth.of(y, m))
          showGregPicker = false
        }) { Text("যান") }
      },
      dismissButton = { TextButton(onClick = { showGregPicker = false }) { Text("বাতিল") } },
    )
  }

  pickingDateFor?.let { target ->
    val initial = when (target) {
      "conv" -> convGDate
      "diffStart" -> diffStart
      else -> diffEnd
    }
    SimpleGregorianDatePickerDialog(
      initialDate = initial,
      onDismiss = { pickingDateFor = null },
      onConfirm = { picked ->
        when (target) {
          "conv" -> convGDate = picked
          "diffStart" -> diffStart = picked
          "diffEnd" -> diffEnd = picked
        }
        pickingDateFor = null
      },
    )
  }
}

@Composable
private fun CalendarStepperRow(
  label: String,
  valueText: String,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
) {
  GlassInnerCard(
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(onClick = onMinus, modifier = Modifier.size(44.dp)) {
        Icon(Icons.Outlined.Remove, contentDescription = "$label কমান", tint = MaterialTheme.colorScheme.primary)
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valueText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      }
      IconButton(onClick = onPlus, modifier = Modifier.size(44.dp)) {
        Icon(Icons.Outlined.Add, contentDescription = "$label বাড়ান", tint = MaterialTheme.colorScheme.primary)
      }
    }
  }
}

@Composable
fun SimpleGregorianDatePickerDialog(
  initialDate: LocalDate,
  onDismiss: () -> Unit,
  onConfirm: (LocalDate) -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  var year by remember { mutableIntStateOf(initialDate.year.coerceIn(1900, 2100)) }
  var month by remember { mutableIntStateOf(initialDate.monthValue) }
  var day by remember { mutableIntStateOf(initialDate.dayOfMonth) }
  val maxDays = YearMonth.of(year, month).lengthOfMonth()
  if (day > maxDays) day = maxDays

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = glass.solidModalSurface,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("তারিখ নির্বাচন", style = MaterialTheme.typography.titleLarge)
        Text(
          "${day.toBengaliDigits()} ${Month.of(month).toBengaliName()} ${year.toBengaliDigits()}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CalendarStepperRow(
          label = "বছর",
          valueText = year.toBengaliDigits(),
          onMinus = { year = (year - 1).coerceAtLeast(1900) },
          onPlus = { year = (year + 1).coerceAtMost(2100) },
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { year = (year - 10).coerceAtLeast(1900) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp),
          ) { Text("-১০ বছর", style = MaterialTheme.typography.labelMedium) }
          OutlinedButton(
            onClick = { year = (year + 10).coerceAtMost(2100) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp),
          ) { Text("+১০ বছর", style = MaterialTheme.typography.labelMedium) }
        }
        CalendarStepperRow(
          label = "মাস",
          valueText = Month.of(month).toBengaliName(),
          onMinus = { month = if (month > 1) month - 1 else 12 },
          onPlus = { month = if (month < 12) month + 1 else 1 },
        )
        CalendarStepperRow(
          label = "দিন",
          valueText = day.toBengaliDigits(),
          onMinus = { day = if (day > 1) day - 1 else maxDays },
          onPlus = { day = if (day < maxDays) day + 1 else 1 },
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(LocalDate.of(year, month, day)) }) { Text("নিশ্চিত করুন") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}

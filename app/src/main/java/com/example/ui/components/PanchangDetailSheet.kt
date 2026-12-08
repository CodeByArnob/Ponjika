package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ReminderEntity
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.CalendarConvention
import com.example.domain.model.PanchangDay
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.formatBengaliDateTime
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.formatBengaliTimeRange
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.domain.panchang.PanchangShareFormatter
import com.example.ui.theme.LocalPonjikaGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanchangDetailSheet(
  day: PanchangDay,
  existingNote: String,
  existingReminder: ReminderEntity?,
  onDismiss: () -> Unit,
  onSaveNote: (String) -> Unit,
  onToggleReminder: (titleBn: String, messageBn: String) -> Unit,
  settings: PonjikaSettings = PonjikaSettings(),
  onShowMessage: (String) -> Unit = {},
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val glass = LocalPonjikaGlass.current
  val context = LocalContext.current
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val festivals = remember(day.gregorianDate) { FestivalDatabase.festivalsForDate(day.gregorianDate) }
  val holidays = remember(day.gregorianDate) { BangladeshHolidayDatabase.holidaysForDate(day.gregorianDate) }
  var noteInput by remember(day.gregorianDate, existingNote) { mutableStateOf(existingNote) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = glass.solidModalSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val activeBn = if (settings.calendarConvention == CalendarConvention.TRADITIONAL_SOLAR) {
        day.bengaliSolarDate
      } else {
        day.bengaliCivilDate
      }
      val secondaryBn = if (settings.calendarConvention == CalendarConvention.TRADITIONAL_SOLAR) {
        "সরকারি সংশোধিত: ${day.bengaliCivilDate.formattedShortBn()}"
      } else {
        "সনাতন সৌর তারিখ: ${day.bengaliSolarDate.formattedShortBn()}"
      }

      // Clean Full-Width Header with Lunar Phase Orb
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LunarPhaseOrb(
          tithiNumber = day.tithi.number,
          illuminationPercent = day.sunMoon.lunarIlluminationPercent,
          modifier = Modifier.size(54.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = activeBn.formattedFullBn(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "${day.gregorianDate.dayOfMonth.toBengaliDigits()} ${day.gregorianDate.month.toBengaliName()} ${day.gregorianDate.year.toBengaliDigits()} · ${activeBn.weekdayBn}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "$secondaryBn · ঋতু: ${activeBn.season.nameBn}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      // Dedicated Copy & Share Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            val text = PanchangShareFormatter.formatSummary(day, settings.selectedLocation, settings.calendarConvention)
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("পঞ্জিকা দিনপঞ্জি", text))
            onShowMessage("পঞ্জিকা সারাংশ কপি করা হয়েছে")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 44.dp)
            .testTag("sheet_copy_panchang_button"),
        ) {
          Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("কপি করুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            val text = PanchangShareFormatter.formatSummary(day, settings.selectedLocation, settings.calendarConvention)
            val intent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, "পঞ্জিকা — ${day.bengaliCivilDate.formattedFullBn()}")
              putExtra(Intent.EXTRA_TEXT, text)
            }
            runCatching { context.startActivity(Intent.createChooser(intent, "পঞ্জিকা শেয়ার করুন")) }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 44.dp)
            .testTag("sheet_share_panchang_button"),
        ) {
          Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("শেয়ার করুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      day.ekadashiObservance?.let { ek ->
        GlassInnerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            GlassPillBadge(
              text = if (ek.isFastingDay) "পবিত্র একাদশী ব্রত" else "একাদশী পারণ দিবস",
              containerColor = glass.goldContainer,
              contentColor = glass.goldAccent,
            )
            Text(ek.ekadashiNameBn, style = MaterialTheme.typography.titleMedium)
            Text(ek.significanceBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ek.paranaStart != null && ek.paranaEnd != null) {
              Text(
                text = "পারণ সময়: ${formatBengaliTimeRange(ek.paranaStart, ek.paranaEnd)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      if (festivals.isNotEmpty() || holidays.isNotEmpty()) {
        GlassInnerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(titleBn = "উৎসব ও সরকারি ছুটি", icon = Icons.Outlined.Celebration)
            festivals.forEach { f ->
              Text("• ${f.nameBn}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
              Text(f.significanceBn, style = MaterialTheme.typography.bodySmall)
              Text("আচার: ${f.ritualsBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            holidays.forEach { h ->
              Text("• ${h.nameBn} (${h.type.labelBn})", style = MaterialTheme.typography.titleSmall, color = glass.goldAccent)
              Text(h.descriptionBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }

      GlassInnerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("দৈনিক পঞ্জিকা বিবরণ", style = MaterialTheme.typography.titleMedium)
          PanchangRow("চান্দ্র মাস", "${day.lunarMasaBn} (${day.tithi.paksha.nameBn})", dividerColor = glass.subtleDivider)
          PanchangRow("তিথি", "${day.tithi.nameBn} (শেষ: ${day.tithi.endTime.formatBengaliDateTime()})", dividerColor = glass.subtleDivider)
          PanchangRow("নক্ষত্র", "${day.nakshatra.nameBn} · অধিপতি ${day.nakshatra.lordBn} (শেষ: ${day.nakshatra.endTime.formatBengaliDateTime()})", dividerColor = glass.subtleDivider)
          PanchangRow("যোগ ও করণ", "${day.yoga.nameBn} যোগ · ${day.karana.nameBn} করণ", dividerColor = glass.subtleDivider)
          PanchangRow("চন্দ্র ও সূর্য রাশি", "${day.moonRashi.nameBn} (চন্দ্র) · ${day.sunRashi.nameBn} (রবি)", dividerColor = glass.subtleDivider)
          PanchangRow("সম্বৎ / শকাব্দ", "বিক্রম ${day.samvatVikram.toBengaliDigits()} · শকাব্দ ${day.shakaSamvat.toBengaliDigits()}", showDivider = day.isSankranti && day.sankrantiNameBn != null, dividerColor = glass.subtleDivider)
          if (day.isSankranti && day.sankrantiNameBn != null) {
            PanchangRow("সংক্রান্তি", day.sankrantiNameBn, showDivider = false, dividerColor = glass.subtleDivider)
          }
        }
      }

      GlassInnerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionHeader(titleBn = "শুভ-অশুভ মুহূর্ত ও সূর্য-চন্দ্র সময়", icon = Icons.Outlined.Schedule)
          PanchangRow("সূর্যোদয় / সূর্যাস্ত", "${day.sunMoon.sunrise.formatBengaliTime()} / ${day.sunMoon.sunset.formatBengaliTime()}", dividerColor = glass.subtleDivider)
          PanchangRow(
            "চন্দ্রোদয় / চন্দ্রাস্ত",
            "${day.sunMoon.moonrise?.formatBengaliTime() ?: "নেই"} / ${day.sunMoon.moonset?.formatBengaliTime() ?: "নেই"}",
            dividerColor = glass.subtleDivider,
          )
          PanchangRow(day.amritaYoga.titleBn, formatBengaliTimeRange(day.amritaYoga.start, day.amritaYoga.end), glass.auspiciousTint, dividerColor = glass.subtleDivider)
          PanchangRow(day.abhijitMuhurta.titleBn, formatBengaliTimeRange(day.abhijitMuhurta.start, day.abhijitMuhurta.end), glass.auspiciousTint, dividerColor = glass.subtleDivider)
          PanchangRow(day.brahmaMuhurta.titleBn, formatBengaliTimeRange(day.brahmaMuhurta.start, day.brahmaMuhurta.end), glass.auspiciousTint, dividerColor = glass.subtleDivider)
          PanchangRow(day.rahuKaal.titleBn, formatBengaliTimeRange(day.rahuKaal.start, day.rahuKaal.end), glass.inauspiciousTint, dividerColor = glass.subtleDivider)
          PanchangRow(day.gulikaKaal.titleBn, formatBengaliTimeRange(day.gulikaKaal.start, day.gulikaKaal.end), glass.inauspiciousTint, dividerColor = glass.subtleDivider)
          PanchangRow(day.yamagandaKaal.titleBn, formatBengaliTimeRange(day.yamagandaKaal.start, day.yamagandaKaal.end), glass.inauspiciousTint, showDivider = false, dividerColor = glass.subtleDivider)
        }
      }

      GlassInnerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("ব্যক্তিগত নোট ও অনুস্মারক", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = noteInput,
            onValueChange = { noteInput = it },
            label = { Text("এই দিনের জন্য ব্যক্তিগত নোট লিখুন") },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("panchang_note_input"),
            shape = RoundedCornerShape(14.dp),
            maxLines = 3,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { onSaveNote(noteInput) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("save_note_button"),
            ) {
              Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("নোট রাখুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val title = festivals.firstOrNull()?.nameBn
              ?: day.ekadashiObservance?.ekadashiNameBn
              ?: "${day.bengaliCivilDate.formattedShortBn()} (${day.tithi.nameBn})"
            val msg = "${day.tithi.nameBn} · ${day.nakshatra.nameBn} নক্ষত্র"
            Button(
              onClick = { onToggleReminder(title, msg) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("toggle_reminder_button"),
            ) {
              Icon(
                imageVector = if (existingReminder != null) Icons.Outlined.NotificationsOff else Icons.Outlined.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                if (existingReminder != null) "বাতিল করুন" else "রিমাইন্ডার",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PanchangRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  showDivider: Boolean = true,
  dividerColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(0.38f),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = valueColor,
        modifier = Modifier.weight(0.62f),
      )
    }
    if (showDivider) {
      HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
    }
  }
}

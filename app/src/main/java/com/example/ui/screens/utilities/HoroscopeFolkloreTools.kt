package com.example.ui.screens.utilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.calendar.BengaliCalendarEngine
import com.example.domain.data.TideAndFolkloreDatabase
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.domain.panchang.AshtakootMatchEngine
import com.example.domain.panchang.PanchangEngine
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.screens.SimpleGregorianDatePickerDialog
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HoroscopeView(settings: PonjikaSettings) {
  val zone = runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  var showAshtakootTab by remember { mutableStateOf(false) }

  var birthDate by remember { mutableStateOf(LocalDate.of(1998, 5, 14)) }
  var showBirthDatePicker by remember { mutableStateOf(false) }

  val birthPanchang = remember(birthDate, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool) {
    PanchangEngine.calculateDay(birthDate, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool)
  }
  val bnBirth = remember(birthDate, settings.calendarConvention, settings.ayanamshaMode) {
    BengaliCalendarEngine.fromGregorian(birthDate, settings.calendarConvention, zone, settings.ayanamshaMode)
  }
  var selectedRashi by remember(birthPanchang.moonRashi.number) {
    mutableIntStateOf(birthPanchang.moonRashi.number)
  }

  var brideBirthDate by remember { mutableStateOf(LocalDate.of(2000, 3, 18)) }
  var groomBirthDate by remember { mutableStateOf(LocalDate.of(1997, 8, 22)) }
  var pickingPartner by remember { mutableStateOf<String?>(null) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = !showAshtakootTab,
          onClick = { showAshtakootTab = false },
          label = { Text("জন্মরাশি ও পরিচিতি") },
          colors = ponjikaUtilityChipColors(),
          modifier = Modifier.testTag("horoscope_tab_rashi"),
        )
        FilterChip(
          selected = showAshtakootTab,
          onClick = { showAshtakootTab = true },
          label = { Text("যোটক বিচার (৩৬ গুণ)") },
          leadingIcon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp)) },
          colors = ponjikaUtilityChipColors(),
          modifier = Modifier.testTag("horoscope_tab_ashtakoot"),
        )
      }
    }

    if (!showAshtakootTab) {
      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassPillBadge(
              text = "সাংস্কৃতিক ও প্রথাগত তথ্য (বৈজ্ঞানিক নিশ্চয়তা নয়)",
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              "জন্মতারিখ অনুযায়ী চন্দ্ররাশি, জন্ম নক্ষত্র ও বাংলা জন্মতিথি নির্ণয় (সূর্যোদয় অবস্থানে) এবং প্রথাগত রাশি-পরিচিতি।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = { showBirthDatePicker = true },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            ) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("জন্মতারিখ: ${birthDate.formatBengaliDate()}")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
              "জন্মচন্দ্ররাশি: ${birthPanchang.moonRashi.symbol} ${birthPanchang.moonRashi.nameBn} · জন্ম নক্ষত্র: ${birthPanchang.nakshatra.nameBn}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              "বাংলা জন্মতারিখ: ${bnBirth.formattedFullBn()} (${bnBirth.weekdayBn}) · জন্মতিথি: ${birthPanchang.tithi.nameBn}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(PanchangEngine.RASHIS, key = { it.number }) { r ->
            FilterChip(
              selected = selectedRashi == r.number,
              onClick = { selectedRashi = r.number },
              label = { Text("${r.symbol} ${r.nameBn}") },
              colors = ponjikaUtilityChipColors(),
            )
          }
        }
      }

      item {
        val r = PanchangEngine.RASHIS.first { it.number == selectedRashi }
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                "${r.symbol} ${r.nameBn} রাশি",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(8.dp))
              GlassPillBadge(text = r.nameEn)
            }
            Text(
              "তত্ত্ব: ${r.elementBn} · রাশ্যাধিপতি: ${r.lordBn}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              TideAndFolkloreDatabase.horoscopeInsightForRashi(r.number),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    } else {
      val brideDay = PanchangEngine.calculateDay(brideBirthDate, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool)
      val groomDay = PanchangEngine.calculateDay(groomBirthDate, settings.selectedLocation, settings.ayanamshaMode, settings.ekadashiSchool)
      val match = AshtakootMatchEngine.evaluate(
        brideRashiNumber = brideDay.moonRashi.number,
        brideNakshatraNumber = brideDay.nakshatra.number,
        groomRashiNumber = groomDay.moonRashi.number,
        groomNakshatraNumber = groomDay.nakshatra.number,
      )

      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassPillBadge(
              text = "অষ্টকূট ৩৬ গুণ মিলন (সাংস্কৃতিক প্রথাগত বিচার)",
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            GlassInnerCard(
              modifier = Modifier.fillMaxWidth(),
              onClick = { pickingPartner = "bride" },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text("পাত্রীর জন্মতারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(brideBirthDate.formatBengaliDate(), style = MaterialTheme.typography.titleSmall)
                  Text("${brideDay.moonRashi.nameBn} রাশি · ${brideDay.nakshatra.nameBn} নক্ষত্র", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Outlined.CalendarMonth, contentDescription = "পাত্রীর জন্মতারিখ পরিবর্তন", tint = MaterialTheme.colorScheme.primary)
              }
            }
            GlassInnerCard(
              modifier = Modifier.fillMaxWidth(),
              onClick = { pickingPartner = "groom" },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text("পাত্রের জন্মতারিখ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(groomBirthDate.formatBengaliDate(), style = MaterialTheme.typography.titleSmall)
                  Text("${groomDay.moonRashi.nameBn} রাশি · ${groomDay.nakshatra.nameBn} নক্ষত্র", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Outlined.CalendarMonth, contentDescription = "পাত্রের জন্মতারিখ পরিবর্তন", tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }
      }

      item {
        val scoreStr = if (match.totalScore % 1.0 == 0.0) {
          match.totalScore.toInt().toBengaliDigits()
        } else {
          match.totalScore.toString().toBengaliDigits()
        }
        FrostedGlassCard(modifier = Modifier.fillMaxWidth().testTag("ashtakoot_result_card")) {
          val glass = LocalPonjikaGlass.current
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("$scoreStr / ৩৬ গুণ", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
              GlassPillBadge(
                text = match.tierBn,
                containerColor = if (match.totalScore >= 18.0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                contentColor = if (match.totalScore >= 18.0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
              )
            }
            LinearProgressIndicator(
              progress = { (match.totalScore / match.maxScore).toFloat().coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = if (match.totalScore >= 18.0) glass.success else MaterialTheme.colorScheme.tertiary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(match.summaryBn, style = MaterialTheme.typography.bodyMedium)
            if (match.doshaAlertsBn.isNotEmpty()) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              match.doshaAlertsBn.forEach { alert ->
                Text("• $alert", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
              }
            }
          }
        }
      }

      items(match.koots, key = { it.nameBn }) { k ->
        val obtainedStr = if (k.obtainedScore % 1.0 == 0.0) k.obtainedScore.toInt().toBengaliDigits() else k.obtainedScore.toString().toBengaliDigits()
        val maxStr = k.maxScore.toInt().toBengaliDigits()
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(k.nameBn, style = MaterialTheme.typography.titleSmall)
              Text(k.detailBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Text(
              "$obtainedStr / $maxStr",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }

  if (showBirthDatePicker) {
    SimpleGregorianDatePickerDialog(
      initialDate = birthDate,
      onDismiss = { showBirthDatePicker = false },
      onConfirm = {
        birthDate = it
        showBirthDatePicker = false
      },
    )
  }

  pickingPartner?.let { partner ->
    SimpleGregorianDatePickerDialog(
      initialDate = if (partner == "bride") brideBirthDate else groomBirthDate,
      onDismiss = { pickingPartner = null },
      onConfirm = { picked ->
        if (partner == "bride") brideBirthDate = picked else groomBirthDate = picked
        pickingPartner = null
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolkloreView() {
  var showTil by remember { mutableStateOf(true) }
  var searchQuery by remember { mutableStateOf("") }
  val sourceList = if (showTil) TideAndFolkloreDatabase.TIL_TATTWA else TideAndFolkloreDatabase.TIKTIKI_TATTWA
  val filtered = remember(sourceList, searchQuery) {
    val q = searchQuery.trim()
    if (q.isEmpty()) sourceList
    else sourceList.filter {
      it.bodyPartOrCueBn.contains(q, ignoreCase = true) ||
        it.traditionalMeaningBn.contains(q, ignoreCase = true)
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassPillBadge(
            text = "প্রথাগত লোকবিশ্বাস (Folklore — বৈজ্ঞানিক তথ্য নয়)",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
          Text(
            "তিল তত্ত্ব ও টিকটিকি তত্ত্ব বাংলা লোকসাহিত্য ও প্রাচীন পঞ্জিকার সাংস্কৃতিক অংশ; এর কোনো বৈজ্ঞানিক ভিত্তি নেই।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilterChip(
              selected = showTil,
              onClick = { showTil = true },
              label = { Text("তিল তত্ত্ব (${TideAndFolkloreDatabase.TIL_TATTWA.size.toBengaliDigits()})") },
              colors = ponjikaUtilityChipColors(),
            )
            FilterChip(
              selected = !showTil,
              onClick = { showTil = false },
              label = { Text("টিকটিকি তত্ত্ব (${TideAndFolkloreDatabase.TIKTIKI_TATTWA.size.toBengaliDigits()})") },
              colors = ponjikaUtilityChipColors(),
            )
          }
        }
      }
    }
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier.fillMaxWidth().testTag("folklore_search_input"),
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
        placeholder = { Text("শরীরের অংশ বা লক্ষণ খুঁজুন...") },
      )
    }
    items(filtered, key = { it.id }) { entry ->
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(entry.bodyPartOrCueBn, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Text(entry.traditionalMeaningBn, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}

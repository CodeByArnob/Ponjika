package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.location.GpsFetchError
import com.example.data.location.LocationHelper
import com.example.domain.model.AnimationQuality
import com.example.domain.model.AyanamshaMode
import com.example.domain.model.BengaliFontOption
import com.example.domain.model.CalendarConvention
import com.example.domain.model.EkadashiSchool
import com.example.domain.model.GeoLocation
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.PresetLocations
import com.example.domain.model.ThemePreference
import com.example.domain.model.toBengaliDigits
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.PonjikaPageHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.performReliableHaptic
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  settings: PonjikaSettings,
  onUpdateTheme: (ThemePreference) -> Unit,
  onUpdateFont: (BengaliFontOption) -> Unit,
  onUpdateFontScale: (Float) -> Unit,
  onUpdateConvention: (CalendarConvention) -> Unit,
  onUpdateAyanamsha: (AyanamshaMode) -> Unit,
  onUpdateEkadashiSchool: (EkadashiSchool) -> Unit,
  onSelectManualLocation: (GeoLocation) -> Unit,
  onApplyGpsLocation: (android.location.Location) -> Unit,
  onUpdateNotifications: ((NotificationPreferences) -> NotificationPreferences) -> Unit,
  onUpdateHaptics: (Boolean) -> Unit,
  onUpdateAnimationQuality: (AnimationQuality) -> Unit,
  onUpdateReducedMotion: (Boolean) -> Unit,
  onExportBackup: suspend () -> String,
  onRestoreBackup: (String) -> Unit,
  onReplayTutorial: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val scope = rememberCoroutineScope()
  val glass = LocalPonjikaGlass.current
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)

  var showLocationPicker by remember { mutableStateOf(false) }
  var isFetchingGps by remember { mutableStateOf(false) }
  var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
  var gpsErrorType by remember { mutableStateOf<GpsFetchError?>(null) }
  var notifPermissionDenied by remember { mutableStateOf(false) }
  var showMethodologyDialog by remember { mutableStateOf(false) }
  var showPrivacyDialog by remember { mutableStateOf(false) }
  var backupFeedback by remember { mutableStateOf<String?>(null) }

  fun fetchGpsNow() {
    isFetchingGps = true
    gpsStatusMessage = "বর্তমান জিপিএস অবস্থান নির্ণয় করা হচ্ছে..."
    gpsErrorType = null
    LocationHelper.fetchBestCoarseLocationWithStatus(
      context = context,
      onSuccess = { loc ->
        isFetchingGps = false
        gpsErrorType = null
        performHaptic(PonjikaHapticStyle.CONFIRM)
        onApplyGpsLocation(loc)
        gpsStatusMessage = "জিপিএস অবস্থান হালনাগাদ হয়েছে।"
      },
      onFailure = { errType, msg ->
        isFetchingGps = false
        gpsErrorType = errType
        gpsStatusMessage = msg
      },
    )
  }

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          val json = onExportBackup()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("ফাইল লেখা যায়নি")
          }
        }.onSuccess {
          performHaptic(PonjikaHapticStyle.CONFIRM)
          backupFeedback = "ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে।"
        }.onFailure { err ->
          backupFeedback = "ব্যাকআপ ব্যর্থ: ${err.localizedMessage ?: "ত্রুটি"}"
        }
      }
    }
  }

  val restoreLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.readText()
              ?: error("ফাইল পড়া যায়নি")
          }
        }.onSuccess { json ->
          performHaptic(PonjikaHapticStyle.CONFIRM)
          onRestoreBackup(json)
        }.onFailure { err ->
          backupFeedback = "ফাইল পুনরুদ্ধার ব্যর্থ: ${err.localizedMessage ?: "ত্রুটি"}"
        }
      }
    }
  }

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      fetchGpsNow()
    } else {
      isFetchingGps = false
      gpsErrorType = GpsFetchError.PERMISSION_REQUIRED
      gpsStatusMessage = "লোকেশন অনুমতি দেওয়া হয়নি — ফোনের Settings > Apps > Ponjika > Permissions থেকে অনুমতি দিন অথবা ম্যানুয়াল শহর বেছে নিন।"
    }
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      notifPermissionDenied = false
      onUpdateNotifications { it.copy(masterEnabled = true) }
    } else {
      notifPermissionDenied = true
      onUpdateNotifications { it.copy(masterEnabled = false) }
    }
  }

  val dockInset = LocalLiquidDockInset.current

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("settings_list"),
    contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp + dockInset),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Page Header + Theme, Bengali Typography & Font Scale
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PonjikaPageHeader(
          titleBn = "সেটিংস",
          subtitleBn = "দৃশ্যপট, বাংলা বর্ণমালা, পঞ্জিকা রীতি ও ব্যাকআপ",
        )
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SectionHeader(
            titleBn = "থিম ও বর্ণমালা",
            subtitleBn = "থিম, বাংলা ফন্ট ও লেখার আকার",
            icon = Icons.Outlined.Palette,
          )
          HorizontalDivider(color = glass.subtleDivider)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.DarkMode,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              "অ্যাপের থিম",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          // Sleek segmented pill track for Theme Selection
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = glass.tileSurface,
            border = BorderStroke(0.85.dp, glass.tileBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ThemePreference.entries.forEach { pref ->
                val isSelected = settings.themePreference == pref
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable {
                      performHaptic(PonjikaHapticStyle.CLICK)
                      onUpdateTheme(pref)
                    },
                  shape = RoundedCornerShape(11.dp),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                ) {
                  Text(
                    text = pref.shortLabelBn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 9.dp),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Outlined.FontDownload,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              "বাংলা ফন্ট",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BengaliFontOption.entries.forEach { fontOpt ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    performHaptic(PonjikaHapticStyle.CLICK)
                    onUpdateFont(fontOpt)
                  }
                  .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(
                  selected = settings.bengaliFont == fontOpt,
                  onClick = {
                    performHaptic(PonjikaHapticStyle.CLICK)
                    onUpdateFont(fontOpt)
                  },
                  colors = ponjikaRadioColors(),
                )
                Column {
                  Text(
                    fontOpt.labelBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    fontOpt.labelEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          HorizontalDivider(color = glass.subtleDivider)
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              "ফন্টের আকার: ${(settings.fontScale * 100).toInt().toBengaliDigits()}%",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Slider(
              value = settings.fontScale,
              onValueChange = { raw ->
                val snapped = (raw * 20f).roundToInt() / 20f
                onUpdateFontScale(snapped.coerceIn(0.85f, 1.25f))
              },
              valueRange = 0.85f..1.25f,
              steps = 7,
              colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                activeTickColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                inactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
              ),
              modifier = Modifier.testTag("font_scale_slider"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("ছোট (৮৫%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("স্বাভাবিক", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("বড় (১২৫%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
      }
    }

    // 2. Calendar & Panchang Conventions
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            titleBn = "পঞ্জিকা ও বর্ষপঞ্জি রীতি",
            subtitleBn = "সরকারি বাংলা বর্ষপঞ্জি ও সনাতন পঞ্জিকা পৃথকভাবে সমর্থিত",
            icon = Icons.Outlined.Tune,
          )
          HorizontalDivider(color = glass.subtleDivider)
          Text(
            "বাংলা তারিখ গণনা রীতি",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          CalendarConvention.entries.forEach { conv ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  onUpdateConvention(conv)
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = settings.calendarConvention == conv,
                onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  onUpdateConvention(conv)
                },
                colors = ponjikaRadioColors(),
              )
              Text(
                conv.displayNameBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          HorizontalDivider(color = glass.subtleDivider)
          Text(
            "অয়নাংশ পদ্ধতি (Ayanamsha)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AyanamshaMode.entries.forEach { mode ->
              FilterChip(
                selected = settings.ayanamshaMode == mode,
                onClick = {
                  performHaptic(PonjikaHapticStyle.TICK)
                  onUpdateAyanamsha(mode)
                },
                label = { Text(mode.shortLabelBn, maxLines = 1) },
                colors = ponjikaFilterChipColors(),
              )
            }
          }
          HorizontalDivider(color = glass.subtleDivider)
          Text(
            "একাদশী ব্রত রীতি",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          EkadashiSchool.entries.forEach { school ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  onUpdateEkadashiSchool(school)
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = settings.ekadashiSchool == school,
                onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  onUpdateEkadashiSchool(school)
                },
                colors = ponjikaRadioColors(),
              )
              Text(
                school.labelBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // 3. Location Settings
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            titleBn = "অবস্থান (সূর্যোদয়, পঞ্জিকা ও আবহাওয়া)",
            subtitleBn = "বর্তমান: ${settings.selectedLocation.nameBn} (${String.format("%.2f", settings.selectedLocation.latitude).toBengaliDigits()}, ${String.format("%.2f", settings.selectedLocation.longitude).toBengaliDigits()})",
            icon = Icons.Outlined.LocationOn,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                showLocationPicker = true
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("manual_location_button"),
            ) {
              Text("শহর বাছুন", maxLines = 1)
            }
            Button(
              onClick = {
                if (isFetchingGps) return@Button
                performHaptic(PonjikaHapticStyle.CLICK)
                if (LocationHelper.hasCoarseLocationPermission(context)) {
                  fetchGpsNow()
                } else {
                  locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
              },
              enabled = !isFetchingGps,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("gps_location_button"),
            ) {
              if (isFetchingGps) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Icon(Icons.Outlined.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
              }
              Spacer(Modifier.width(6.dp))
              Text(if (isFetchingGps) "নির্ণয় হচ্ছে..." else "জিপিএস", maxLines = 1)
            }
          }
          gpsStatusMessage?.let { msg ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (gpsErrorType != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
              if (gpsErrorType != null) {
                TextButton(onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  if (LocationHelper.hasCoarseLocationPermission(context)) {
                    fetchGpsNow()
                  } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                  }
                }) {
                  Text("আবার চেষ্টা")
                }
              }
            }
          }
        }
      }
    }

    // 4. Notifications
    item {
      val np = settings.notifications
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionHeader(titleBn = "বিজ্ঞপ্তি ও অনুস্মারক", icon = Icons.Outlined.Notifications)
          SettingSwitchRow(
            label = "সকল পঞ্জিকা বিজ্ঞপ্তি চালু",
            checked = np.masterEnabled,
            onCheckedChange = { wantEnable ->
              if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                  context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                  notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  onUpdateNotifications { it.copy(masterEnabled = true) }
                }
              } else {
                onUpdateNotifications { it.copy(masterEnabled = wantEnable) }
              }
            },
          )
          if (notifPermissionDenied) {
            Text(
              "বিজ্ঞপ্তির অনুমতি প্রত্যাখ্যাত হয়েছে। অনুগ্রহ করে সিস্টেম সেটিংস থেকে অনুমতি দিন।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
          if (np.masterEnabled) {
            HorizontalDivider(color = glass.subtleDivider)
            SettingSwitchRow("একাদশী ব্রত", np.ekadashiReminder) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(ekadashiReminder = v) }
            }
            SettingSwitchRow(
              label = "একাদশীর আগের সন্ধ্যা প্রস্তুতি (রাত ৮:০০)",
              checked = np.ekadashiEveReminder,
              modifier = Modifier.testTag("switch_ekadashi_eve"),
            ) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(ekadashiEveReminder = v) }
            }
            SettingSwitchRow("একাদশী পারণ সময়", np.paranaReminder) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(paranaReminder = v) }
            }
            SettingSwitchRow("পূর্ণিমা ও অমাবস্যা", np.purnimaAmavasyaReminder) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(purnimaAmavasyaReminder = v) }
            }
            SettingSwitchRow("প্রধান পূজা ও উৎসব", np.majorFestivalReminder) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(majorFestivalReminder = v) }
            }
            SettingSwitchRow("সরকারি ছুটি", np.holidayReminder) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(holidayReminder = v) }
            }
            SettingSwitchRow("দৈনিক সকালের পঞ্জিকা", np.dailyPanchangMorning) { v ->
              performHaptic(PonjikaHapticStyle.TICK)
              onUpdateNotifications { it.copy(dailyPanchangMorning = v) }
            }
            HorizontalDivider(color = glass.subtleDivider)
            Column(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                "অনুস্মারক সময়: ${String.format("%02d:%02d", np.reminderHour, np.reminderMinute).toBengaliDigits()}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                TimeStepperPill(
                  label = "ঘণ্টা",
                  value = String.format("%02d", np.reminderHour).toBengaliDigits(),
                  onMinus = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    val newHour = if (np.reminderHour > 4) np.reminderHour - 1 else 21
                    onUpdateNotifications { it.copy(reminderHour = newHour) }
                  },
                  onPlus = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    val newHour = if (np.reminderHour < 21) np.reminderHour + 1 else 4
                    onUpdateNotifications { it.copy(reminderHour = newHour) }
                  },
                  modifier = Modifier.weight(1f),
                )
                TimeStepperPill(
                  label = "মিনিট",
                  value = String.format("%02d", np.reminderMinute).toBengaliDigits(),
                  onMinus = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    val newMin = (np.reminderMinute + 45) % 60
                    onUpdateNotifications { it.copy(reminderMinute = newMin) }
                  },
                  onPlus = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    val newMin = (np.reminderMinute + 15) % 60
                    onUpdateNotifications { it.copy(reminderMinute = newMin) }
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }

    // 5. Motion, Performance & Haptics
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(titleBn = "অ্যানিমেশন ও হ্যাপটিক ফিডব্যাক", icon = Icons.Outlined.DarkMode)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AnimationQuality.entries.forEach { q ->
              FilterChip(
                selected = settings.animationQuality == q,
                onClick = {
                  performHaptic(PonjikaHapticStyle.TICK)
                  onUpdateAnimationQuality(q)
                },
                label = { Text(q.shortLabelBn, maxLines = 1) },
                colors = ponjikaFilterChipColors(),
              )
            }
          }
          SettingSwitchRow("কম্পন (Haptic Feedback)", settings.hapticsEnabled) { checked ->
            if (checked) {
              performReliableHaptic(view, context, PonjikaHapticStyle.CONFIRM)
            }
            onUpdateHaptics(checked)
          }
          SettingSwitchRow("স্বল্প গতি অ্যাক্সেসিবিলিটি (Reduced Motion)", settings.reducedMotion) { checked ->
            performHaptic(PonjikaHapticStyle.TICK)
            onUpdateReducedMotion(checked)
          }
        }
      }
    }

    // 6. Backup & Restore
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            titleBn = "অফলাইন ব্যাকআপ ও পুনরুদ্ধার",
            subtitleBn = "রিমাইন্ডার, নোট ও সেটিংস JSON ফাইলে সংরক্ষণ করুন",
            icon = Icons.Outlined.Backup,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { exportLauncher.launch("ponjika_backup.json") },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("export_backup_button"),
            ) {
              Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("রপ্তানি", maxLines = 1)
            }
            Button(
              onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain")) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("restore_backup_button"),
            ) {
              Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("পুনরুদ্ধার", maxLines = 1)
            }
          }
          backupFeedback?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }

    // 7. Methodology, Privacy & App Info
    item {
      FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(titleBn = "পঞ্জিকা তত্ত্ব, গোপনীয়তা ও অ্যাপ তথ্য", icon = Icons.Outlined.Info)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = { showMethodologyDialog = true },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
            ) {
              Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("গণনা পদ্ধতি", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
              onClick = { showPrivacyDialog = true },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
            ) {
              Icon(Icons.Outlined.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("গোপনীয়তা", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
          OutlinedButton(
            onClick = {
              performHaptic(PonjikaHapticStyle.CLICK)
              onReplayTutorial()
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("অ্যাপ টিউটোরিয়াল ও ব্যবহারবিধি পুনরায় দেখুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }

    // Developer Attribution Card
    item {
      FrostedGlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("developer_attribution_card"),
        onClick = {
          val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/CodeByArnob"))
          runCatching { context.startActivity(intent) }
        },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(0.75.dp, glass.tileBorder),
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.Code,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              GlassPillBadge(text = "বিজ্ঞাপনমুক্ত · অফলাইন পঞ্জিকা")
              Text("Created by Arnobrazz", style = MaterialTheme.typography.titleMedium)
              Text(
                "github.com/CodeByArnob",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "GitHub খুলুন", tint = MaterialTheme.colorScheme.primary)
        }
      }
    }

    item { Spacer(Modifier.height(14.dp)) }
  }

  // Manual Location Picker Dialog with Search
  if (showLocationPicker) {
    var locQuery by remember { mutableStateOf("") }
    val filteredLocations = remember(locQuery) {
      val q = locQuery.trim()
      if (q.isEmpty()) PresetLocations.ALL
      else PresetLocations.ALL.filter {
        it.nameBn.contains(q, ignoreCase = true) || it.nameEn.contains(q, ignoreCase = true)
      }
    }
    AlertDialog(
      onDismissRequest = { showLocationPicker = false },
      containerColor = glass.solidModalSurface,
      title = { Text("বাংলাদেশ ও বিশ্বের শহর নির্বাচন", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = locQuery,
            onValueChange = { locQuery = it },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            placeholder = { Text("শহর খুঁজুন...") },
            modifier = Modifier.fillMaxWidth(),
          )
          LazyColumn(modifier = Modifier.height(300.dp)) {
            items(filteredLocations, key = { it.id }) { loc ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    onSelectManualLocation(loc)
                    showLocationPicker = false
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(
                  selected = settings.selectedLocation.id == loc.id,
                  onClick = {
                    onSelectManualLocation(loc)
                    showLocationPicker = false
                  },
                  colors = ponjikaRadioColors(),
                )
                Column {
                  Text("${loc.nameBn} (${loc.nameEn})", style = MaterialTheme.typography.bodyMedium)
                  Text(
                    "${loc.timeZoneId} · ${String.format("%.2f", loc.latitude)}, ${String.format("%.2f", loc.longitude)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showLocationPicker = false }) { Text("বন্ধ") } },
    )
  }

  if (showMethodologyDialog) {
    AlertDialog(
      onDismissRequest = { showMethodologyDialog = false },
      containerColor = glass.solidModalSurface,
      title = { Text("জ্যোতির্বিজ্ঞান ও পঞ্জিকা গণনা পদ্ধতি", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          "১. বাংলা বর্ষপঞ্জি: সরকারি বাংলা একাডেমি (২০১৯ সংশোধিত) বর্ষপঞ্জি এবং প্রথাগত সনাতন সূর্যসংক্রান্তি (দৃক্‌/সূর্যসিদ্ধান্ত) বর্ষপঞ্জি সম্পূর্ণ পৃথকভাবে গণনা করা হয়।\n\n" +
            "২. পঞ্জিকা অ্যালগরিদম: Jean Meeus-এর সংক্ষিপ্ত VSOP87 সৌর ও ELP-2000/82 চান্দ্র এফেমেরিস + ΔT সংশোধন + নির্বাচিত অয়নাংশ (ডিফল্ট লাহিড়ী চিত্রপক্ষ)।\n\n" +
            "৩. নির্ভুলতার সীমা: পূর্ণ JPL DE440 সারণির তুলনায় তিথি/নক্ষত্র সমাপ্তিতে সাধারণত ±১ থেকে ৩ মিনিটের প্রাকৃতিক ব্যবধান থাকতে পারে; ঐতিহ্যগত ব্রত ও পারণ আচারের ক্ষেত্রে উদয়া-তিথি ও বৈষ্ণব/স্মার্ত ভেদ-নিয়ম অনুসৃত হয়েছে।",
          style = MaterialTheme.typography.bodySmall,
        )
      },
      confirmButton = { TextButton(onClick = { showMethodologyDialog = false }) { Text("বুঝেছি") } },
    )
  }

  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      containerColor = glass.solidModalSurface,
      title = { Text("শূন্য-বিজ্ঞাপন ও গোপনীয়তা নীতি", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          "• পঞ্জিকায় কোনো বিজ্ঞাপন (Ads), ট্র্যাকার, বিশ্লেষণ এসডিকে বা বাধ্যতামূলক অ্যাকাউন্ট লগইন নেই।\n" +
            "• আপনার সকল নোট, রিমাইন্ডার ও সেটিংস শুধুমাত্র আপনার ডিভাইসের স্থানীয় SQLite/DataStore-এ থাকে।\n" +
            "• শুধুমাত্র আপনি চাইলে Open-Meteo থেকে আপনার শহরের আবহাওয়ার পূর্বাভাস আনা হয়।",
          style = MaterialTheme.typography.bodySmall,
        )
      },
      confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("ঠিক আছে") } },
    )
  }
}

@Composable
private fun TimeStepperPill(
  label: String,
  value: String,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  GlassInnerCard(
    modifier = modifier,
    cornerRadius = 12.dp,
    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(onClick = onMinus, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Outlined.Remove, contentDescription = "$label কমান", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      }
      IconButton(onClick = onPlus, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Outlined.Add, contentDescription = "$label বাড়ান", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
      }
    }
  }
}

@Composable
private fun ponjikaFilterChipColors() = FilterChipDefaults.filterChipColors(
  containerColor = MaterialTheme.colorScheme.surfaceVariant,
  labelColor = MaterialTheme.colorScheme.onSurface,
  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
  selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
)

@Composable
private fun ponjikaRadioColors() = RadioButtonDefaults.colors(
  selectedColor = MaterialTheme.colorScheme.primary,
  unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
private fun SettingSwitchRow(
  label: String,
  checked: Boolean,
  modifier: Modifier = Modifier,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        uncheckedBorderColor = MaterialTheme.colorScheme.outline,
      ),
    )
  }
}

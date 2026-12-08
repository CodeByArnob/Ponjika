package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.location.GpsFetchError
import com.example.data.location.LocationHelper
import com.example.domain.data.BangladeshHolidayDatabase
import com.example.domain.data.FestivalDatabase
import com.example.domain.model.CalendarConvention
import com.example.domain.model.FestivalObservance
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.WeatherUiState
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.formatBengaliTimeRange
import com.example.domain.model.toBengaliDigits
import com.example.domain.model.toBengaliName
import com.example.domain.panchang.PanchangEngine
import com.example.domain.panchang.PanchangShareFormatter
import com.example.ui.DashboardUiState
import com.example.ui.components.CalmMotionEase
import com.example.ui.components.CelestialArcCard
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.LunarPhaseOrb
import com.example.ui.components.MiniPanchangTile
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.SectionHeader
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.season.SeasonalBackdropContainer
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

@Composable
fun DashboardScreen(
  dashboardState: DashboardUiState,
  weatherState: WeatherUiState,
  settings: PonjikaSettings,
  onOpenPanchangDetail: (LocalDate) -> Unit,
  onRefreshWeather: () -> Unit,
  onApplyGpsLocation: (Location) -> Unit = {},
  onOpenLocationSettings: () -> Unit,
  onRemindEkadashi: (LocalDate, String, String) -> Unit,
  onSelectFestival: (FestivalObservance) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val context = LocalContext.current

  var isFetchingGps by remember { mutableStateOf(false) }
  var gpsErrorMessage by remember { mutableStateOf<String?>(null) }
  var gpsErrorType by remember { mutableStateOf<GpsFetchError?>(null) }

  fun fetchCurrentGpsLocation() {
    isFetchingGps = true
    gpsErrorMessage = null
    gpsErrorType = null
    LocationHelper.fetchBestCoarseLocationWithStatus(
      context = context,
      onSuccess = { loc ->
        isFetchingGps = false
        gpsErrorMessage = null
        gpsErrorType = null
        performHaptic(PonjikaHapticStyle.CONFIRM)
        onApplyGpsLocation(loc)
      },
      onFailure = { errorKind, err ->
        isFetchingGps = false
        gpsErrorType = errorKind
        gpsErrorMessage = err
      },
    )
  }

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      fetchCurrentGpsLocation()
    } else {
      isFetchingGps = false
      gpsErrorType = GpsFetchError.PERMISSION_REQUIRED
      gpsErrorMessage = "সঠিক স্থানের আবহাওয়া ও পঞ্জিকার জন্য লোকেশন অনুমতি প্রয়োজন (বা শহর তালিকা থেকে বেছে নিন)।"
    }
  }

  fun onGpsButtonClick() {
    if (isFetchingGps) return
    performHaptic(PonjikaHapticStyle.CLICK)
    gpsErrorMessage = null
    gpsErrorType = null
    if (LocationHelper.hasCoarseLocationPermission(context)) {
      fetchCurrentGpsLocation()
    } else {
      locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }
  }

  var selectedDayOffset by remember { mutableIntStateOf(0) }

  val zone = remember(settings.selectedLocation.timeZoneId) {
    runCatching { ZoneId.of(settings.selectedLocation.timeZoneId) }.getOrElse { ZoneId.of("Asia/Dhaka") }
  }

  val displayedDay = remember(
    selectedDayOffset,
    dashboardState.todayPanchang,
    settings.selectedLocation,
    settings.ayanamshaMode,
    settings.ekadashiSchool
  ) {
    if (selectedDayOffset == 0 && dashboardState.todayPanchang != null) {
      dashboardState.todayPanchang
    } else {
      val baseDate = dashboardState.todayPanchang?.gregorianDate ?: LocalDate.now(zone)
      val targetDate = baseDate.plusDays(selectedDayOffset.toLong())
      PanchangEngine.calculateDay(
        targetDate,
        settings.selectedLocation,
        settings.ayanamshaMode,
        settings.ekadashiSchool
      )
    }
  }

  val day = displayedDay
  val activeBengali = if (settings.calendarConvention == CalendarConvention.TRADITIONAL_SOLAR) {
    day.bengaliSolarDate
  } else {
    day.bengaliCivilDate
  }
  val nowLocal = if (selectedDayOffset == 0) {
    ZonedDateTime.now(zone)
  } else {
    ZonedDateTime.of(day.gregorianDate, LocalTime.NOON, zone)
  }

  val todayHolidays = remember(day.gregorianDate) {
    BangladeshHolidayDatabase.holidaysForDate(day.gregorianDate)
  }
  val todayFestivals = remember(day.gregorianDate) {
    FestivalDatabase.festivalsForDate(day.gregorianDate)
  }
  val ekadashi = day.ekadashiObservance
  val isEkadashi = ekadashi != null && ekadashi.isFastingDay
  val isParana = ekadashi != null && ekadashi.isParanaDay
  val isPurnima = day.tithi.number == 15
  val isAmavasya = day.tithi.number == 30
  val isSankranti = day.isSankranti
  val hasAuspiciousHighlight = isEkadashi || isParana || isPurnima || isAmavasya || isSankranti || todayHolidays.isNotEmpty() || todayFestivals.isNotEmpty()

  val dockInset = LocalLiquidDockInset.current

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("dashboard_list"),
    contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp + dockInset),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 0. Calm Quick Day Switcher Bar (গতকাল · আজ · আগামীকাল · পরশু)
    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 18.dp,
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.TICK)
                selectedDayOffset--
              },
              modifier = Modifier.size(42.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "পূর্ববর্তী দিন",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }

            Row(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf(
                -1 to "গতকাল",
                0 to "আজ",
                1 to "আগামীকাল",
                2 to "পরশু",
              ).forEach { (offset, label) ->
                val isSelected = selectedDayOffset == offset
                val itemWeight = when (offset) {
                  0 -> 0.78f
                  2 -> 0.85f
                  1 -> 1.18f
                  else -> 1.0f
                }
                val pillColor by animateColorAsState(
                  targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                  animationSpec = tween(180, easing = CalmMotionEase),
                  label = "quick_day_bg_$offset",
                )
                val labelColor by animateColorAsState(
                  targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                  animationSpec = tween(180, easing = CalmMotionEase),
                  label = "quick_day_fg_$offset",
                )
                Surface(
                  modifier = Modifier
                    .weight(itemWeight)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      performHaptic(PonjikaHapticStyle.TICK)
                      selectedDayOffset = offset
                    },
                  shape = RoundedCornerShape(12.dp),
                  color = pillColor,
                ) {
                  Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }

            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.TICK)
                selectedDayOffset++
              },
              modifier = Modifier.size(42.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "পরবর্তী দিন",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        if (selectedDayOffset != 0) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                performHaptic(PonjikaHapticStyle.CONFIRM)
                selectedDayOffset = 0
              },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.55f else 0.75f),
            border = BorderStroke(0.85.dp, glass.tileBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Event,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "প্রদর্শিত: ${day.gregorianDate.dayOfMonth.toBengaliDigits()} ${day.gregorianDate.month.toBengaliName()}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Today,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = "আজকে ফিরুন",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }

    // 1. Seasonal Liquid Glass Hero Card
    item {
      val heroShape = RoundedCornerShape(24.dp)
      val heroBorder = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
          colorStops = arrayOf(
            0.0f to glass.liquidRimCatchlight,
            0.45f to glass.liquidRimMid,
            1.0f to glass.liquidRimBounce,
          ),
          start = Offset.Zero,
          end = Offset(950f, 950f),
        ),
      )
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .drawWithContent {
            drawContent()
            drawLine(
              brush = Brush.horizontalGradient(
                listOf(Color.Transparent, glass.innerSheenTop, Color.Transparent),
              ),
              start = Offset(20.dp.toPx(), 1.dp.toPx()),
              end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
              strokeWidth = 1.3.dp.toPx(),
            )
          },
        shape = heroShape,
        border = heroBorder,
        color = glass.liquidBaseTint,
      ) {
        SeasonalBackdropContainer(
          season = activeBengali.season,
          animationQuality = settings.animationQuality,
          reducedMotion = settings.reducedMotion,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GlassPillBadge(
                text = "${activeBengali.season.nameBn} ঋতু",
                icon = Icons.Outlined.Spa,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.78f else 0.90f),
                contentColor = MaterialTheme.colorScheme.primary,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                GlassPillBadge(
                  text = settings.selectedLocation.nameBn,
                  icon = if (settings.selectedLocation.isGps) Icons.Outlined.GpsFixed else Icons.Outlined.LocationOn,
                  containerColor = glass.solidModalSurface.copy(alpha = 0.92f),
                  contentColor = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier
                    .widthIn(max = 150.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable {
                      performHaptic(PonjikaHapticStyle.CLICK)
                      onOpenLocationSettings()
                    }
                    .testTag("dashboard_location_badge"),
                )
                FilledTonalIconButton(
                  onClick = { onGpsButtonClick() },
                  enabled = !isFetchingGps,
                  modifier = Modifier
                    .size(40.dp)
                    .testTag("hero_gps_button"),
                ) {
                  if (isFetchingGps) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(18.dp),
                      strokeWidth = 2.dp,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Outlined.GpsFixed,
                      contentDescription = "বর্তমান জিপিএস অবস্থান",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            Text(
              text = activeBengali.season.subtitleBn,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.primary,
            )

            if (gpsErrorMessage != null && gpsErrorType == GpsFetchError.LOCATION_SERVICES_DISABLED) {
              GpsActionBanner(
                messageBn = gpsErrorMessage!!,
                actionLabelBn = "আবার চেষ্টা",
                onActionClick = { onGpsButtonClick() },
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "${activeBengali.dayBn} ${activeBengali.monthNameBn}",
                  style = MaterialTheme.typography.displayLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${activeBengali.yearBn} বঙ্গাব্দ · ${activeBengali.weekdayBn}",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${day.gregorianDate.dayOfMonth.toBengaliDigits()} ${day.gregorianDate.month.toBengaliName()} ${day.gregorianDate.year.toBengaliDigits()} · সনাতন ${day.bengaliSolarDate.formattedShortBn()}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.width(12.dp))
              LunarPhaseOrb(
                tithiNumber = day.tithi.number,
                illuminationPercent = day.sunMoon.lunarIlluminationPercent,
                modifier = Modifier.size(64.dp),
              )
            }

            // Editorial Crisp Tithi & Nakshatra Inset Bar
            GlassInnerCard(
              modifier = Modifier.fillMaxWidth(),
              cornerRadius = 15.dp,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(IntrinsicSize.Max),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = "তিথি · ${day.tithi.paksha.nameBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = day.tithi.nameBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Box(
                  modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .width(0.75.dp)
                    .fillMaxHeight()
                    .background(glass.subtleDivider),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.End,
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = "নক্ষত্র · চান্দ্র ${day.lunarMasaBn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = day.nakshatra.nameBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }

    // 1.5 Auspicious Highlight Banner
    if (hasAuspiciousHighlight) {
      item {
        val bannerTitle: String
        val bannerSubtitle: String
        val bannerIcon: ImageVector
        val isAuspicious: Boolean

        if (isEkadashi) {
          bannerTitle = "আজ পবিত্র ${ekadashi?.ekadashiNameBn} একাদশী ব্রত"
          bannerSubtitle = ekadashi?.significanceBn?.take(68) ?: "উপবাস ও শ্রীহরির পূজা শ্রবণ-কীর্তনের পুণ্যতিথি"
          bannerIcon = Icons.Outlined.Star
          isAuspicious = true
        } else if (isParana) {
          val pStart = ekadashi?.paranaStart?.formatBengaliTime() ?: ""
          val pEnd = ekadashi?.paranaEnd?.formatBengaliTime() ?: ""
          bannerTitle = "আজ ${ekadashi?.ekadashiNameBn} দ্বাদশী পারণ"
          bannerSubtitle = if (pStart.isNotBlank() && pEnd.isNotBlank()) "পারণের সময়সূচি: $pStart – $pEnd" else "সূর্যোদয়ের পর শাস্ত্রীয় বিধিমতে উপবাস ভঙ্গ করুন"
          bannerIcon = Icons.Outlined.Spa
          isAuspicious = true
        } else if (isPurnima) {
          bannerTitle = "আজ শ্রী শ্রী পূর্ণিমা তিথি"
          bannerSubtitle = "পুণ্যস্নান, সত্যনারায়ণ পূজা ও শুভ মাঙ্গলিক অনুষ্ঠানে প্রশস্ত দিন"
          bannerIcon = Icons.Outlined.BrightnessMedium
          isAuspicious = true
        } else if (isAmavasya) {
          bannerTitle = "আজ পবিত্র অমাবস্যা তিথি"
          bannerSubtitle = "পিতৃতর্পণ, শ্রাদ্ধ ও শাস্ত্রীয় শান্তির প্রশস্ত তিথি"
          bannerIcon = Icons.Outlined.BrightnessMedium
          isAuspicious = false
        } else if (isSankranti) {
          bannerTitle = "আজ ${day.sankrantiNameBn ?: "রবি সংক্রান্তি"}"
          bannerSubtitle = "সূর্যের নতুন রাশিতে সংক্রমণ ও সংক্রান্তি পুণ্যস্নান"
          bannerIcon = Icons.Outlined.Spa
          isAuspicious = true
        } else if (todayHolidays.isNotEmpty()) {
          val hol = todayHolidays.first()
          bannerTitle = "সরকারি ছুটি: ${hol.nameBn}"
          bannerSubtitle = hol.type.labelBn
          bannerIcon = Icons.Outlined.Celebration
          isAuspicious = true
        } else {
          val fest = todayFestivals.first()
          bannerTitle = "বিশেষ উৎসব: ${fest.nameBn}"
          bannerSubtitle = "${fest.category.labelBn} · ${fest.shortNoteBn}"
          bannerIcon = Icons.Outlined.Celebration
          isAuspicious = true
        }

        val accentTint = if (isAuspicious) MaterialTheme.colorScheme.primary else glass.goldAccent
        val badgeBg = if (isAuspicious) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          glass.goldContainer
        }

        FrostedGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 18.dp,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            if (todayFestivals.isNotEmpty()) {
              onSelectFestival(todayFestivals.first())
            } else {
              onOpenPanchangDetail(day.gregorianDate)
            }
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badgeBg)
                .border(0.75.dp, accentTint.copy(alpha = 0.28f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = bannerIcon,
                contentDescription = null,
                tint = accentTint,
                modifier = Modifier.size(20.dp),
              )
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = bannerTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = bannerSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
              contentDescription = "বিস্তারিত",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }

    // 2. Animated Celestial Sun & Moon Arc
    item {
      CelestialArcCard(
        sunMoon = day.sunMoon,
        currentLocalTime = nowLocal,
        locationNameBn = settings.selectedLocation.nameBn,
        animationQuality = settings.animationQuality,
        reducedMotion = settings.reducedMotion,
      )
    }

    // 3. Today's Panchang Quick Card
    item {
      FrostedGlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dashboard_panchang_card"),
        onClick = {
          performHaptic(PonjikaHapticStyle.CLICK)
          onOpenPanchangDetail(day.gregorianDate)
        },
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            titleBn = "আজকের পঞ্জিকা ও মুহূর্ত",
            subtitleBn = "চন্দ্ররাশি: ${day.moonRashi.nameBn} · বিস্তারিত দেখতে ট্যাপ করুন",
            icon = Icons.AutoMirrored.Outlined.EventNote,
            trailing = {
              IconButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  val summary = PanchangShareFormatter.formatSummary(
                    day = day,
                    location = settings.selectedLocation,
                    convention = settings.calendarConvention,
                  )
                  val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "পঞ্জিকা — আজকের দিনপঞ্জি")
                    putExtra(Intent.EXTRA_TEXT, summary)
                  }
                  runCatching { context.startActivity(Intent.createChooser(intent, "আজকের পঞ্জিকা শেয়ার করুন")) }
                },
                modifier = Modifier
                  .size(44.dp)
                  .testTag("dashboard_share_panchang_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = "আজকের পঞ্জিকা শেয়ার করুন",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
              }
            },
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MiniPanchangTile(
              label = "তিথি সমাপ্তি",
              value = "${day.tithi.nameBn}\nশেষ: ${day.tithi.endTime.formatBengaliTime()}",
              accentColor = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            )
            MiniPanchangTile(
              label = "যোগ ও করণ",
              value = "${day.yoga.nameBn}\n${day.karana.nameBn}",
              accentColor = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MiniPanchangTile(
              label = "অমৃতযোগ (শুভ)",
              value = formatBengaliTimeRange(day.amritaYoga.start, day.amritaYoga.end),
              accentColor = glass.auspiciousTint,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            )
            MiniPanchangTile(
              label = "রাহুকাল (বর্জনীয়)",
              value = formatBengaliTimeRange(day.rahuKaal.start, day.rahuKaal.end),
              accentColor = glass.inauspiciousTint,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            )
          }
        }
      }
    }

    // 4. Next Ekadashi Countdown Card
    dashboardState.nextEkadashi?.let { (ekDate, ekObs) ->
      item {
        val daysUntil = ChronoUnit.DAYS.between(day.gregorianDate, ekDate).toInt()
        val countdownText = when {
          daysUntil <= 0 -> "আজই পবিত্র একাদশী"
          daysUntil == 1 -> "আগামীকাল একাদশী"
          else -> "${daysUntil.toBengaliDigits()} দিন বাকি"
        }
        FrostedGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_ekadashi_card"),
          onClick = {
            performHaptic(PonjikaHapticStyle.CLICK)
            onOpenPanchangDetail(ekDate)
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              GlassPillBadge(
                text = "পরবর্তী একাদশী · $countdownText",
                icon = Icons.Outlined.EventAvailable,
                containerColor = glass.goldContainer,
                contentColor = glass.goldAccent,
              )
              Text(ekObs.ekadashiNameBn, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${ekDate.dayOfMonth.toBengaliDigits()} ${ekDate.month.toBengaliName()} · ${ekObs.paksha.nameBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (ekObs.paranaStart != null && ekObs.paranaEnd != null) {
                Text(
                  text = "পারণ: ${formatBengaliTimeRange(ekObs.paranaStart, ekObs.paranaEnd)}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            FilledTonalIconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.CONFIRM)
                onRemindEkadashi(ekDate, ekObs.ekadashiNameBn, ekObs.significanceBn)
              },
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = "একাদশী রিমাইন্ডার",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }

    // 5. Real-Time GPS & Open-Meteo Weather Card
    item {
      FrostedGlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dashboard_weather_card"),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.72f else 0.85f))
                    .border(0.75.dp, glass.tileBorder, RoundedCornerShape(10.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.WbCloudy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                  text = "আবহাওয়া · ${settings.selectedLocation.nameBn}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                FilledTonalButton(
                  onClick = { onGpsButtonClick() },
                  enabled = !isFetchingGps,
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("dashboard_gps_button"),
                ) {
                  if (isFetchingGps) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(15.dp),
                      strokeWidth = 2.dp,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Outlined.GpsFixed,
                      contentDescription = "জিপিএস অবস্থান",
                      modifier = Modifier.size(15.dp),
                    )
                  }
                  Spacer(Modifier.width(4.dp))
                  Text(
                    if (isFetchingGps) "খুঁজছে..." else "জিপিএস",
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
                IconButton(
                  onClick = {
                    performHaptic(PonjikaHapticStyle.CLICK)
                    onRefreshWeather()
                  },
                  modifier = Modifier
                    .size(44.dp)
                    .testTag("dashboard_weather_refresh"),
                ) {
                  Icon(
                    Icons.Outlined.Refresh,
                    contentDescription = "আবহাওয়া রিফ্রেশ",
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }

            Text(
              text = if (settings.selectedLocation.isGps) {
                "বর্তমান জিপিএস অবস্থান · লাইভ পূর্বাভাস"
              } else {
                "হাতে নির্বাচিত শহর · স্থানীয় আবহাওয়া পূর্বাভাস"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (isFetchingGps) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Spacer(Modifier.width(10.dp))
              Text(
                "আপনার বর্তমান জিপিএস অবস্থান নির্ণয় করা হচ্ছে...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          gpsErrorMessage?.let { errMsg ->
            GpsActionBanner(
              messageBn = errMsg,
              actionLabelBn = if (gpsErrorType == GpsFetchError.PERMISSION_REQUIRED) "অনুমতি দিন" else "আবার চেষ্টা",
              onActionClick = { onGpsButtonClick() },
            )
          }

          when (weatherState) {
            is WeatherUiState.Loading -> {
              Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("আবহাওয়ার নির্ভুল তথ্য হালনাগাদ হচ্ছে...", style = MaterialTheme.typography.bodySmall)
              }
            }
            is WeatherUiState.Ready -> {
              val w = weatherState.snapshot
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${w.temperatureC.toInt().toBengaliDigits()}° সে.",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "${w.conditionLabelBn()} · অনুভূত ${w.apparentTempC.toInt().toBengaliDigits()}° সে.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Column(
                  horizontalAlignment = Alignment.End,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  if (settings.selectedLocation.isGps) {
                    GlassPillBadge(
                      text = "জিপিএস সক্রিয়",
                      icon = Icons.Outlined.GpsFixed,
                      containerColor = MaterialTheme.colorScheme.primaryContainer,
                      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                  if (weatherState.isOffline || w.isFromCache) {
                    GlassPillBadge(
                      text = "অফলাইন ক্যাশ",
                      icon = Icons.Outlined.CloudOff,
                      containerColor = MaterialTheme.colorScheme.surfaceVariant,
                      contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }

              val todayForecast = w.dailyForecast.firstOrNull()
              val tempRangeValue = if (todayForecast != null) {
                "${todayForecast.tempMaxC.toInt().toBengaliDigits()}° / ${todayForecast.tempMinC.toInt().toBengaliDigits()}° সে."
              } else {
                "${w.temperatureC.toInt().toBengaliDigits()}° সে."
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                WeatherMetricTile(
                  label = "তাপমাত্রা",
                  value = tempRangeValue,
                  subtitle = "সর্বোচ্চ / সর্বনিম্ন বিস্তার",
                  icon = Icons.Outlined.Thermostat,
                  accentColor = glass.goldAccent,
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_metric_temperature"),
                )
                WeatherMetricTile(
                  label = "বৃষ্টির সম্ভাবনা",
                  value = "${w.rainProbabilityPercent.toBengaliDigits()}%",
                  subtitle = rainChanceHintBn(w.rainProbabilityPercent),
                  icon = Icons.Outlined.WaterDrop,
                  accentColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_metric_rain"),
                )
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                WeatherMetricTile(
                  label = "আর্দ্রতা",
                  value = "${w.humidityPercent.toBengaliDigits()}%",
                  subtitle = humidityHintBn(w.humidityPercent),
                  icon = Icons.Outlined.Water,
                  accentColor = glass.auspiciousTint,
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_metric_humidity"),
                )
                WeatherMetricTile(
                  label = "বাতাসের গতি",
                  value = "${w.windSpeedKmh.toInt().toBengaliDigits()} কিমি/ঘ",
                  subtitle = windSpeedHintBn(w.windSpeedKmh),
                  icon = Icons.Outlined.Air,
                  accentColor = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("weather_metric_wind"),
                )
              }

              if (w.dailyForecast.isNotEmpty()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  w.dailyForecast.take(3).forEach { f ->
                    GlassInnerCard(
                      modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                      cornerRadius = 14.dp,
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                      ) {
                        Text(
                          text = formatForecastDateBn(f.dateIso),
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1,
                        )
                        Text(
                          text = "${f.tempMaxC.toInt().toBengaliDigits()}° / ${f.tempMinC.toInt().toBengaliDigits()}°",
                          style = MaterialTheme.typography.labelLarge,
                          fontWeight = FontWeight.SemiBold,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = "বৃষ্টি ${f.rainProbabilityPercent.toBengaliDigits()}%",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                  }
                }
              }
            }
            is WeatherUiState.OfflineNoCache -> {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Outlined.CloudOff,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = weatherState.messageBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    // 6. Upcoming Hindu Festivals Carousel
    if (dashboardState.upcomingFestivals.isNotEmpty()) {
      item {
        SectionHeader(
          titleBn = "আসন্ন সনাতন উৎসব ও ব্রত",
          subtitleBn = "বিস্তারিত জানতে উৎসব কার্ডে ট্যাপ করুন",
          icon = Icons.Outlined.Celebration,
        )
      }
      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(end = 8.dp),
        ) {
          items(dashboardState.upcomingFestivals, key = { it.id }) { fest ->
            val daysLeft = ChronoUnit.DAYS.between(day.gregorianDate, fest.date).toInt()
            FrostedGlassCard(
              modifier = Modifier
                .width(236.dp)
                .testTag("upcoming_fest_${fest.id}"),
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                onSelectFestival(fest)
              },
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassPillBadge(
                  text = if (daysLeft <= 0) "আজ" else "${daysLeft.toBengaliDigits()} দিন পর",
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = fest.nameBn,
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${fest.date.dayOfMonth.toBengaliDigits()} ${fest.date.month.toBengaliName()} ${fest.date.year.toBengaliDigits()}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = fest.shortNoteBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

private fun formatForecastDateBn(dateIso: String): String =
  runCatching {
    val d = LocalDate.parse(dateIso)
    "${d.dayOfMonth.toBengaliDigits()} ${d.month.toBengaliName()}"
  }.getOrElse { dateIso.takeLast(5).toBengaliDigits() }

@Composable
private fun WeatherMetricTile(
  label: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  GlassInnerCard(
    modifier = modifier,
    cornerRadius = 15.dp,
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = accentColor.copy(alpha = if (glass.isDark) 0.18f else 0.12f),
          modifier = Modifier.size(25.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = label,
              tint = accentColor,
              modifier = Modifier.size(15.dp),
            )
          }
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private fun rainChanceHintBn(percent: Int): String = when {
  percent >= 70 -> "ভারী বৃষ্টির সম্ভাবনা"
  percent >= 40 -> "হালকা থেকে মাঝারি বৃষ্টি"
  percent >= 15 -> "আংশিক মেঘলা / সামান্য"
  else -> "প্রায় শুষ্ক আবহাওয়া"
}

private fun humidityHintBn(percent: Int): String = when {
  percent >= 80 -> "অধিক আর্দ্র ও ভ্যাপসা"
  percent >= 55 -> "স্বাভাবিক আরামদায়ক"
  else -> "শুষ্ক ও স্বস্তিদায়ক"
}

private fun windSpeedHintBn(kmh: Double): String = when {
  kmh >= 30.0 -> "দমকা ঝোড়ো হাওয়া"
  kmh >= 15.0 -> "মাঝারি মৃদু বাতাস"
  else -> "শান্ত স্নিগ্ধ সমীরণ"
}

@Composable
private fun GpsActionBanner(
  messageBn: String,
  actionLabelBn: String?,
  onActionClick: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.40f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = messageBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.weight(1f),
      )
      if (actionLabelBn != null) {
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = onActionClick) {
          Text(
            actionLabelBn,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

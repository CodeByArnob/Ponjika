package com.example

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.AnimationQuality
import com.example.domain.model.FestivalObservance
import com.example.domain.model.ThemePreference
import com.example.ui.PonjikaViewModel
import com.example.ui.components.CalmMotionEase
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.PanchangDetailSheet
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.PonjikaOnboardingDialog
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.screens.BengaliCalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GregorianCalendarScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UtilitiesScreen
import com.example.ui.theme.LocalPonjikaGlass
import com.example.ui.theme.PageBgLightBottom
import com.example.ui.theme.PageBgLightMid
import com.example.ui.theme.PageBgLightTop
import com.example.ui.theme.PonjikaTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PonjikaTab(
  val route: String,
  val labelBn: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  DASHBOARD("dashboard", "এক নজরে", Icons.Filled.Home, Icons.Outlined.Home),
  BENGALI("bengali", "বাংলা", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
  GREGORIAN("gregorian", "ইংরেজী", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote),
  UTILITIES("utilities", "বিবিধ", Icons.Filled.Apps, Icons.Outlined.Apps),
  SETTINGS("settings", "সেটিংস", Icons.Filled.Settings, Icons.Outlined.Settings),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
      navigationBarStyle = SystemBarStyle.auto(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT,
      ),
    )
    setContent {
      PonjikaApp()
    }
  }
}

@Composable
fun PonjikaApp(viewModel: PonjikaViewModel = viewModel()) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
  val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
  val viewedBnMonth by viewModel.viewedBengaliMonth.collectAsStateWithLifecycle()
  val bnCells by viewModel.bengaliMonthCells.collectAsStateWithLifecycle()
  val bnLeading by viewModel.bengaliMonthLeadingBlanks.collectAsStateWithLifecycle()
  val spotlight by viewModel.spotlightFilter.collectAsStateWithLifecycle()
  val viewedEnMonth by viewModel.viewedGregorianMonth.collectAsStateWithLifecycle()
  val enCells by viewModel.gregorianMonthCells.collectAsStateWithLifecycle()
  val sheetDay by viewModel.sheetPanchangDay.collectAsStateWithLifecycle()
  val reminders by viewModel.reminders.collectAsStateWithLifecycle()
  val notes by viewModel.notes.collectAsStateWithLifecycle()
  val japaProgress by viewModel.japaProgress.collectAsStateWithLifecycle()
  val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: PonjikaTab.DASHBOARD.route
  val snackbarHostState = remember { SnackbarHostState() }
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val context = LocalContext.current
  var selectedFestivalFromDash by remember { mutableStateOf<FestivalObservance?>(null) }
  var showSplash by remember { mutableStateOf(true) }
  var showNotifRationaleDialog by remember { mutableStateOf(false) }
  var showOnboardingDialog by remember { mutableStateOf(false) }

  val systemDark = isSystemInDarkTheme()
  val isDark = when (settings.themePreference) {
    ThemePreference.SYSTEM -> systemDark
    ThemePreference.LIGHT -> false
    ThemePreference.DARK -> true
  }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = !isDark
        isAppearanceLightNavigationBars = !isDark
      }
    }
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    showNotifRationaleDialog = false
    if (granted) {
      viewModel.updateNotifications { it.copy(masterEnabled = true) }
      viewModel.showStatusMessage("বাংলাদেশ সময় অনুযায়ী নোটিফিকেশন সক্রিয় করা হয়েছে")
    }
  }

  fun navigateToTab(route: String) {
    if (currentRoute != route) {
      navController.navigate(route) {
        popUpTo(PonjikaTab.DASHBOARD.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  BackHandler(enabled = sheetDay != null) {
    viewModel.closePanchangSheet()
  }

  BackHandler(enabled = currentRoute != PonjikaTab.DASHBOARD.route && sheetDay == null) {
    navigateToTab(PonjikaTab.DASHBOARD.route)
  }

  LaunchedEffect(Unit) {
    delay(320)
    showSplash = false
    delay(220)
    if (!settings.hasSeenOnboarding) {
      showOnboardingDialog = true
    } else {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
          context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
          showNotifRationaleDialog = true
        } else if (settings.notifications.masterEnabled) {
          com.example.notifications.NotificationScheduler.rescheduleAll(context, settings)
        }
      } else if (settings.notifications.masterEnabled) {
        com.example.notifications.NotificationScheduler.rescheduleAll(context, settings)
      }
    }
  }

  LaunchedEffect(statusBanner) {
    statusBanner?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusBanner()
    }
  }

  PonjikaTheme(
    themePreference = settings.themePreference,
    bengaliFont = settings.bengaliFont,
    fontScale = settings.fontScale,
  ) {
    val glass = LocalPonjikaGlass.current

    if (showNotifRationaleDialog) {
      Dialog(
        onDismissRequest = { showNotifRationaleDialog = false },
        properties = DialogProperties(
          usePlatformDefaultWidth = false,
          dismissOnBackPress = true,
          dismissOnClickOutside = true,
        ),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = glass.solidModalSurface,
            border = BorderStroke(1.dp, glass.specularBorderTop),
            shadowElevation = 14.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    showNotifRationaleDialog = false
                  },
                  modifier = Modifier.size(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "বন্ধ করুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }

              Box(
                modifier = Modifier
                  .size(60.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer)
                  .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(30.dp),
                )
              }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "দৈনিক পঞ্জিকা ও ব্রত অনুস্মারক",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = "বাংলাদেশ সময় (BST, UTC+৬) অনুযায়ী সঠিক তিথি, পারণ ও শুভ মুহূর্তের সময়বার্তা।",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }

              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = glass.solidModalSecondary,
                border = BorderStroke(0.85.dp, glass.tileBorder),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  NotifBenefitItem(
                    icon = Icons.Outlined.Notifications,
                    textBn = "একাদশী ব্রত ও দ্বাদশী পারণের সঠিক সময়সূচি",
                  )
                  NotifBenefitItem(
                    icon = Icons.Outlined.BrightnessMedium,
                    textBn = "পূর্ণিমা, অমাবস্যা ও তিথি সমাপ্তির সময়বার্তা",
                  )
                  NotifBenefitItem(
                    icon = Icons.Outlined.Schedule,
                    textBn = "সকাল ও সন্ধ্যার নির্ধারিত পঞ্জিকা অ্যালার্ম",
                  )
                  NotifBenefitItem(
                    icon = Icons.Outlined.Shield,
                    textBn = "১০০% বিজ্ঞাপনমুক্ত, সম্পূর্ণ অফলাইন ও প্রাইভেট",
                  )
                }
              }

              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    performHaptic(PonjikaHapticStyle.CLICK)
                    showNotifRationaleDialog = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                      notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      viewModel.updateNotifications { it.copy(masterEnabled = true) }
                    }
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                  shape = RoundedCornerShape(14.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = glass.primaryButtonFill,
                    contentColor = glass.primaryButtonContent,
                  ),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = "বিজ্ঞপ্তি চালু করুন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                }

                TextButton(
                  onClick = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    showNotifRationaleDialog = false
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Text(
                    text = "পরে স্মরণ করান",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    if (showOnboardingDialog) {
      PonjikaOnboardingDialog(
        onDismiss = {
          showOnboardingDialog = false
          viewModel.setHasSeenOnboarding(true)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
              context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
              showNotifRationaleDialog = true
            }
          }
        },
        onComplete = {
          showOnboardingDialog = false
          viewModel.setHasSeenOnboarding(true)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
              context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
              showNotifRationaleDialog = true
            }
          }
        },
        hapticsEnabled = settings.hapticsEnabled,
      )
    }

    val animateBackdrop = !settings.reducedMotion && settings.animationQuality != AnimationQuality.MINIMAL
    val backdropDrift: Float = if (animateBackdrop) {
      val t = rememberInfiniteTransition(label = "liquid_backdrop")
      val v by t.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 22_000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
        label = "orb_phase",
      )
      v
    } else {
      0.4f
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background),
    ) {
      // Luminous Ambient Liquid Orbs refracting softly behind translucent glass cards
      Canvas(modifier = Modifier.fillMaxSize()) {
        val dx1 = cos(backdropDrift) * size.width * 0.05f
        val dy1 = sin(backdropDrift) * size.height * 0.03f
        val dx2 = sin(backdropDrift * 0.8f) * size.width * 0.06f
        val dy2 = cos(backdropDrift * 0.8f) * size.height * 0.04f

        if (glass.isDark) {
          drawRect(
            brush = Brush.verticalGradient(
              colors = listOf(Color(0xFF040D09), Color(0xFF071610), Color(0xFF030A07))
            )
          )
          // Primary Luminous Jade Aurora Orb (top-left)
          val c1 = Offset(size.width * 0.16f + dx1, size.height * 0.16f + dy1)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x523CE7A6), Color(0x1E25B886), Color.Transparent),
              center = c1,
              radius = size.maxDimension * 0.44f,
            ),
            radius = size.maxDimension * 0.44f,
            center = c1,
          )
          // Warm Chandan Gold Orb (mid-right behind celestial card)
          val c2 = Offset(size.width * 0.88f + dx2, size.height * 0.42f + dy2)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x3DF7C96C), Color(0x14D99B38), Color.Transparent),
              center = c2,
              radius = size.maxDimension * 0.38f,
            ),
            radius = size.maxDimension * 0.38f,
            center = c2,
          )
          // Deep Aqua Teal Orb (lower-left behind cards & floating dock)
          val c3 = Offset(size.width * 0.24f - dx2, size.height * 0.80f - dy1)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x402BC49C), Color.Transparent),
              center = c3,
              radius = size.maxDimension * 0.42f,
            ),
            radius = size.maxDimension * 0.42f,
            center = c3,
          )
        } else {
          drawRect(
            brush = Brush.verticalGradient(
              colorStops = arrayOf(
                0.0f to PageBgLightTop,
                0.55f to PageBgLightMid,
                1.0f to PageBgLightBottom,
              )
            )
          )
          // Serene Mint-Jade Liquid Orb (top-left)
          val l1 = Offset(size.width * 0.18f + dx1, size.height * 0.16f + dy1)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x5264DFA8), Color(0x1A64DFA8), Color.Transparent),
              center = l1,
              radius = size.maxDimension * 0.40f,
            ),
            radius = size.maxDimension * 0.40f,
            center = l1,
          )
          // Warm Sunlight Pearl Orb (mid-right)
          val l2 = Offset(size.width * 0.84f + dx2, size.height * 0.40f + dy2)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x52FFE094), Color(0x1AFFD573), Color.Transparent),
              center = l2,
              radius = size.maxDimension * 0.38f,
            ),
            radius = size.maxDimension * 0.38f,
            center = l2,
          )
          // Cool Seafoam Orb (bottom-center behind floating liquid glass dock)
          val l3 = Offset(size.width * 0.32f - dx2, size.height * 0.82f - dy1)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0x475CD6BA), Color.Transparent),
              center = l3,
              radius = size.maxDimension * 0.36f,
            ),
            radius = size.maxDimension * 0.36f,
            center = l3,
          )
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val dockInset = if (useNavRail) 0.dp else 92.dp

        CompositionLocalProvider(LocalLiquidDockInset provides dockInset) {
          Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
              SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (useNavRail) 8.dp else 94.dp),
              )
            },
            contentWindowInsets = WindowInsets.navigationBars,
          ) { innerPadding ->
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            ) {
              if (useNavRail) {
                NavigationRail(
                  containerColor = glass.navBarSurface,
                ) {
                  val railColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(Modifier.height(16.dp))
                  PonjikaTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationRailItem(
                      selected = selected,
                      onClick = {
                        performHaptic(PonjikaHapticStyle.TICK)
                        navigateToTab(tab.route)
                      },
                      colors = railColors,
                      icon = {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.labelBn,
                        )
                      },
                      label = {
                        Text(
                          tab.labelBn,
                          maxLines = 1,
                          softWrap = false,
                        )
                      },
                      modifier = Modifier.testTag("rail_${tab.route}"),
                    )
                  }
                }
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter,
              ) {
                NavHost(
                  navController = navController,
                  startDestination = PonjikaTab.DASHBOARD.route,
                  enterTransition = {
                    if (settings.reducedMotion) {
                      fadeIn(tween(110))
                    } else {
                      val forward = tabOrder(targetState.destination.route) >= tabOrder(initialState.destination.route)
                      slideInHorizontally(tween(240, easing = CalmMotionEase)) { w -> if (forward) w / 12 else -w / 12 } +
                        fadeIn(tween(220, easing = CalmMotionEase))
                    }
                  },
                  exitTransition = {
                    if (settings.reducedMotion) {
                      fadeOut(tween(90))
                    } else {
                      val forward = tabOrder(targetState.destination.route) >= tabOrder(initialState.destination.route)
                      slideOutHorizontally(tween(190, easing = CalmMotionEase)) { w -> if (forward) -w / 14 else w / 14 } +
                        fadeOut(tween(170, easing = FastOutLinearInEasing))
                    }
                  },
                  popEnterTransition = {
                    if (settings.reducedMotion) {
                      fadeIn(tween(110))
                    } else {
                      val forward = tabOrder(targetState.destination.route) >= tabOrder(initialState.destination.route)
                      slideInHorizontally(tween(240, easing = CalmMotionEase)) { w -> if (forward) w / 12 else -w / 12 } +
                        fadeIn(tween(220, easing = CalmMotionEase))
                    }
                  },
                  popExitTransition = {
                    if (settings.reducedMotion) {
                      fadeOut(tween(90))
                    } else {
                      val forward = tabOrder(targetState.destination.route) >= tabOrder(initialState.destination.route)
                      slideOutHorizontally(tween(190, easing = CalmMotionEase)) { w -> if (forward) -w / 14 else w / 14 } +
                        fadeOut(tween(170, easing = FastOutLinearInEasing))
                    }
                  },
                  modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                ) {
                composable(PonjikaTab.DASHBOARD.route) {
                  DashboardScreen(
                    dashboardState = dashboardState,
                    weatherState = weatherState,
                    settings = settings,
                    onOpenPanchangDetail = { date -> viewModel.openPanchangSheet(date) },
                    onRefreshWeather = { viewModel.refreshWeather() },
                    onApplyGpsLocation = viewModel::applyGpsCoordinates,
                    onOpenLocationSettings = { navigateToTab(PonjikaTab.SETTINGS.route) },
                    onRemindEkadashi = { d, t, m -> viewModel.toggleReminderForDate(d, t, m) },
                    onSelectFestival = { fest ->
                      selectedFestivalFromDash = fest
                      navigateToTab(PonjikaTab.UTILITIES.route)
                    },
                  )
                }
                composable(PonjikaTab.BENGALI.route) {
                  BengaliCalendarScreen(
                    viewedMonth = viewedBnMonth,
                    cells = bnCells,
                    leadingBlanks = bnLeading,
                    spotlightFilter = spotlight,
                    settings = settings,
                    onPrevMonth = { viewModel.shiftBengaliMonth(-1) },
                    onNextMonth = { viewModel.shiftBengaliMonth(1) },
                    onJumpMonthYear = { y, m -> viewModel.jumpBengaliTo(y, m) },
                    onJumpToday = { viewModel.jumpAllToToday() },
                    onSelectSpotlight = { viewModel.setSpotlightFilter(it) },
                    onSelectDate = { d -> viewModel.selectDateAndSync(d, openDetailSheet = true) },
                  )
                }
                composable(PonjikaTab.GREGORIAN.route) {
                  GregorianCalendarScreen(
                    viewedMonth = viewedEnMonth,
                    cells = enCells,
                    settings = settings,
                    onPrevMonth = { viewModel.shiftGregorianMonth(-1) },
                    onNextMonth = { viewModel.shiftGregorianMonth(1) },
                    onJumpToMonth = { viewModel.jumpGregorianTo(it) },
                    onJumpToday = { viewModel.jumpAllToToday() },
                    onSelectDate = { d -> viewModel.selectDateAndSync(d, openDetailSheet = true) },
                  )
                }
                composable(PonjikaTab.UTILITIES.route) {
                  UtilitiesScreen(
                    settings = settings,
                    selectedFestivalFromDash = selectedFestivalFromDash,
                    onClearSelectedFestival = { selectedFestivalFromDash = null },
                    onSetFestivalReminder = { d, t, m -> viewModel.toggleReminderForDate(d, t, m) },
                    onOpenDateInPanchang = { d -> viewModel.selectDateAndSync(d, openDetailSheet = true) },
                    japaProgress = japaProgress,
                    notes = notes,
                    reminders = reminders,
                    onIncrementJapa = viewModel::incrementJapaBead,
                    onResetJapa = viewModel::resetCurrentMala,
                    onSetJapaTarget = viewModel::setJapaTarget,
                    onDeleteNote = viewModel::deleteNoteForDate,
                    onToggleReminderEnabled = viewModel::toggleReminderEnabled,
                    onDeleteReminder = viewModel::deleteReminderById,
                    onShowMessage = viewModel::showStatusMessage,
                  )
                }
                composable(PonjikaTab.SETTINGS.route) {
                  SettingsScreen(
                    settings = settings,
                    onUpdateTheme = viewModel::updateTheme,
                    onUpdateFont = viewModel::updateFont,
                    onUpdateFontScale = viewModel::updateFontScale,
                    onUpdateConvention = viewModel::updateConvention,
                    onUpdateAyanamsha = viewModel::updateAyanamsha,
                    onUpdateEkadashiSchool = viewModel::updateEkadashiSchool,
                    onSelectManualLocation = viewModel::selectManualLocation,
                    onApplyGpsLocation = viewModel::applyGpsCoordinates,
                    onUpdateNotifications = viewModel::updateNotifications,
                    onUpdateHaptics = viewModel::updateHaptics,
                    onUpdateAnimationQuality = viewModel::updateAnimationQuality,
                    onUpdateReducedMotion = viewModel::updateReducedMotion,
                    onExportBackup = viewModel::exportBackupJson,
                    onRestoreBackup = viewModel::restoreBackupJson,
                    onReplayTutorial = { showOnboardingDialog = true },
                  )
                }
              }
            }
          }
        }

        if (!useNavRail) {
          val bottomVeilColors = if (glass.isDark) {
            listOf(Color.Transparent, Color(0xCC040D09), Color(0xF5030A07))
          } else {
            listOf(Color.Transparent, Color(0xB8DCEBDD), Color(0xF5E4F1E3))
          }
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .background(Brush.verticalGradient(colors = bottomVeilColors)),
            contentAlignment = Alignment.BottomCenter,
          ) {
            LiquidGlassFloatingDock(
              tabs = PonjikaTab.entries,
              currentRoute = currentRoute,
              fontScale = settings.fontScale,
              reducedMotion = settings.reducedMotion,
              onSelectTab = { tab ->
                performHaptic(PonjikaHapticStyle.TICK)
                navigateToTab(tab.route)
              },
            )
          }
        }

        sheetDay?.let { day ->
          val dateIso = day.gregorianDate.toString()
          val existingNote = notes.firstOrNull { it.dateIso == dateIso }?.noteText ?: ""
          val existingRem = reminders.firstOrNull { it.dateIso == dateIso }
          PanchangDetailSheet(
            day = day,
            existingNote = existingNote,
            existingReminder = existingRem,
            onDismiss = { viewModel.closePanchangSheet() },
            onSaveNote = { text -> viewModel.saveNoteForDate(day.gregorianDate, text) },
            onToggleReminder = { title, msg -> viewModel.toggleReminderForDate(day.gregorianDate, title, msg) },
            settings = settings,
            onShowMessage = viewModel::showStatusMessage,
          )
        }
        }
      }

      AnimatedVisibility(
        visible = showSplash && !settings.reducedMotion,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(260)),
      ) {
        val splashGradient = if (glass.isDark) {
          Brush.verticalGradient(listOf(Color(0xFF072B20), Color(0xFF0B3A2C), Color(0xFF041812)))
        } else {
          Brush.verticalGradient(listOf(PageBgLightTop, PageBgLightMid, PageBgLightBottom))
        }
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(splashGradient),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ponjika_icon_art_1794812285272),
              contentDescription = "পঞ্জিকা লোগো",
              modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp)),
            )
            Text(
              text = "পঞ্জিকা",
              style = MaterialTheme.typography.headlineLarge,
              fontWeight = FontWeight.Bold,
              color = if (glass.isDark) Color(0xFFF3FBF7) else MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "সনাতন পঞ্চাঙ্গ ও বাংলা বর্ষপঞ্জি",
              style = MaterialTheme.typography.bodyMedium,
              color = if (glass.isDark) Color(0xFFA4ECD0) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

private fun tabOrder(route: String?): Int =
  PonjikaTab.entries.indexOfFirst { it.route == route }.takeIf { it >= 0 } ?: 0

/**
 * Floating iOS Liquid Glass Capsule Navigation Dock with sliding optical lens pill,
 * curved specular rim catchlight, and crisp high-contrast ink.
 */
@Composable
private fun LiquidGlassFloatingDock(
  tabs: List<PonjikaTab>,
  currentRoute: String,
  fontScale: Float,
  reducedMotion: Boolean,
  onSelectTab: (PonjikaTab) -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  val shape = RoundedCornerShape(30.dp)
  val dockRim = Brush.linearGradient(
    colorStops = arrayOf(
      0.0f to glass.liquidRimCatchlight,
      0.5f to glass.liquidRimMid,
      1.0f to glass.liquidRimBounce,
    ),
    start = Offset.Zero,
    end = Offset(920f, 300f),
  )
  val navLabelSize = (10.8f * fontScale.coerceIn(0.90f, 1.12f)).sp
  val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }.takeIf { it >= 0 } ?: 0

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .drawBehind {
          drawRoundRect(
            color = glass.cardShadow.copy(alpha = if (glass.isDark) 0.50f else 0.16f),
            topLeft = Offset(0f, 5.dp.toPx()),
            size = size,
            cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
          )
        }
        .clip(shape)
        .background(glass.navBarSurface)
        .drawWithContent {
          drawContent()
          drawLine(
            brush = Brush.horizontalGradient(
              colors = listOf(Color.Transparent, glass.innerSheenTop, Color.Transparent),
            ),
            start = Offset(28.dp.toPx(), 1.dp.toPx()),
            end = Offset(size.width - 28.dp.toPx(), 1.dp.toPx()),
            strokeWidth = 1.25.dp.toPx(),
          )
        }
        .border(width = 1.05.dp, brush = dockRim, shape = shape)
        .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val slotWidth = maxWidth / tabs.size.coerceAtLeast(1)
        val lensOffset by animateDpAsState(
          targetValue = slotWidth * selectedIndex,
          animationSpec = if (reducedMotion) tween(90) else spring(
            dampingRatio = 0.80f,
            stiffness = Spring.StiffnessMedium,
          ),
          label = "dock_sliding_lens",
        )

        // Sliding luminous optical glass lens capsule behind active tab
        Box(
          modifier = Modifier
            .offset(x = lensOffset)
            .width(slotWidth)
            .height(50.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(glass.liquidDockLens)
            .border(
              width = 0.9.dp,
              color = glass.liquidRimCatchlight.copy(alpha = if (glass.isDark) 0.52f else 0.92f),
              shape = RoundedCornerShape(24.dp),
            ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            val itemTint by animateColorAsState(
              targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              animationSpec = tween(180, easing = CalmMotionEase),
              label = "dock_tint_${tab.route}",
            )
            val iconScale by animateFloatAsState(
              targetValue = if (selected) 1.06f else 1.0f,
              animationSpec = if (reducedMotion) tween(60) else spring(stiffness = Spring.StiffnessMediumLow),
              label = "dock_scale_${tab.route}",
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                ) { onSelectTab(tab) }
                .testTag("nav_${tab.route}"),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.labelBn,
                  tint = itemTint,
                  modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                      scaleX = iconScale
                      scaleY = iconScale
                    },
                )
                Text(
                  text = tab.labelBn,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = navLabelSize, lineHeight = (13.5f).sp),
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                  color = itemTint,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NotifBenefitItem(
  icon: ImageVector,
  textBn: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(15.dp),
      )
    }
    Text(
      text = textBn,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

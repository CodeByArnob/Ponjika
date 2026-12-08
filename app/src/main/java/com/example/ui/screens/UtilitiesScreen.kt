package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReminderEntity
import com.example.domain.model.FestivalObservance
import com.example.domain.model.JapaProgress
import com.example.domain.model.PonjikaSettings
import com.example.ui.components.CalmMotionEase
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.LocalLiquidDockInset
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.PonjikaPageHeader
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.screens.utilities.AgeCalculatorView
import com.example.ui.screens.utilities.BangladeshHolidaysView
import com.example.ui.screens.utilities.ChoghadiyaHoraView
import com.example.ui.screens.utilities.DigitalCompassView
import com.example.ui.screens.utilities.EclipsesView
import com.example.ui.screens.utilities.FestivalDetailDialog
import com.example.ui.screens.utilities.FestivalDirectoryView
import com.example.ui.screens.utilities.FolkloreView
import com.example.ui.screens.utilities.GlobalSearchDialog
import com.example.ui.screens.utilities.HoroscopeView
import com.example.ui.screens.utilities.MantraAndJapaView
import com.example.ui.screens.utilities.NotesAndRemindersHubView
import com.example.ui.screens.utilities.ShubhaMuhurtaView
import com.example.ui.screens.utilities.TidesView
import com.example.ui.theme.LocalPonjikaGlass
import java.time.LocalDate

enum class UtilityTool(val titleBn: String, val subtitleBn: String, val icon: ImageVector) {
  FESTIVALS("হিন্দু উৎসব ও ব্রত", "দুর্গাপূজা, শ্যামাপূজা, একাদশী ও পূর্ণ পঞ্জিকা", Icons.Outlined.Celebration),
  HOLIDAYS("বাংলাদেশ সরকারি ছুটি", "সাধারণ, নির্বাহী ও ঐচ্ছিক ছুটির তালিকা", Icons.Outlined.Flag),
  SHUBHA_MUHURTA("শুভ মুহুর্ত সন্ধানী", "বিবাহ, অন্নপ্রাশন, গৃহপ্রবেশ ও নামকরণের শুভদিন", Icons.Outlined.EventAvailable),
  CHOGHADIYA_HORA("চৌঘড়িয়া ও গ্রহ হোরা", "দিবা-রাত্রির শুভ মুহূর্ত ও ২৪ ঘণ্টা হোরা চক্র", Icons.Outlined.Schedule),
  MANTRA_JAPA("মন্ত্র, ব্রতকথা ও জপমালা", "পুষ্পাঞ্জলি, প্রণাম মন্ত্র এবং ১০৮ জপ কাউন্টার", Icons.AutoMirrored.Outlined.MenuBook),
  NOTES_HUB("নোট ও রিমাইন্ডার তালিকা", "সংরক্ষিত ব্যক্তিগত নোট ও ব্রত অনুস্মারক", Icons.Outlined.Bookmarks),
  ECLIPSES("সূর্য ও চন্দ্রগ্রহণ", "২০২৫–২০২৮ গ্রহণ ও বাংলাদেশ দৃশ্যমানতা", Icons.Outlined.DarkMode),
  TIDES("জোয়ার-ভাটা (উপকূল)", "চট্টগ্রাম, কক্সবাজার, মোংলা ও হাতিয়া", Icons.Outlined.Waves),
  HOROSCOPE("রাশিফল ও যোটক বিচার", "জন্মরাশি নির্ণয় ও ৩৬ গুণ অষ্টকূট মিলন", Icons.Outlined.Stars),
  FOLKLORE("তিল ও টিকটিকি তত্ত্ব", "প্রাচীন বাঙালি লোকবিশ্বাস ও প্রবাদ", Icons.Outlined.AutoStories),
  AGE_CALC("বয়স ক্যালকুলেটর", "সঠিক বয়স, বাংলা জন্মতারিখ ও পরবর্তী জন্মদিন", Icons.Outlined.Cake),
  COMPASS("ডিজিটাল কম্পাস", "ডিভাইস সেন্সর ও অষ্টদিকপাল নির্দেশক", Icons.Outlined.Explore),
}

@Composable
fun UtilitiesScreen(
  settings: PonjikaSettings,
  selectedFestivalFromDash: FestivalObservance?,
  onClearSelectedFestival: () -> Unit,
  onSetFestivalReminder: (LocalDate, String, String) -> Unit,
  onOpenDateInPanchang: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
  japaProgress: JapaProgress = JapaProgress(),
  notes: List<PersonalNoteEntity> = emptyList(),
  reminders: List<ReminderEntity> = emptyList(),
  onIncrementJapa: () -> Unit = {},
  onResetJapa: () -> Unit = {},
  onSetJapaTarget: (Int) -> Unit = {},
  onDeleteNote: (String) -> Unit = {},
  onToggleReminderEnabled: (ReminderEntity) -> Unit = {},
  onDeleteReminder: (String) -> Unit = {},
  onShowMessage: (String) -> Unit = {},
) {
  var activeTool by remember { mutableStateOf<UtilityTool?>(null) }
  var inspectedFestival by remember { mutableStateOf<FestivalObservance?>(null) }
  var showGlobalSearch by remember { mutableStateOf(false) }
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val glass = LocalPonjikaGlass.current

  LaunchedEffect(selectedFestivalFromDash) {
    if (selectedFestivalFromDash != null) {
      inspectedFestival = selectedFestivalFromDash
    }
  }

  BackHandler(enabled = showGlobalSearch || inspectedFestival != null || activeTool != null) {
    when {
      showGlobalSearch -> showGlobalSearch = false
      inspectedFestival != null -> {
        inspectedFestival = null
        onClearSelectedFestival()
      }
      activeTool != null -> activeTool = null
    }
  }

  val dockInset = LocalLiquidDockInset.current

  AnimatedContent(
    targetState = activeTool,
    transitionSpec = {
      val dur = if (settings.reducedMotion) 80 else 240
      if (settings.reducedMotion) {
        fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))
      } else if (targetState != null && initialState == null) {
        (slideInHorizontally(tween(dur, easing = CalmMotionEase)) { w -> w / 6 } + fadeIn(tween(dur))).togetherWith(
          slideOutHorizontally(tween(dur - 40, easing = CalmMotionEase)) { w -> -w / 8 } + fadeOut(tween(dur - 40)),
        )
      } else {
        (slideInHorizontally(tween(dur, easing = CalmMotionEase)) { w -> -w / 8 } + fadeIn(tween(dur))).togetherWith(
          slideOutHorizontally(tween(dur - 40, easing = CalmMotionEase)) { w -> w / 6 } + fadeOut(tween(dur - 40)),
        )
      }
    },
    modifier = modifier.fillMaxSize(),
    label = "utility_tool_transition",
  ) { tool ->
    if (tool == null) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .testTag("utilities_hub_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 16.dp + dockInset),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          PonjikaPageHeader(
            titleBn = "বিবিধ সেবা ও সরঞ্জাম",
            subtitleBn = "উৎসব, ছুটি, মুহুর্ত ও নিত্যপ্রয়োজনীয় সরঞ্জাম",
          )
        }
        item {
          // Left-aligned calm search bar pill
          Surface(
            onClick = {
              performHaptic(PonjikaHapticStyle.CLICK)
              showGlobalSearch = true
            },
            shape = RoundedCornerShape(16.dp),
            color = glass.solidModalSurface.copy(alpha = if (glass.isDark) 0.90f else 0.94f),
            border = BorderStroke(0.9.dp, glass.specularBorderTop),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 50.dp)
              .testTag("util_global_search_button"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = "সবকিছু খুঁজুন: পূজা, ছুটি, মন্ত্র ও নোট...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        items(UtilityTool.entries.chunked(2)) { pair ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { entry ->
              FrostedGlassCard(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .testTag("util_card_${entry.name.lowercase()}"),
                contentPadding = PaddingValues(14.dp),
                onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  activeTool = entry
                },
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.primaryContainer,
                      border = BorderStroke(0.75.dp, glass.tileBorder),
                      modifier = Modifier.size(38.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          entry.icon,
                          contentDescription = entry.titleBn,
                          tint = MaterialTheme.colorScheme.onPrimaryContainer,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  Spacer(Modifier.height(12.dp))
                  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                      entry.titleBn,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      entry.subtitleBn,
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
      }
    } else {
      Column(modifier = Modifier.fillMaxSize()) {
        FrostedGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          cornerRadius = 18.dp,
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                activeTool = null
              },
              modifier = Modifier
                .size(44.dp)
                .testTag("util_back_button"),
            ) {
              Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "ফিরে যান",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                tool.titleBn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                tool.subtitleBn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        when (tool) {
          UtilityTool.FESTIVALS -> FestivalDirectoryView(
            settings = settings,
            onSelectFestival = { inspectedFestival = it },
          )
          UtilityTool.HOLIDAYS -> BangladeshHolidaysView(
            settings = settings,
            onOpenDate = onOpenDateInPanchang,
          )
          UtilityTool.SHUBHA_MUHURTA -> ShubhaMuhurtaView(
            settings = settings,
            onOpenDateInPanchang = onOpenDateInPanchang,
          )
          UtilityTool.CHOGHADIYA_HORA -> ChoghadiyaHoraView(settings = settings)
          UtilityTool.MANTRA_JAPA -> MantraAndJapaView(
            settings = settings,
            japaProgress = japaProgress,
            onIncrementBead = onIncrementJapa,
            onResetMala = onResetJapa,
            onSetTarget = onSetJapaTarget,
            onShowMessage = onShowMessage,
          )
          UtilityTool.NOTES_HUB -> NotesAndRemindersHubView(
            settings = settings,
            notes = notes,
            reminders = reminders,
            onOpenDateInPanchang = onOpenDateInPanchang,
            onDeleteNote = onDeleteNote,
            onToggleReminder = onToggleReminderEnabled,
            onDeleteReminder = onDeleteReminder,
          )
          UtilityTool.ECLIPSES -> EclipsesView(
            settings = settings,
            onOpenDate = onOpenDateInPanchang,
          )
          UtilityTool.TIDES -> TidesView(settings = settings)
          UtilityTool.HOROSCOPE -> HoroscopeView(settings = settings)
          UtilityTool.FOLKLORE -> FolkloreView()
          UtilityTool.AGE_CALC -> AgeCalculatorView(settings = settings)
          UtilityTool.COMPASS -> DigitalCompassView(settings = settings)
        }
      }
    }
  }

  if (showGlobalSearch) {
    GlobalSearchDialog(
      notes = notes,
      onDismiss = { showGlobalSearch = false },
      onOpenDate = onOpenDateInPanchang,
      onOpenFestival = { inspectedFestival = it },
      onOpenMantras = { activeTool = UtilityTool.MANTRA_JAPA },
      onOpenFolklore = { activeTool = UtilityTool.FOLKLORE },
    )
  }

  inspectedFestival?.let { fest ->
    FestivalDetailDialog(
      festival = fest,
      onDismiss = {
        inspectedFestival = null
        onClearSelectedFestival()
      },
      onRemind = {
        onSetFestivalReminder(fest.date, fest.nameBn, fest.shortNoteBn)
        inspectedFestival = null
        onClearSelectedFestival()
      },
      onViewPanchang = {
        inspectedFestival = null
        onClearSelectedFestival()
        onOpenDateInPanchang(fest.date)
      },
    )
  }
}

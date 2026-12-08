package com.example.ui.screens.utilities

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.data.DevotionalMantraDatabase
import com.example.domain.model.JapaProgress
import com.example.domain.model.PonjikaSettings
import com.example.domain.model.toBengaliDigits
import com.example.ui.audio.MantraAudioManager
import com.example.ui.audio.MantraAudioState
import com.example.ui.audio.rememberMantraAudioManager
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.GlassInnerCard
import com.example.ui.components.GlassPillBadge
import com.example.ui.components.PonjikaHapticStyle
import com.example.ui.components.ponjikaDockContentPadding
import com.example.ui.components.rememberPonjikaHaptic
import com.example.ui.theme.LocalPonjikaGlass
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MantraAndJapaView(
  settings: PonjikaSettings,
  japaProgress: JapaProgress,
  onIncrementBead: () -> Unit,
  onResetMala: () -> Unit,
  onSetTarget: (Int) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val performHaptic = rememberPonjikaHaptic(settings.hapticsEnabled)
  val glass = LocalPonjikaGlass.current

  var activeTab by remember { mutableIntStateOf(0) }
  var selectedCategory by remember { mutableStateOf<String?>(null) }

  val audioManager = rememberMantraAudioManager()
  val audioStatus by audioManager.status.collectAsStateWithLifecycle()

  DisposableEffect(activeTab) {
    if (activeTab != 0) {
      audioManager.pause()
    }
    onDispose {
      audioManager.pause()
    }
  }

  val categories = remember { DevotionalMantraDatabase.MANTRAS.map { it.categoryBn }.distinct() }
  val filteredMantras = remember(selectedCategory) {
    if (selectedCategory == null) DevotionalMantraDatabase.MANTRAS
    else DevotionalMantraDatabase.MANTRAS.filter { it.categoryBn == selectedCategory }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("mantra_japa_list"),
    contentPadding = ponjikaDockContentPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = activeTab == 0,
          onClick = {
            performHaptic(PonjikaHapticStyle.TICK)
            activeTab = 0
          },
          label = { Text("মন্ত্র ও ব্রতকথা") },
          colors = ponjikaUtilityChipColors(),
          modifier = Modifier.testTag("tab_mantras"),
        )
        FilterChip(
          selected = activeTab == 1,
          onClick = {
            performHaptic(PonjikaHapticStyle.TICK)
            activeTab = 1
          },
          label = { Text("ডিজিটাল জপমালা (${japaProgress.targetPerMala.toBengaliDigits()})") },
          leadingIcon = { Icon(Icons.Outlined.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp)) },
          colors = ponjikaUtilityChipColors(),
          modifier = Modifier.testTag("tab_japa_mala"),
        )
      }
    }

    if (activeTab == 0) {
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedCategory == null,
              onClick = { selectedCategory = null },
              label = { Text("সকল") },
              colors = ponjikaUtilityChipColors(),
            )
          }
          items(categories) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
              colors = ponjikaUtilityChipColors(),
            )
          }
        }
      }

      item {
        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            GlassPillBadge(
              text = "মন্ত্রের কণ্ঠ AI দ্বারা তৈরি",
              containerColor = glass.goldContainer,
              contentColor = glass.goldAccent,
            )
            Text(
              "বিশুদ্ধ উচ্চারণ ও আধ্যাত্মিক একাগ্রতার জন্য প্রতিটি মন্ত্রে অডিও সংযুক্ত রয়েছে।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      items(filteredMantras, key = { it.id }) { mantra ->
        val isCurrentMantra = audioStatus.activeMantraId == mantra.id
        val isMantraActive = isCurrentMantra && (
          audioStatus.state == MantraAudioState.PLAYING ||
            audioStatus.state == MantraAudioState.PAUSED ||
            audioStatus.state == MantraAudioState.LOADING
          )
        val hasAudio = remember(mantra.audioSrc) {
          MantraAudioManager.hasAudioFile(context, mantra.audioSrc)
        }

        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GlassPillBadge(text = mantra.categoryBn)
                Text(mantra.titleBn, style = MaterialTheme.typography.titleMedium)
                Text(mantra.deityOrOccasionBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasAudio) {
                  IconButton(
                    onClick = {
                      performHaptic(PonjikaHapticStyle.CLICK)
                      if (isCurrentMantra && audioStatus.state == MantraAudioState.PLAYING) {
                        audioManager.pause()
                      } else if (isCurrentMantra && audioStatus.state == MantraAudioState.PAUSED) {
                        audioManager.resume()
                      } else {
                        audioManager.play(mantra)
                      }
                    },
                    modifier = Modifier
                      .size(46.dp)
                      .testTag("audio_btn_${mantra.id}"),
                  ) {
                    when {
                      isCurrentMantra && audioStatus.state == MantraAudioState.LOADING -> {
                        CircularProgressIndicator(
                          modifier = Modifier.size(20.dp),
                          strokeWidth = 2.dp,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                      isCurrentMantra && audioStatus.state == MantraAudioState.PLAYING -> {
                        Icon(Icons.Filled.Pause, contentDescription = "অডিও থামান", tint = MaterialTheme.colorScheme.primary)
                      }
                      isCurrentMantra && audioStatus.state == MantraAudioState.PAUSED -> {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "অডিও চালু করুন", tint = MaterialTheme.colorScheme.primary)
                      }
                      else -> {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = "মন্ত্রের অডিও শুনুন", tint = MaterialTheme.colorScheme.primary)
                      }
                    }
                  }
                }

                IconButton(
                  onClick = {
                    performHaptic(PonjikaHapticStyle.CLICK)
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText(mantra.titleBn, "${mantra.titleBn}\n${mantra.textBn}"))
                    onShowMessage("মন্ত্র কপি করা হয়েছে")
                  },
                  modifier = Modifier.size(46.dp),
                ) {
                  Icon(Icons.Outlined.ContentCopy, contentDescription = "মন্ত্র কপি করুন", tint = MaterialTheme.colorScheme.primary)
                }
              }
            }

            if (isMantraActive) {
              GlassInnerCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    val curSec = audioStatus.currentPositionMs / 1000
                    val durSec = audioStatus.durationMs / 1000
                    val timeStr = "${String.format("%02d:%02d", curSec / 60, curSec % 60).toBengaliDigits()} / ${String.format("%02d:%02d", durSec / 60, durSec % 60).toBengaliDigits()}"
                    val repeatInfo = if (audioStatus.repeatCount > 1) {
                      "পুনরাবৃত্তি: ${audioStatus.currentIteration.toBengaliDigits()}/${audioStatus.repeatCount.toBengaliDigits()} · $timeStr"
                    } else {
                      timeStr
                    }

                    Text(
                      text = repeatInfo,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Medium,
                      modifier = Modifier.align(Alignment.CenterVertically),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      listOf(1 to "১×", 3 to "৩×", 11 to "১১×").forEach { (count, label) ->
                        val selected = audioStatus.repeatCount == count
                        Surface(
                          shape = RoundedCornerShape(10.dp),
                          color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                          modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                              performHaptic(PonjikaHapticStyle.TICK)
                              audioManager.setRepeatCount(count)
                            },
                        ) {
                          Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                          )
                        }
                      }
                    }
                  }

                  LinearProgressIndicator(
                    progress = { audioStatus.progress },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(4.dp)
                      .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                  )
                }
              }
            }

            HorizontalDivider(thickness = 0.6.dp, color = glass.subtleDivider)
            Text(
              mantra.textBn,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              "ভাবার্থ: ${mantra.meaningBn}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      item {
        var pulseTick by remember { mutableStateOf(false) }
        val dialScale by animateFloatAsState(
          targetValue = if (pulseTick) 0.96f else 1f,
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
          label = "japa_pulse",
        )
        LaunchedEffect(japaProgress.currentBeads) {
          if (japaProgress.currentBeads > 0) {
            pulseTick = true
            delay(85)
            pulseTick = false
          }
        }

        FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              GlassPillBadge(
                text = "সম্পন্ন মালা: ${japaProgress.completedMalas.toBengaliDigits()}টি",
                containerColor = glass.goldContainer,
                contentColor = glass.goldAccent,
              )
              GlassPillBadge(
                text = "মোট জপ: ${japaProgress.lifetimeBeads.toString().toBengaliDigits()}",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Box(
              modifier = Modifier
                .size(244.dp)
                .scale(dialScale)
                .clip(CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                ) {
                  val willComplete = japaProgress.currentBeads + 1 >= japaProgress.targetPerMala
                  performHaptic(if (willComplete) PonjikaHapticStyle.CONFIRM else PonjikaHapticStyle.TICK)
                  onIncrementBead()
                }
                .testTag("japa_bead_tap_target"),
              contentAlignment = Alignment.Center,
            ) {
              val primary = MaterialTheme.colorScheme.primary
              val gold = glass.goldAccent
              val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
              val progress = (japaProgress.currentBeads.toFloat() / japaProgress.targetPerMala.coerceAtLeast(1)).coerceIn(0f, 1f)

              Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = primary.copy(alpha = 0.05f), radius = r * 0.88f, center = c)
                drawCircle(color = track, radius = r, center = c, style = Stroke(8.dp.toPx()))
                drawArc(
                  color = primary,
                  startAngle = -90f,
                  sweepAngle = 360f * progress,
                  useCenter = false,
                  style = Stroke(8.dp.toPx(), cap = StrokeCap.Round),
                )
                for (i in 0 until 27) {
                  val ang = Math.toRadians((i * (360.0 / 27.0)) - 90.0)
                  val bx = c.x + (r * cos(ang)).toFloat()
                  val by = c.y + (r * sin(ang)).toFloat()
                  val reached = (i / 27f) <= progress && progress > 0f
                  drawCircle(
                    color = if (i == 0) gold else if (reached) primary else track,
                    radius = if (i == 0) 5.5.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(bx, by),
                  )
                }
              }

              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "${japaProgress.currentBeads.toBengaliDigits()} / ${japaProgress.targetPerMala.toBengaliDigits()}",
                  style = MaterialTheme.typography.displayMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "জপ করতে এখানে ট্যাপ করুন",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.CLICK)
                  onResetMala()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("japa_reset_button"),
              ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("মালা শূন্য করুন")
              }
              Button(
                onClick = {
                  val willComplete = japaProgress.currentBeads + 1 >= japaProgress.targetPerMala
                  performHaptic(if (willComplete) PonjikaHapticStyle.CONFIRM else PonjikaHapticStyle.TICK)
                  onIncrementBead()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("japa_increment_button"),
              ) {
                Text("+১ জপ (${(japaProgress.currentBeads + 1).toBengaliDigits()})")
              }
            }

            HorizontalDivider(color = glass.subtleDivider)
            Text("মালার লক্ষ্য সংখ্যা নির্বাচন", style = MaterialTheme.typography.labelLarge)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(27, 54, 108).forEach { target ->
                FilterChip(
                  selected = japaProgress.targetPerMala == target,
                  onClick = {
                    performHaptic(PonjikaHapticStyle.TICK)
                    onSetTarget(target)
                  },
                  label = { Text("${target.toBengaliDigits()} মনকা") },
                  colors = ponjikaUtilityChipColors(),
                )
              }
            }
          }
        }
      }
    }
  }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalPonjikaGlass
import com.example.ui.theme.PonjikaGlassPalette

data class OnboardingStep(
  val titleBn: String,
  val subtitleBn: String,
  val icon: ImageVector,
  val primaryHighlightBn: String,
  val secondaryHighlightBn: String,
  val previewKind: StepPreviewKind,
)

enum class StepPreviewKind {
  CELESTIAL_ARC,
  QUICK_DATE_SWITCHER,
  EKADASHI_PARANA,
  PRIVACY_OFFLINE,
}

@Composable
fun PonjikaOnboardingDialog(
  onDismiss: () -> Unit,
  onComplete: () -> Unit,
  hapticsEnabled: Boolean = true,
) {
  val glass = LocalPonjikaGlass.current
  val performHaptic = rememberPonjikaHaptic(hapticsEnabled)
  var currentStepIndex by remember { mutableIntStateOf(0) }

  val steps = remember {
    listOf(
      OnboardingStep(
        titleBn = "দৈনিক পঞ্জিকা ও সৌর পরিক্রমা",
        subtitleBn = "প্রতিদিনের সঠিক তিথি, নক্ষত্র ও সূর্য-চন্দ্রের জীবন্ত অবস্থান সরাসরি ড্যাশবোর্ডে জানুন।",
        icon = Icons.Outlined.WbSunny,
        primaryHighlightBn = "বাংলাদেশ সময় (BST, UTC+৬) অনুযায়ী নির্ভুল স্থানীয় সময়",
        secondaryHighlightBn = "শুভ অমৃতযোগ ও বর্জনীয় রাহুকালের পরিষ্কার সময়সূচি",
        previewKind = StepPreviewKind.CELESTIAL_ARC,
      ),
      OnboardingStep(
        titleBn = "কুইক ডেট নেভিগেশন",
        subtitleBn = "ক্যালেন্ডার না খুঁজেও এক ট্যাপেই গতকাল বা আগামীকালের পঞ্জিকা ও তিথির সময়সূচিতে চলে যান।",
        icon = Icons.Outlined.Event,
        primaryHighlightBn = "তাৎক্ষণিক গণনা ও পূর্বাভাস",
        secondaryHighlightBn = "এক ক্লিকে আজকের দিনে ফিরে আসার সহজ সুবিধা",
        previewKind = StepPreviewKind.QUICK_DATE_SWITCHER,
      ),
      OnboardingStep(
        titleBn = "একাদশী ব্রত ও নির্ভুল পারণ",
        subtitleBn = "অফলাইন নোটিফিকেশনে একাদশী উপবাসের তারিখ ও দ্বাদশী পারণের শাস্ত্রীয় সময়সূচি জেনে নিন।",
        icon = Icons.Outlined.NotificationsActive,
        primaryHighlightBn = "সঠিক সূর্যোদয় অনুযায়ী নিখুঁত পারণ সময়সূচি",
        secondaryHighlightBn = "বৈষ্ণব ও স্মার্ত উভয় শাস্ত্রীয় ধারার সমর্থন",
        previewKind = StepPreviewKind.EKADASHI_PARANA,
      ),
      OnboardingStep(
        titleBn = "১০০% অফলাইন ও বিজ্ঞাপনমুক্ত",
        subtitleBn = "কোনো ইন্টারনেট ডেটা বা ব্যাকএন্ড সার্ভার ছাড়াই আপনার ডিভাইসেই নির্ভুলভাবে সবকিছু হিসাব হয়।",
        icon = Icons.Outlined.Security,
        primaryHighlightBn = "কোনো পপ-আপ বা বিরক্তিকর বিজ্ঞাপন নেই",
        secondaryHighlightBn = "সম্পূর্ণ প্রাইভেট — কোনো ব্যক্তিগত তথ্য সংগ্রহ হয় না",
        previewKind = StepPreviewKind.PRIVACY_OFFLINE,
      ),
    )
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = true,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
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
            .padding(horizontal = 22.dp, vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              steps.indices.forEach { index ->
                val isCurrent = index == currentStepIndex
                Box(
                  modifier = Modifier
                    .size(if (isCurrent) 20.dp else 8.dp, 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                      if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
              }
            }

            IconButton(
              onClick = {
                performHaptic(PonjikaHapticStyle.TICK)
                onDismiss()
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

          AnimatedContent(
            targetState = currentStepIndex,
            transitionSpec = {
              if (targetState > initialState) {
                (slideInHorizontally { width -> width / 4 } + fadeIn()).togetherWith(
                  slideOutHorizontally { width -> -width / 4 } + fadeOut()
                )
              } else {
                (slideInHorizontally { width -> -width / 4 } + fadeIn()).togetherWith(
                  slideOutHorizontally { width -> width / 4 } + fadeOut()
                )
              }
            },
            label = "onboarding_step",
          ) { stepIdx ->
            val step = steps[stepIdx]
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              MiniatureStepPreview(kind = step.previewKind, glass = glass)

              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = step.titleBn,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = step.subtitleBn,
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
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Verified,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = step.primaryHighlightBn,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Spa,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = step.secondaryHighlightBn,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (currentStepIndex > 0) {
              OutlinedButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.TICK)
                  currentStepIndex--
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, glass.tileBorder),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                  contentDescription = "পূর্ববর্তী",
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "পূর্ববর্তী",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            } else {
              TextButton(
                onClick = {
                  performHaptic(PonjikaHapticStyle.TICK)
                  onDismiss()
                },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
              ) {
                Text(
                  text = "পরে দেখুন",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Button(
              onClick = {
                performHaptic(PonjikaHapticStyle.CLICK)
                if (currentStepIndex < steps.size - 1) {
                  currentStepIndex++
                } else {
                  onComplete()
                }
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = glass.primaryButtonFill,
                contentColor = glass.primaryButtonContent,
              ),
              modifier = Modifier.defaultMinSize(minHeight = 46.dp),
            ) {
              if (currentStepIndex < steps.size - 1) {
                Text(
                  text = "পরবর্তী",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                  contentDescription = "পরবর্তী",
                  modifier = Modifier.size(16.dp),
                )
              } else {
                Icon(
                  imageVector = Icons.Outlined.CheckCircle,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "পঞ্জিকা শুরু করুন",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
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
private fun MiniatureStepPreview(
  kind: StepPreviewKind,
  glass: PonjikaGlassPalette,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 108.dp),
    shape = RoundedCornerShape(18.dp),
    color = glass.solidModalSecondary,
    border = BorderStroke(0.85.dp, glass.tileBorder),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      contentAlignment = Alignment.Center,
    ) {
      when (kind) {
        StepPreviewKind.CELESTIAL_ARC -> {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(glass.goldContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.WbSunny,
                  contentDescription = null,
                  tint = glass.goldAccent,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column {
                Text(
                  text = "সৌর পরিক্রমা ও চন্দ্রকলা",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "সূর্যোদয় ০৬:১৪ · সূর্যাস্ত ০৫:১২",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            GlassPillBadge(text = "শুক্ল অষ্টমী তিথি · অমৃতযোগ")
          }
        }
        StepPreviewKind.QUICK_DATE_SWITCHER -> {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf("গতকাল", "আজ", "আগামীকাল").forEach { label ->
                val isSelected = label == "আজ"
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
            Text(
              text = "১ ট্যাপেই যেকোনো দিনের তিথি ও মুহূর্ত",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Medium,
            )
          }
        }
        StepPreviewKind.EKADASHI_PARANA -> {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = glass.solidModalSurface,
            border = BorderStroke(0.85.dp, glass.goldAccent.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(glass.goldContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.NotificationsActive,
                  contentDescription = null,
                  tint = glass.goldAccent,
                  modifier = Modifier.size(18.dp),
                )
              }
              Column {
                Text(
                  text = "পবিত্র একাদশী ব্রত",
                  style = MaterialTheme.typography.labelLarge,
                  color = glass.goldAccent,
                )
                Text(
                  text = "দ্বাদশী পারণ: সকাল ০৬:১৫ – ০৯:৩০",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
        StepPreviewKind.PRIVACY_OFFLINE -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
            Column {
              Text(
                text = "১০০% বিজ্ঞাপনমুক্ত ও নিরাপদ",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "সম্পূর্ণ অফলাইন · কোনো ডেটা ট্র্যাকিং নেই",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

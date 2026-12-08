package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

enum class PonjikaHapticStyle {
  CLICK,
  TICK,
  CONFIRM,
}

/**
 * Reliable cross-OEM haptic helper (ColorOS/Realme UI, MIUI, OneUI, Pixel).
 * Drives the hardware Vibrator directly with USAGE_TOUCH attributes (API 33+)
 * / USAGE_ASSISTANCE_SONIFICATION (API 26-32) so OEM skins don't silently swallow
 * view-level CONTEXT_CLICK/CLOCK_TICK calls, falling back to View haptics only if
 * no Vibrator hardware service is exposed.
 */
@Composable
fun rememberPonjikaHaptic(enabled: Boolean): (PonjikaHapticStyle) -> Unit {
  val view = LocalView.current
  val context = LocalContext.current
  val enabledState by rememberUpdatedState(enabled)
  return remember(view, context) {
    { style ->
      if (enabledState) {
        performReliableHaptic(view, context, style)
      }
    }
  }
}

@Suppress("DEPRECATION")
fun performReliableHaptic(
  view: View,
  context: Context,
  style: PonjikaHapticStyle = PonjikaHapticStyle.CLICK,
) {
  val vibrated = runCatching {
    val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
    if (vibrator?.hasVibrator() == true) {
      when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
          val effect = buildTactileEffect(style)
          val attrs = VibrationAttributes.Builder()
            .setUsage(VibrationAttributes.USAGE_TOUCH)
            .build()
          vibrator.vibrate(effect, attrs)
          true
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
          val effect = buildTactileEffect(style)
          val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
          vibrator.vibrate(effect, attrs)
          true
        }
        else -> {
          val ms = when (style) {
            PonjikaHapticStyle.TICK -> 18L
            PonjikaHapticStyle.CLICK -> 28L
            PonjikaHapticStyle.CONFIRM -> 42L
          }
          vibrator.vibrate(ms)
          true
        }
      }
    } else {
      false
    }
  }.getOrDefault(false)

  if (!vibrated) {
    runCatching {
      val constant = when (style) {
        PonjikaHapticStyle.TICK -> HapticFeedbackConstants.CLOCK_TICK
        PonjikaHapticStyle.CLICK -> HapticFeedbackConstants.KEYBOARD_TAP
        PonjikaHapticStyle.CONFIRM -> HapticFeedbackConstants.LONG_PRESS
      }
      view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }
  }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
private fun buildTactileEffect(style: PonjikaHapticStyle): VibrationEffect = when (style) {
  PonjikaHapticStyle.TICK -> VibrationEffect.createOneShot(18L, 175)
  PonjikaHapticStyle.CLICK -> VibrationEffect.createOneShot(28L, 225)
  PonjikaHapticStyle.CONFIRM -> VibrationEffect.createWaveform(
    longArrayOf(0L, 24L, 42L, 34L),
    intArrayOf(0, 210, 0, 255),
    -1,
  )
}

fun triggerPonjikaHaptic(haptic: HapticFeedback, enabled: Boolean) {
  if (enabled) {
    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
  }
}

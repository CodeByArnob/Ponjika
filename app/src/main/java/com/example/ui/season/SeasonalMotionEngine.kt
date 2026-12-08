package com.example.ui.season

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnimationQuality
import com.example.domain.model.BengaliSeason
import com.example.ui.theme.LocalPonjikaGlass
import com.example.ui.theme.seasonPaletteFor
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class MotionParticle(
  val xNorm: Float,
  val yNorm: Float,
  val sizeDp: Float,
  val speed: Float,
  val phase: Float,
  val drift: Float,
)

/**
 * Six-Season Atmospheric Backdrop Engine rendering calm, legible ambient scenes
 * for all six traditional Bengali seasons with reduced-motion accessibility.
 */
@Composable
fun SeasonalBackdropContainer(
  season: BengaliSeason,
  animationQuality: AnimationQuality,
  reducedMotion: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val context = LocalContext.current
  val systemAnimScale = remember(context) {
    runCatching {
      Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
  }
  val isMotionActive = !reducedMotion &&
    animationQuality != AnimationQuality.MINIMAL &&
    systemAnimScale > 0f

  val particleCount = when {
    !isMotionActive -> 6
    animationQuality == AnimationQuality.HIGH -> 18
    else -> 10
  }

  val particles = remember(season, particleCount) {
    val rnd = Random(season.ordinal * 7919 + 31)
    List(particleCount) {
      MotionParticle(
        xNorm = rnd.nextFloat(),
        yNorm = rnd.nextFloat(),
        sizeDp = 1.4f + rnd.nextFloat() * 2.8f,
        speed = 0.35f + rnd.nextFloat() * 0.7f,
        phase = rnd.nextFloat() * 2f * PI.toFloat(),
        drift = (rnd.nextFloat() - 0.5f) * 0.16f,
      )
    }
  }

  val phaseProgress: Float = if (isMotionActive) {
    val transition = rememberInfiniteTransition(label = "seasonal_motion")
    val anim by transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 14_000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "seasonal_cycle",
    )
    anim
  } else {
    0.25f
  }

  val glass = LocalPonjikaGlass.current
  val palette = seasonPaletteFor(season, glass.isDark)

  Box(modifier = modifier) {
    Canvas(modifier = Modifier.matchParentSize()) {
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(palette.skyTop, palette.skyBottom),
        )
      )
      if (glass.isDark) {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(glass.glassFillTop, glass.glassFillBottom),
          )
        )
      } else {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(glass.liquidSpecHighlight, Color.Transparent),
            startY = 0f,
            endY = size.height * 0.30f,
          )
        )
      }
    }

    // Subtle atmospheric seasonal layer that never competes with foreground typography
    Canvas(modifier = Modifier.matchParentSize()) {
      when (season) {
        BengaliSeason.GRISHMA -> drawGrishma(phaseProgress, particles, palette.particlePrimary, palette.particleSecondary, isMotionActive)
        BengaliSeason.BARSHA -> drawBarsha(phaseProgress, particles, palette.particlePrimary, palette.particleSecondary, isMotionActive)
        BengaliSeason.SHARAT -> drawSharat(phaseProgress, particles, palette.particlePrimary)
        BengaliSeason.HEMANTA -> drawHemanta(phaseProgress, particles, palette.particlePrimary, palette.particleSecondary)
        BengaliSeason.SHEET -> drawSheet(phaseProgress, particles, palette.particlePrimary, palette.particleSecondary)
        BengaliSeason.BASANTA -> drawBasanta(phaseProgress, particles, palette.particlePrimary, palette.particleSecondary)
      }
    }
    content()
  }
}

private fun DrawScope.drawGrishma(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
  secondary: Color,
  motionActive: Boolean,
) {
  val sunCenter = Offset(size.width * 0.88f, size.height * 0.14f)
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(primary.copy(alpha = 0.24f), secondary.copy(alpha = 0.08f), Color.Transparent),
      center = sunCenter,
      radius = size.minDimension * 0.50f,
    ),
    radius = size.minDimension * 0.50f,
    center = sunCenter,
  )

  val waveShift = t * 2f * PI.toFloat()
  for (band in 0..1) {
    val baseY = size.height * (0.56f + band * 0.20f)
    val path = Path()
    path.moveTo(0f, baseY)
    val steps = 16
    for (i in 1..steps) {
      val x = size.width * (i / steps.toFloat())
      val y = baseY + sin(waveShift + i * 0.65f + band) * (if (motionActive) 3.5.dp.toPx() else 1.5.dp.toPx())
      path.lineTo(x, y)
    }
    drawPath(path, color = secondary.copy(alpha = 0.09f), style = Stroke(width = 1.2.dp.toPx()))
  }

  particles.forEach { p ->
    val y = ((p.yNorm - t * p.speed * 0.30f) % 1f + 1f) % 1f * size.height
    val x = (p.xNorm + sin(t * 2f * PI.toFloat() + p.phase) * 0.025f) * size.width
    drawCircle(color = primary.copy(alpha = 0.20f), radius = p.sizeDp.dp.toPx() * 0.55f, center = Offset(x, y))
  }
}

private fun DrawScope.drawBarsha(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
  secondary: Color,
  motionActive: Boolean,
) {
  if (motionActive) {
    val flashWindow = ((t * 2f) % 1f)
    if (flashWindow in 0.90f..0.94f) {
      val alpha = 0.08f * sin(((flashWindow - 0.90f) / 0.04f) * PI.toFloat())
      drawRect(color = Color.White.copy(alpha = alpha))
    }
  }

  for (c in 0..2) {
    val cx = (((0.18f + c * 0.34f + t * 0.10f) % 1.3f) - 0.15f) * size.width
    val cy = size.height * (0.14f + c * 0.07f)
    drawOval(
      color = primary.copy(alpha = 0.08f),
      topLeft = Offset(cx - 72.dp.toPx(), cy - 18.dp.toPx()),
      size = Size(144.dp.toPx(), 36.dp.toPx()),
    )
  }

  particles.forEach { p ->
    val prog = (p.yNorm + t * p.speed * 2.0f) % 1f
    val y = prog * size.height
    val x = ((p.xNorm - prog * 0.12f) % 1f + 1f) % 1f * size.width
    val len = (8f + p.sizeDp * 2.8f).dp.toPx()
    drawLine(
      color = secondary.copy(alpha = 0.18f),
      start = Offset(x, y),
      end = Offset(x - len * 0.16f, y + len),
      strokeWidth = 1.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawSharat(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
) {
  for (c in 0..2) {
    val cx = (((c * 0.34f + t * 0.12f) % 1.3f) - 0.15f) * size.width
    val cy = size.height * (0.14f + (c % 2) * 0.10f)
    drawCircle(color = primary.copy(alpha = 0.10f), radius = 32.dp.toPx(), center = Offset(cx, cy))
    drawCircle(color = primary.copy(alpha = 0.08f), radius = 24.dp.toPx(), center = Offset(cx + 24.dp.toPx(), cy + 4.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.08f), radius = 22.dp.toPx(), center = Offset(cx - 22.dp.toPx(), cy + 5.dp.toPx()))
  }

  particles.take(8).forEach { p ->
    val x = ((p.xNorm + t * p.speed * 0.18f) % 1f) * size.width
    val y = (p.yNorm * 0.72f + sin(t * 2f * PI.toFloat() + p.phase) * 0.03f) * size.height
    drawCircle(color = primary.copy(alpha = 0.14f), radius = p.sizeDp.dp.toPx() * 0.45f, center = Offset(x, y))
  }
}

private fun DrawScope.drawHemanta(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
  secondary: Color,
) {
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent),
      center = Offset(size.width * 0.84f, size.height * 0.18f),
      radius = size.width * 0.55f,
    ),
    radius = size.width * 0.55f,
    center = Offset(size.width * 0.84f, size.height * 0.18f),
  )

  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color.Transparent, primary.copy(alpha = 0.08f), secondary.copy(alpha = 0.05f)),
      startY = size.height * 0.40f,
      endY = size.height,
    )
  )

  particles.take(10).forEach { p ->
    val prog = (p.yNorm + t * p.speed * 0.22f) % 1f
    val y = size.height * (0.12f + prog * 0.76f)
    val x = ((p.xNorm + t * p.drift * 0.5f) % 1f + 1f) % 1f * size.width
    val edgeFade = sin(prog * PI.toFloat()).coerceIn(0.10f, 1f)
    drawCircle(
      color = primary.copy(alpha = 0.14f * edgeFade),
      radius = p.sizeDp.dp.toPx() * 0.45f,
      center = Offset(x, y),
    )
  }
}

private fun DrawScope.drawSheet(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
  secondary: Color,
) {
  for (m in 0..1) {
    val shift = sin(t * 2f * PI.toFloat() + m) * 24.dp.toPx()
    val y = size.height * (0.58f + m * 0.16f)
    drawRect(
      brush = Brush.horizontalGradient(
        colors = listOf(Color.Transparent, primary.copy(alpha = 0.11f), Color.Transparent),
        startX = shift,
        endX = size.width + shift,
      ),
      topLeft = Offset(0f, y),
      size = Size(size.width, 34.dp.toPx()),
    )
  }

  particles.take(12).forEach { p ->
    val y = ((p.yNorm + t * p.speed * 0.16f) % 1f) * size.height
    val x = p.xNorm * size.width
    val r = p.sizeDp.dp.toPx() * 0.75f
    drawCircle(color = secondary.copy(alpha = 0.12f), radius = r, center = Offset(x, y))
    drawCircle(color = primary.copy(alpha = 0.22f), radius = r * 0.35f, center = Offset(x - r * 0.2f, y - r * 0.2f))
  }
}

private fun DrawScope.drawBasanta(
  t: Float,
  particles: List<MotionParticle>,
  primary: Color,
  secondary: Color,
) {
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(secondary.copy(alpha = 0.18f), Color.Transparent),
      center = Offset(size.width * 0.18f, size.height * 0.16f),
      radius = size.minDimension * 0.55f,
    ),
    radius = size.minDimension * 0.55f,
    center = Offset(size.width * 0.18f, size.height * 0.16f),
  )

  particles.take(12).forEach { p ->
    val prog = (p.yNorm + t * p.speed * 0.45f) % 1f
    val y = prog * size.height
    val x = ((p.xNorm + sin(t * 2f * PI.toFloat() + p.phase) * 0.06f + prog * 0.10f) % 1f + 1f) % 1f * size.width
    val angle = (t * 360f * p.speed + p.phase * 57f) % 360f
    val w = (3.5f + p.sizeDp * 1.1f).dp.toPx()
    val h = (2.2f + p.sizeDp * 0.65f).dp.toPx()
    rotate(degrees = angle, pivot = Offset(x, y)) {
      drawOval(
        color = primary.copy(alpha = 0.28f),
        topLeft = Offset(x - w / 2f, y - h / 2f),
        size = Size(w, h),
      )
    }
  }
}

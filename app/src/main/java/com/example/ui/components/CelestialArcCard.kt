package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnimationQuality
import com.example.domain.model.SunMoonTimes
import com.example.domain.model.formatBengaliTime
import com.example.domain.model.toBengaliDigits
import com.example.ui.theme.LocalPonjikaGlass
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Senior-grade Motion-Graphics 24-Hour Celestial Solar & Lunar Horizon Curve inside iOS Liquid Glass.
 * Displays:
 * - Seamless 24-hour sinusoidal sky-and-subhorizon elevation wave (Dawn -> Sunrise -> Solar Noon -> Sunset -> Dusk -> Midnight)
 * - Live Sun position (incandescent multi-layer rotating corona & flare above horizon by day; warm twilight ember beneath horizon at night)
 * - Live phase-accurate Moon orb (waxing/waning illumination disc + lunar corona & 4-point starfield at night)
 * - Glowing horizon anchor pins, golden-hour transition blooms, zenith meridian, and crisp elevation guide
 */
@Composable
fun CelestialArcCard(
  sunMoon: SunMoonTimes,
  currentLocalTime: ZonedDateTime,
  locationNameBn: String,
  animationQuality: AnimationQuality = AnimationQuality.HIGH,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val context = LocalContext.current

  val systemAnimScale = remember(context) {
    runCatching {
      Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
  }
  val animateMotion = !reducedMotion &&
    animationQuality != AnimationQuality.MINIMAL &&
    systemAnimScale > 0f

  val coronaRotation: Float
  val counterRotation: Float
  val sunPulse: Float
  val shimmerPhase: Float
  if (animateMotion) {
    val transition = rememberInfiniteTransition(label = "celestial_motion")
    val r1 by transition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 32_000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "corona_cw",
    )
    val r2 by transition.animateFloat(
      initialValue = 360f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 48_000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "corona_ccw",
    )
    val pulse by transition.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.14f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 2_800),
        repeatMode = RepeatMode.Reverse,
      ),
      label = "solar_breath",
    )
    val shim by transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 5_000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "arc_shimmer",
    )
    coronaRotation = r1
    counterRotation = r2
    sunPulse = pulse
    shimmerPhase = shim
  } else {
    coronaRotation = 18f
    counterRotation = -12f
    sunPulse = 1.0f
    shimmerPhase = 0.5f
  }

  val isDaytime = !currentLocalTime.isBefore(sunMoon.sunrise) && currentLocalTime.isBefore(sunMoon.sunset)
  val totalDaySec = Duration.between(sunMoon.sunrise, sunMoon.sunset).seconds.coerceAtLeast(1)
  val dayProgress = if (isDaytime) {
    (Duration.between(sunMoon.sunrise, currentLocalTime).seconds.toFloat() / totalDaySec.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }

  // Compute 24h cycle coordinate u in [0..1] where:
  // 0.00 = Midnight, 0.25 = Sunrise, 0.50 = Solar Noon, 0.75 = Sunset, 1.00 = Midnight
  val sunU: Float = if (isDaytime) {
    0.25f + dayProgress * 0.50f
  } else {
    val nightStart = if (currentLocalTime.isBefore(sunMoon.sunrise)) sunMoon.sunset.minusDays(1) else sunMoon.sunset
    val nightEnd = if (currentLocalTime.isBefore(sunMoon.sunrise)) sunMoon.sunrise else sunMoon.sunrise.plusDays(1)
    val totalNightSec = Duration.between(nightStart, nightEnd).seconds.coerceAtLeast(1)
    val nightProg = (Duration.between(nightStart, currentLocalTime).seconds.toFloat() / totalNightSec.toFloat()).coerceIn(0f, 1f)
    if (nightProg < 0.5f) 0.75f + nightProg * 0.50f else (nightProg - 0.5f) * 0.50f
  }

  // Nighttime progress [0..1] for lunar arc across the upper sky dome at night
  val nightArcProgress: Float = if (!isDaytime) {
    val nightStart = if (currentLocalTime.isBefore(sunMoon.sunrise)) sunMoon.sunset.minusDays(1) else sunMoon.sunset
    val nightEnd = if (currentLocalTime.isBefore(sunMoon.sunrise)) sunMoon.sunrise else sunMoon.sunrise.plusDays(1)
    val totalNightSec = Duration.between(nightStart, nightEnd).seconds.coerceAtLeast(1)
    (Duration.between(nightStart, currentLocalTime).seconds.toFloat() / totalNightSec.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }

  val remainingMin = if (isDaytime) {
    Duration.between(currentLocalTime, sunMoon.sunset).toMinutes().coerceAtLeast(0)
  } else {
    val nextRise = if (currentLocalTime.isBefore(sunMoon.sunrise)) sunMoon.sunrise else sunMoon.sunrise.plusDays(1)
    Duration.between(currentLocalTime, nextRise).toMinutes().coerceAtLeast(0)
  }
  val remHours = (remainingMin / 60).toInt()
  val remMins = (remainingMin % 60).toInt()
  val countdownLabel = if (isDaytime) {
    "সূর্যাস্তে ${remHours.toBengaliDigits()}ঘ ${remMins.toBengaliDigits()}মি"
  } else {
    "সূর্যোদয়ে ${remHours.toBengaliDigits()}ঘ ${remMins.toBengaliDigits()}মি"
  }

  val primaryColor = MaterialTheme.colorScheme.primary
  val sunCore = Color(0xFFFFFDE6)
  val sunMid = if (glass.isDark) Color(0xFFFFCE52) else Color(0xFFD98F14)
  val sunRim = if (glass.isDark) Color(0xFFF37E18) else Color(0xFFAF5F08)
  val moonLit = if (glass.isDark) Color(0xFFFFFCEB) else Color(0xFFFFF8DC)
  val moonGold = if (glass.isDark) Color(0xFFF4D37C) else Color(0xFFC89122)
  val moonDark = if (glass.isDark) Color(0xFF173126) else Color(0xFF345649)
  val arcTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (glass.isDark) 0.28f else 0.26f)
  val subHorizonTrack = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (glass.isDark) 0.22f else 0.19f)

  FrostedGlassCard(
    modifier = modifier.fillMaxWidth(),
    cornerRadius = 24.dp,
    contentPadding = PaddingValues(16.dp),
  ) {
    Column {
      // Header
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
              .clip(CircleShape)
              .background(
                if (isDaytime) glass.goldContainer.copy(alpha = 0.9f)
                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isDaytime) Icons.Outlined.WbSunny else Icons.Outlined.Bedtime,
              contentDescription = null,
              tint = if (isDaytime) glass.goldAccent else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(Modifier.width(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = if (isDaytime) "দিবাকাল · সূর্য পরিক্রমা" else "রাত্রিকাল · চন্দ্র পরিক্রমা",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "$locationNameBn · ${sunMoon.lunarPhaseNameBn} (${sunMoon.lunarIlluminationPercent.toBengaliDigits()}%)",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        GlassPillBadge(
          text = countdownLabel,
          containerColor = if (isDaytime) glass.goldContainer else MaterialTheme.colorScheme.secondaryContainer,
          contentColor = if (isDaytime) glass.goldAccent else MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }

      Spacer(Modifier.height(12.dp))

      // 24-Hour Astronomical Motion Graphics Canvas
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(164.dp)
          .padding(horizontal = 4.dp)
      ) {
        val leftX = 10.dp.toPx()
        val rightX = size.width - 10.dp.toPx()
        val span = rightX - leftX
        val horizonY = size.height * 0.65f
        val aboveAmp = horizonY - 22.dp.toPx()
        val belowAmp = (size.height - horizonY) - 14.dp.toPx()

        val xRise = leftX + span * 0.25f
        val xNoon = leftX + span * 0.50f
        val xSet = leftX + span * 0.75f

        fun wavePoint(u: Float): Offset {
          val x = leftX + span * u.coerceIn(0f, 1f)
          val elev = -cos(2.0 * PI * u.toDouble()).toFloat()
          val y = if (elev >= 0f) horizonY - elev * aboveAmp else horizonY - elev * belowAmp
          return Offset(x, y)
        }

        // 1. Atmospheric Sky Dome Fill (Above Horizon) & Twilight Veil (Below Horizon)
        val dayDomePath = Path().apply {
          moveTo(xRise, horizonY)
          val steps = 44
          for (i in 0..steps) {
            val u = 0.25f + (i / steps.toFloat()) * 0.50f
            val pt = wavePoint(u)
            lineTo(pt.x, pt.y)
          }
          lineTo(xSet, horizonY)
          close()
        }

        val domeTopColor = if (isDaytime) {
          val noonFactor = sin(dayProgress * PI).toFloat().coerceIn(0f, 1f)
          if (glass.isDark) {
            Color(0xFF2E5C3E).copy(alpha = 0.35f + 0.15f * noonFactor)
          } else {
            sunMid.copy(alpha = 0.16f + 0.08f * noonFactor)
          }
        } else {
          if (glass.isDark) Color(0x3D1B4D3E) else primaryColor.copy(alpha = 0.12f)
        }

        drawPath(
          path = dayDomePath,
          brush = Brush.verticalGradient(
            colors = listOf(domeTopColor, Color.Transparent),
            startY = horizonY - aboveAmp,
            endY = horizonY,
          ),
        )

        // Sub-horizon twilight pockets with seamless horizontal & vertical fade (zero boxy cutoffs)
        val subLeftPath = Path().apply {
          moveTo(leftX, horizonY)
          for (i in 0..24) {
            val pt = wavePoint(i / 24f * 0.25f)
            lineTo(pt.x, pt.y)
          }
          lineTo(xRise, horizonY)
          close()
        }
        val subRightPath = Path().apply {
          moveTo(xSet, horizonY)
          for (i in 0..24) {
            val pt = wavePoint(0.75f + i / 24f * 0.25f)
            lineTo(pt.x, pt.y)
          }
          lineTo(rightX, horizonY)
          close()
        }
        val subFill = if (glass.isDark) Color(0x2E040B08) else Color(0x140A2A1E)
        drawPath(
          path = subLeftPath,
          brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, subFill),
            startX = leftX,
            endX = xRise,
          ),
        )
        drawPath(
          path = subRightPath,
          brush = Brush.horizontalGradient(
            colors = listOf(subFill, Color.Transparent),
            startX = xSet,
            endX = rightX,
          ),
        )

        // Atmospheric Horizon Mist Glow (smooth elliptical radial falloff — zero rectangular edges)
        val horizonMist = if (isDaytime) sunMid.copy(alpha = if (glass.isDark) 0.16f else 0.14f)
        else primaryColor.copy(alpha = if (glass.isDark) 0.14f else 0.10f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(horizonMist, Color.Transparent),
            center = Offset(xNoon, horizonY),
            radius = (xSet - xRise) * 0.62f,
          ),
          radius = (xSet - xRise) * 0.62f,
          center = Offset(xNoon, horizonY),
        )

        // 2. Layered Twinkling Starfield & 4-Point Diffraction Stars at Night (kept clear of lunar orbit)
        if (!isDaytime) {
          val seamlessAngle = (coronaRotation / 360f) * 2f * PI.toFloat() * 3f
          val stars = listOf(
            Triple(0.12f, 0.72f, 1.3f),
            Triple(0.19f, 0.44f, 1.1f),
            Triple(0.37f, 0.26f, 1.3f),
            Triple(0.47f, 0.42f, 1.5f),
            Triple(0.58f, 0.24f, 1.2f),
            Triple(0.66f, 0.48f, 1.6f),
            Triple(0.81f, 0.66f, 1.2f),
            Triple(0.89f, 0.40f, 1.4f),
          )
          stars.forEachIndexed { idx, (ux, ry, rDp) ->
            val pt = Offset(leftX + span * ux, horizonY - aboveAmp * ry)
            val twinkle = 0.24f + 0.52f * sin(seamlessAngle + idx * 1.35f).let { (it + 1f) * 0.5f }
            drawCircle(
              color = moonLit.copy(alpha = twinkle * 0.85f),
              radius = rDp.dp.toPx(),
              center = pt,
            )
            if (idx % 3 == 0) {
              drawFourPointSparkle(
                center = pt,
                arm = (rDp * 2.5f).dp.toPx() * (0.75f + 0.25f * twinkle),
                color = moonGold.copy(alpha = twinkle * 0.75f),
              )
            }
          }
        }

        // 3. Fading Horizon Baseline & Subtle Zenith Meridian Line (solid-color segments for universal Skia stability)
        drawLine(
          color = arcTrackColor.copy(alpha = arcTrackColor.alpha * 0.28f),
          start = Offset(0f, horizonY),
          end = Offset(xRise - 18.dp.toPx(), horizonY),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = arcTrackColor,
          start = Offset(xRise - 18.dp.toPx(), horizonY),
          end = Offset(xSet + 18.dp.toPx(), horizonY),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = arcTrackColor.copy(alpha = arcTrackColor.alpha * 0.28f),
          start = Offset(xSet + 18.dp.toPx(), horizonY),
          end = Offset(size.width, horizonY),
          strokeWidth = 1.dp.toPx(),
        )
        // Zenith dashed axis at solar noon
        drawLine(
          color = arcTrackColor.copy(alpha = 0.32f),
          start = Offset(xNoon, horizonY - aboveAmp),
          end = Offset(xNoon, horizonY + 4.dp.toPx()),
          strokeWidth = 0.9.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 5f), 0f),
        )

        // 4. Full 24h Sine Curve Path (Separated nicely above vs below horizon)
        val fullCurvePath = Path().apply {
          val start = wavePoint(0f)
          moveTo(start.x, start.y)
          val totalSteps = 96
          for (i in 1..totalSteps) {
            val pt = wavePoint(i / totalSteps.toFloat())
            lineTo(pt.x, pt.y)
          }
        }

        // Sub-horizon curve (clipped below horizonY)
        clipRect(left = 0f, top = horizonY, right = size.width, bottom = size.height) {
          drawPath(
            path = fullCurvePath,
            color = subHorizonTrack,
            style = Stroke(
              width = 1.5.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f),
            ),
          )
        }

        // Above-horizon daylight/moonlight base track (clipped above horizonY)
        clipRect(left = 0f, top = 0f, right = size.width, bottom = horizonY) {
          drawPath(
            path = fullCurvePath,
            color = arcTrackColor,
            style = Stroke(
              width = 1.7.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 8f), 0f),
            ),
          )
        }

        // 5. Golden-Hour Horizon Blooms & Active Celestial Trajectory
        val activeGlowColor = if (isDaytime) sunMid else primaryColor
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(sunMid.copy(alpha = if (glass.isDark) 0.30f else 0.24f), Color.Transparent),
            center = Offset(xRise, horizonY),
            radius = 16.dp.toPx(),
          ),
          radius = 16.dp.toPx(),
          center = Offset(xRise, horizonY),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(sunRim.copy(alpha = if (glass.isDark) 0.24f else 0.18f), Color.Transparent),
            center = Offset(xSet, horizonY),
            radius = 14.dp.toPx(),
          ),
          radius = 14.dp.toPx(),
          center = Offset(xSet, horizonY),
        )

        if (isDaytime) {
          // Traversed Solar Curve from Sunrise (0.25) -> sunU
          val sunTraversed = Path().apply {
            val steps = 40
            val p0 = wavePoint(0.25f)
            moveTo(p0.x, p0.y)
            for (i in 1..steps) {
              val u = 0.25f + (sunU - 0.25f) * (i / steps.toFloat())
              val pt = wavePoint(u)
              lineTo(pt.x, pt.y)
            }
          }
          drawPath(
            path = sunTraversed,
            color = sunMid.copy(alpha = 0.24f),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
          )
          drawPath(
            path = sunTraversed,
            brush = Brush.horizontalGradient(
              colors = listOf(sunRim, sunMid, sunCore),
              startX = xRise,
              endX = wavePoint(sunU).x.coerceAtLeast(xRise + 1f),
            ),
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
          )

          // Traveling solar energy pulse along traversed curve
          val pulseU = 0.25f + (sunU - 0.25f) * shimmerPhase
          val pulsePt = wavePoint(pulseU)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(sunCore.copy(alpha = 0.85f), Color.Transparent),
              center = pulsePt,
              radius = 6.dp.toPx(),
            ),
            radius = 6.dp.toPx(),
            center = pulsePt,
          )
        } else {
          // Nighttime: Show traversed Moon trajectory above horizon (xRise -> xSet mapped to nightArcProgress)
          val moonU = 0.25f + nightArcProgress * 0.50f
          val moonTraversed = Path().apply {
            val steps = 40
            val p0 = wavePoint(0.25f)
            moveTo(p0.x, p0.y)
            for (i in 1..steps) {
              val u = 0.25f + (moonU - 0.25f) * (i / steps.toFloat())
              val pt = wavePoint(u)
              lineTo(pt.x, pt.y)
            }
          }
          drawPath(
            path = moonTraversed,
            color = primaryColor.copy(alpha = 0.22f),
            style = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round),
          )
          drawPath(
            path = moonTraversed,
            brush = Brush.horizontalGradient(
              colors = listOf(primaryColor.copy(alpha = 0.6f), primaryColor, moonGold),
              startX = xRise,
              endX = wavePoint(moonU).x.coerceAtLeast(xRise + 1f),
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
          )

          // Sub-horizon solar ember path (showing sun traveling beneath horizon toward dawn)
          val sunSubPoint = wavePoint(sunU)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(sunRim.copy(alpha = 0.36f), Color.Transparent),
              center = sunSubPoint,
              radius = 14.dp.toPx(),
            ),
            radius = 14.dp.toPx(),
            center = sunSubPoint,
          )
          drawCircle(
            color = sunMid.copy(alpha = 0.72f),
            radius = 4.5.dp.toPx(),
            center = sunSubPoint,
          )
          drawCircle(
            color = sunCore.copy(alpha = 0.55f),
            radius = 2.dp.toPx(),
            center = sunSubPoint,
          )
        }

        // 6. Active Celestial Body + Vertical Elevation Guide
        val activeCenter = if (isDaytime) wavePoint(sunU) else wavePoint(0.25f + nightArcProgress * 0.50f)

        drawLine(
          color = activeGlowColor.copy(alpha = 0.28f),
          start = Offset(activeCenter.x, horizonY),
          end = activeCenter,
          strokeWidth = 0.9.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 4f), 0f),
        )
        drawCircle(
          color = activeGlowColor.copy(alpha = 0.85f),
          radius = 2.6.dp.toPx(),
          center = Offset(activeCenter.x, horizonY),
        )

        if (isDaytime) {
          // Pro Multi-Layer Solar Corona + Diffraction Spikes + Photosphere
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                sunMid.copy(alpha = 0.45f),
                sunRim.copy(alpha = 0.16f),
                Color.Transparent,
              ),
              center = activeCenter,
              radius = 28.dp.toPx() * sunPulse,
            ),
            radius = 28.dp.toPx() * sunPulse,
            center = activeCenter,
          )
          rotate(degrees = coronaRotation, pivot = activeCenter) {
            val rays = 14
            for (i in 0 until rays) {
              rotate(degrees = i * (360f / rays), pivot = activeCenter) {
                val innerR = 10.5.dp.toPx()
                val outerR = (if (i % 2 == 0) 20.5f else 16.5f).dp.toPx() * sunPulse
                drawLine(
                  brush = Brush.verticalGradient(
                    colors = listOf(sunMid.copy(alpha = 0.88f), Color.Transparent),
                    startY = activeCenter.y - innerR,
                    endY = activeCenter.y - outerR,
                  ),
                  start = Offset(activeCenter.x, activeCenter.y - innerR),
                  end = Offset(activeCenter.x, activeCenter.y - outerR),
                  strokeWidth = (if (i % 2 == 0) 2.1f else 1.2f).dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
          }
          rotate(degrees = counterRotation, pivot = activeCenter) {
            for (i in 0 until 8) {
              rotate(degrees = i * 45f, pivot = activeCenter) {
                drawLine(
                  color = sunCore.copy(alpha = 0.72f),
                  start = Offset(activeCenter.x, activeCenter.y - 9.8.dp.toPx()),
                  end = Offset(activeCenter.x, activeCenter.y - 13.8.dp.toPx()),
                  strokeWidth = 1.2.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
          }
          val sunR = 9.5.dp.toPx()
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(sunCore, sunMid, sunRim),
              center = Offset(activeCenter.x - sunR * 0.25f, activeCenter.y - sunR * 0.25f),
              radius = sunR * 1.35f,
            ),
            radius = sunR,
            center = activeCenter,
          )
          drawCircle(
            color = sunCore.copy(alpha = 0.80f),
            radius = sunR,
            center = activeCenter,
            style = Stroke(width = 0.9.dp.toPx()),
          )
        } else {
          // Pro Phase-Accurate Illuminated Moon Orb with Soft Lunar Halo & Glint
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(moonGold.copy(alpha = 0.42f), primaryColor.copy(alpha = 0.14f), Color.Transparent),
              center = activeCenter,
              radius = 22.dp.toPx() * sunPulse,
            ),
            radius = 22.dp.toPx() * sunPulse,
            center = activeCenter,
          )
          drawPhaseAccurateMoon(
            center = activeCenter,
            radius = 9.2.dp.toPx(),
            illuminationPercent = sunMoon.lunarIlluminationPercent,
            waxing = sunMoon.lunarAgeDays <= 14.8,
            litCenter = moonLit,
            litEdge = moonGold,
            darkFill = moonDark,
          )
          drawFourPointSparkle(
            center = Offset(activeCenter.x + 17.dp.toPx(), activeCenter.y - 13.dp.toPx()),
            arm = 2.8.dp.toPx() * sunPulse,
            color = moonGold.copy(alpha = 0.72f),
          )
        }

        // 7. Horizon Anchor Nodes (Sunrise & Sunset with soft atmospheric halos)
        val pinInner = if (glass.isDark) Color(0xFF0A1D15) else Color.White
        drawCircle(
          color = sunMid.copy(alpha = 0.24f),
          radius = 7.dp.toPx(),
          center = Offset(xRise, horizonY),
        )
        drawCircle(color = sunMid, radius = 4.2.dp.toPx(), center = Offset(xRise, horizonY))
        drawCircle(color = pinInner, radius = 1.7.dp.toPx(), center = Offset(xRise, horizonY))
        drawCircle(
          color = sunRim.copy(alpha = 0.20f),
          radius = 6.5.dp.toPx(),
          center = Offset(xSet, horizonY),
        )
        drawCircle(color = sunRim.copy(alpha = 0.85f), radius = 4.0.dp.toPx(), center = Offset(xSet, horizonY))
        drawCircle(color = pinInner, radius = 1.6.dp.toPx(), center = Offset(xSet, horizonY))
      }

      Spacer(Modifier.height(10.dp))

      // Recessed Liquid Glass Telemetry Dock
      GlassInnerCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CelestialMetricChip(
            label = "সূর্যোদয়",
            value = sunMoon.sunrise.formatBengaliTime(includePeriod = false),
            icon = Icons.Outlined.WbSunny,
            tint = glass.goldAccent,
            modifier = Modifier.weight(1f),
          )
          VerticalMetricDivider(glass.subtleDivider)
          CelestialMetricChip(
            label = "সূর্যাস্ত",
            value = sunMoon.sunset.formatBengaliTime(includePeriod = false),
            icon = Icons.Outlined.WbTwilight,
            tint = glass.goldAccent,
            modifier = Modifier.weight(1f),
          )
          VerticalMetricDivider(glass.subtleDivider)
          CelestialMetricChip(
            label = "চন্দ্রোদয়",
            value = sunMoon.moonrise?.formatBengaliTime(includePeriod = false) ?: "—",
            icon = Icons.Outlined.Bedtime,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          VerticalMetricDivider(glass.subtleDivider)
          CelestialMetricChip(
            label = "চন্দ্রাস্ত",
            value = sunMoon.moonset?.formatBengaliTime(includePeriod = false) ?: "—",
            icon = Icons.Outlined.Bedtime,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawFourPointSparkle(
  center: Offset,
  arm: Float,
  color: Color,
) {
  drawLine(
    color = color,
    start = Offset(center.x - arm, center.y),
    end = Offset(center.x + arm, center.y),
    strokeWidth = 1.1.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = color,
    start = Offset(center.x, center.y - arm),
    end = Offset(center.x, center.y + arm),
    strokeWidth = 1.1.dp.toPx(),
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawPhaseAccurateMoon(
  center: Offset,
  radius: Float,
  illuminationPercent: Int,
  waxing: Boolean,
  litCenter: Color,
  litEdge: Color,
  darkFill: Color,
) {
  val discPath = Path().apply {
    addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
  }
  clipPath(discPath) {
    drawCircle(color = darkFill, radius = radius, center = center)
    val litBrush = Brush.radialGradient(
      colors = listOf(litCenter, litEdge),
      center = Offset(center.x + (if (waxing) radius * 0.25f else -radius * 0.25f), center.y - radius * 0.2f),
      radius = radius * 1.4f,
    )
    if (illuminationPercent >= 96) {
      drawCircle(brush = litBrush, radius = radius, center = center)
    } else if (illuminationPercent > 4) {
      val phaseFraction = (illuminationPercent / 100f).coerceIn(0f, 1f)
      val xRadius = (radius * abs(cos(phaseFraction * Math.PI)).toFloat()).coerceAtLeast(0.5f)
      val path = Path()
      if (waxing) {
        path.arcTo(
          rect = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
          startAngleDegrees = -90f,
          sweepAngleDegrees = 180f,
          forceMoveTo = true,
        )
        val innerSweep = if (phaseFraction < 0.5f) -180f else 180f
        path.arcTo(
          rect = Rect(center.x - xRadius, center.y - radius, center.x + xRadius, center.y + radius),
          startAngleDegrees = 90f,
          sweepAngleDegrees = innerSweep,
          forceMoveTo = false,
        )
      } else {
        path.arcTo(
          rect = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
          startAngleDegrees = 90f,
          sweepAngleDegrees = 180f,
          forceMoveTo = true,
        )
        val innerSweep = if (phaseFraction < 0.5f) -180f else 180f
        path.arcTo(
          rect = Rect(center.x - xRadius, center.y - radius, center.x + xRadius, center.y + radius),
          startAngleDegrees = -90f,
          sweepAngleDegrees = innerSweep,
          forceMoveTo = false,
        )
      }
      path.close()
      drawPath(path = path, brush = litBrush, style = Fill)
    }
  }
  drawCircle(
    color = litCenter.copy(alpha = 0.55f),
    radius = radius,
    center = center,
    style = Stroke(width = 0.8.dp.toPx()),
  )
}

@Composable
private fun VerticalMetricDivider(color: Color) {
  Box(
    modifier = Modifier
      .width(0.75.dp)
      .fillMaxHeight()
      .padding(vertical = 3.dp)
      .background(color),
  )
}

@Composable
private fun CelestialMetricChip(
  label: String,
  value: String,
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(horizontal = 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint.copy(alpha = 0.88f),
        modifier = Modifier.size(11.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

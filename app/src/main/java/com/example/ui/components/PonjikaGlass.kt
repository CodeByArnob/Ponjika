package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPonjikaGlass
import kotlin.math.cos

/** Extra bottom padding so lists scroll cleanly past the floating iOS Liquid Glass capsule dock. */
val LocalLiquidDockInset = compositionLocalOf { 0.dp }

/**
 * iOS Liquid Glass Card with translucent refractive body, diagonal 3-stop specular rim catchlight,
 * subtle inner lens highlight, and curved top optical meniscus sheen.
 */
@Composable
fun FrostedGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  val shape = RoundedCornerShape(cornerRadius)

  val borderBrush = Brush.linearGradient(
    colorStops = arrayOf(
      0.0f to glass.liquidRimCatchlight,
      0.42f to glass.liquidRimMid,
      1.0f to glass.liquidRimBounce,
    ),
    start = Offset.Zero,
    end = Offset(980f, 980f),
  )

  val bodyBrush = Brush.linearGradient(
    colors = listOf(glass.glassFillTop, glass.glassFillBottom),
    start = Offset.Zero,
    end = Offset(820f, 1120f),
  )

  val containerModifier = modifier
    .drawBehind {
      drawRoundRect(
        color = glass.cardShadow.copy(alpha = if (glass.isDark) 0.34f else 0.10f),
        topLeft = Offset(0f, if (glass.isDark) 4.dp.toPx() else 2.dp.toPx()),
        size = size,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
      )
    }
    .clip(shape)
    .background(glass.liquidBaseTint)
    .let { mod ->
      if (onClick != null) mod.clickable(role = Role.Button, onClick = onClick) else mod
    }

  Box(modifier = containerModifier) {
    // Translucent liquid glass body + inner bevel sheen + curved upper meniscus specular reflection
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(bodyBrush)
        .drawWithContent {
          drawContent()
          // Soft top specular crescent wash
          drawRect(
            brush = Brush.verticalGradient(
              colors = listOf(glass.liquidSpecHighlight, Color.Transparent),
              startY = 0f,
              endY = (size.height * 0.24f).coerceAtMost(48.dp.toPx()),
            ),
          )
          // Subtle inner optical bevel catchlight
          val bevel = 1.4.dp.toPx()
          val innerR = (cornerRadius.toPx() - bevel).coerceAtLeast(4f)
          drawRoundRect(
            brush = Brush.verticalGradient(
              colors = listOf(
                glass.innerSheenTop.copy(alpha = if (glass.isDark) 0.48f else 0.72f),
                Color.Transparent,
              ),
              startY = 0f,
              endY = size.height * 0.45f,
            ),
            topLeft = Offset(bevel, bevel),
            size = Size((size.width - bevel * 2f).coerceAtLeast(1f), (size.height - bevel * 2f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(innerR, innerR),
            style = Stroke(width = 0.75.dp.toPx()),
          )
          // Crisp top meniscus catchlight rim
          drawLine(
            brush = Brush.horizontalGradient(
              colors = listOf(Color.Transparent, glass.innerSheenTop, Color.Transparent),
            ),
            start = Offset(cornerRadius.toPx() * 0.45f, 1.dp.toPx()),
            end = Offset(size.width - cornerRadius.toPx() * 0.45f, 1.dp.toPx()),
            strokeWidth = 1.3.dp.toPx(),
          )
        }
    )
    // 3-stop diagonal refractive glass edge
    Box(
      modifier = Modifier
        .matchParentSize()
        .border(width = 1.05.dp, brush = borderBrush, shape = shape)
    )
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
      Box(
        modifier = Modifier.padding(contentPadding),
        content = content,
      )
    }
  }
}

/**
 * Recessed Liquid Glass Inner Surface for nested tiles & modal sections.
 */
@Composable
fun GlassInnerCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 15.dp,
  contentPadding: PaddingValues = PaddingValues(12.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalPonjikaGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  val rimBrush = Brush.linearGradient(
    colors = listOf(glass.liquidRimCatchlight.copy(alpha = 0.72f), glass.tileBorder, glass.liquidRimBounce.copy(alpha = 0.50f)),
    start = Offset.Zero,
    end = Offset(500f, 500f),
  )

  val containerModifier = modifier
    .clip(shape)
    .background(glass.tileSurface)
    .border(width = 0.85.dp, brush = rimBrush, shape = shape)
    .let { mod ->
      if (onClick != null) mod.clickable(role = Role.Button, onClick = onClick) else mod
    }

  CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
    Box(
      modifier = containerModifier.padding(contentPadding),
      content = content,
    )
  }
}

@Composable
fun PonjikaPageHeader(
  titleBn: String,
  subtitleBn: String,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 2.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = titleBn,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = subtitleBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (trailing != null) {
      Spacer(Modifier.width(8.dp))
      trailing()
    }
  }
}

@Composable
fun GlassPillBadge(
  text: String,
  containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val rimBrush = Brush.linearGradient(
    colors = listOf(
      if (glass.isDark) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.85f),
      contentColor.copy(alpha = if (glass.isDark) 0.28f else 0.18f),
    ),
    start = Offset.Zero,
    end = Offset(220f, 120f),
  )
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor.copy(alpha = if (glass.isDark) 0.78f else 0.86f),
    contentColor = contentColor,
    border = BorderStroke(width = 0.85.dp, brush = rimBrush),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(5.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SectionHeader(
  titleBn: String,
  subtitleBn: String? = null,
  icon: ImageVector? = null,
  trailing: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.65f else 0.82f))
          .border(0.8.dp, glass.liquidRimCatchlight.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(Modifier.width(10.dp))
    }
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
      Text(
        text = titleBn,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (!subtitleBn.isNullOrBlank()) {
        Text(
          text = subtitleBn,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (trailing != null) {
      Spacer(Modifier.width(6.dp))
      trailing()
    }
  }
}

@Composable
fun MiniPanchangTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  accentColor: Color? = null,
  icon: ImageVector? = null,
  onClick: (() -> Unit)? = null,
) {
  val glass = LocalPonjikaGlass.current
  val shape = RoundedCornerShape(15.dp)
  val effectiveAccent = accentColor ?: MaterialTheme.colorScheme.primary

  val rimBrush = Brush.linearGradient(
    colors = listOf(glass.liquidRimCatchlight.copy(alpha = 0.65f), glass.tileBorder),
    start = Offset.Zero,
    end = Offset(400f, 400f),
  )

  val tileModifier = modifier
    .clip(shape)
    .background(glass.tileSurface)
    .border(width = 0.85.dp, brush = rimBrush, shape = shape)
    .let { if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it }
    .padding(horizontal = 12.dp, vertical = 10.dp)

  Column(
    modifier = tileModifier,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = effectiveAccent,
          modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      color = if (accentColor != null) effectiveAccent else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun PonjikaEmptyState(
  titleBn: String,
  descriptionBn: String,
  modifier: Modifier = Modifier,
  icon: ImageVector = Icons.Outlined.Inbox,
  actionLabelBn: String? = null,
  onAction: (() -> Unit)? = null,
) {
  FrostedGlassCard(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 22.dp, horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(54.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
      }
      Text(
        text = titleBn,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = descriptionBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabelBn != null && onAction != null) {
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
          onClick = onAction,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.defaultMinSize(minHeight = 44.dp),
        ) {
          Text(actionLabelBn)
        }
      }
    }
  }
}

@Composable
fun PonjikaLoadingView(
  messageBn: String = "তথ্য লোড হচ্ছে...",
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val alpha by infiniteTransition.animateFloat(
    initialValue = 0.55f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "alpha",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CircularProgressIndicator(
      modifier = Modifier.size(30.dp),
      strokeWidth = 2.8.dp,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = messageBn,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
    )
  }
}

@Composable
fun PonjikaErrorView(
  errorMessageBn: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FrostedGlassCard(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = errorMessageBn,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      IconButton(
        onClick = onRetry,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Refresh,
          contentDescription = "পুনরায় চেষ্টা করুন",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun LunarPhaseOrb(
  tithiNumber: Int,
  illuminationPercent: Int,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val litCenter = if (glass.isDark) Color(0xFFFFFBE8) else Color(0xFFFFFEF6)
  val litEdge = if (glass.isDark) Color(0xFFF2D583) else Color(0xFFE5BA56)
  val darkBase = if (glass.isDark) Color(0xFF1A352A) else Color(0xFFDCE8E0)
  val darkShadow = if (glass.isDark) Color(0xFF10221C) else Color(0xFFB7CBC0)
  val rimColor = if (glass.isDark) Color(0x459EEFD0) else Color(0x300F5C3A)
  val haloColor = if (glass.isDark) Color(0x28FFEBA8) else Color(0x22EAB949)
  val waxing = tithiNumber <= 15

  Canvas(modifier = modifier) {
    val r = size.minDimension * 0.43f
    val center = Offset(size.width / 2f, size.height / 2f)

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(haloColor, Color.Transparent),
        center = center,
        radius = r * 1.38f,
      ),
      radius = r * 1.38f,
      center = center,
    )

    val discPath = Path().apply {
      addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
    }

    clipPath(discPath) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(darkBase, darkShadow),
          center = Offset(center.x - r * 0.22f, center.y - r * 0.22f),
          radius = r * 1.4f,
        ),
        radius = r,
        center = center,
      )

      drawCircle(
        color = Color.Black.copy(alpha = if (glass.isDark) 0.10f else 0.035f),
        radius = r * 0.26f,
        center = Offset(center.x - r * 0.25f, center.y - r * 0.14f),
      )
      drawCircle(
        color = Color.Black.copy(alpha = if (glass.isDark) 0.08f else 0.028f),
        radius = r * 0.18f,
        center = Offset(center.x + r * 0.12f, center.y + r * 0.24f),
      )

      val litBrush = Brush.radialGradient(
        colors = listOf(litCenter, litEdge),
        center = Offset(center.x + (if (waxing) r * 0.24f else -r * 0.24f), center.y - r * 0.18f),
        radius = r * 1.35f,
      )

      if (illuminationPercent >= 96 || tithiNumber == 15) {
        drawCircle(brush = litBrush, radius = r, center = center)
      } else if (illuminationPercent > 4 && tithiNumber != 30) {
        val phaseFraction = (illuminationPercent / 100f).coerceIn(0f, 1f)
        val xRadius = (r * kotlin.math.abs(cos(phaseFraction * Math.PI)).toFloat()).coerceAtLeast(0.5f)
        val path = Path()
        if (waxing) {
          path.arcTo(
            rect = Rect(center.x - r, center.y - r, center.x + r, center.y + r),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = true,
          )
          val innerSweep = if (phaseFraction < 0.5f) -180f else 180f
          path.arcTo(
            rect = Rect(center.x - xRadius, center.y - r, center.x + xRadius, center.y + r),
            startAngleDegrees = 90f,
            sweepAngleDegrees = innerSweep,
            forceMoveTo = false,
          )
        } else {
          path.arcTo(
            rect = Rect(center.x - r, center.y - r, center.x + r, center.y + r),
            startAngleDegrees = 90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = true,
          )
          val innerSweep = if (phaseFraction < 0.5f) -180f else 180f
          path.arcTo(
            rect = Rect(center.x - xRadius, center.y - r, center.x + xRadius, center.y + r),
            startAngleDegrees = -90f,
            sweepAngleDegrees = innerSweep,
            forceMoveTo = false,
          )
        }
        path.close()
        drawPath(path = path, brush = litBrush, style = Fill)
      }
    }

    drawCircle(color = rimColor, radius = r, center = center, style = Stroke(width = 0.75.dp.toPx()))
  }
}

/**
 * Shared dock-aware [PaddingValues] so scrollable lists glide smoothly beneath the floating
 * Liquid Glass dock while still clearing it cleanly at the end of scroll.
 */
@Composable
fun ponjikaDockContentPadding(
  horizontal: Dp = 16.dp,
  top: Dp = 16.dp,
  bottomExtra: Dp = 16.dp,
): PaddingValues = PaddingValues(
  start = horizontal,
  top = top,
  end = horizontal,
  bottom = bottomExtra + LocalLiquidDockInset.current,
)

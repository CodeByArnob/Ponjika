package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AnimationQuality
import com.example.domain.model.BengaliSeason
import com.example.ui.BengaliSpotlightFilter
import com.example.ui.CalendarDayCell
import com.example.ui.season.SeasonalBackdropContainer
import com.example.ui.theme.LocalPonjikaGlass

val CalmMotionEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

/**
 * Shared symmetrical seasonal Liquid Glass calendar header used identically by both the
 * Bengali and Gregorian calendar tabs so switching between them feels cohesive and seamless.
 */
@Composable
fun LiquidCalendarHeaderCard(
  titleText: String,
  subtitleText: String,
  season: BengaliSeason,
  spotlightFilter: BengaliSpotlightFilter,
  animationQuality: AnimationQuality,
  reducedMotion: Boolean,
  prevButtonTag: String,
  nextButtonTag: String,
  pickerTriggerTag: String,
  todayButtonTag: String,
  filterTagPrefix: String,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onOpenPicker: () -> Unit,
  onSelectSpotlight: (BengaliSpotlightFilter) -> Unit,
  onJumpToday: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val headerShape = RoundedCornerShape(22.dp)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .drawWithContent {
        drawContent()
        drawLine(
          brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, glass.innerSheenTop, Color.Transparent),
          ),
          start = Offset(20.dp.toPx(), 1.dp.toPx()),
          end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
          strokeWidth = 1.25.dp.toPx(),
        )
      },
    shape = headerShape,
    border = BorderStroke(
      width = 1.05.dp,
      brush = Brush.linearGradient(
        colorStops = arrayOf(
          0.0f to glass.liquidRimCatchlight,
          0.45f to glass.liquidRimMid,
          1.0f to glass.liquidRimBounce,
        ),
        start = Offset.Zero,
        end = Offset(950f, 500f),
      ),
    ),
    color = glass.liquidBaseTint,
  ) {
    SeasonalBackdropContainer(
      season = season,
      animationQuality = animationQuality,
      reducedMotion = reducedMotion,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = onPrevMonth,
            modifier = Modifier
              .size(44.dp)
              .testTag(prevButtonTag),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
              contentDescription = "পূর্ববর্তী মাস",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenPicker)
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag(pickerTriggerTag),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
            Text(
              text = subtitleText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = onNextMonth,
            modifier = Modifier
              .size(44.dp)
              .testTag(nextButtonTag),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
              contentDescription = "পরবর্তী মাস",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Uniform symmetrical filter + today capsule bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(50),
            color = glass.tileSurface,
            border = BorderStroke(0.85.dp, glass.tileBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              BengaliSpotlightFilter.entries.forEach { filter ->
                val selected = spotlightFilter == filter
                val pillTarget = when {
                  selected && glass.isDark -> Color(0xFF1A5F46)
                  selected -> MaterialTheme.colorScheme.primaryContainer
                  else -> Color.Transparent
                }
                val pillBg by animateColorAsState(
                  targetValue = pillTarget,
                  animationSpec = tween(200, easing = CalmMotionEase),
                  label = "filter_pill_${filter.name}",
                )
                val pillText by animateColorAsState(
                  targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                  animationSpec = tween(200, easing = CalmMotionEase),
                  label = "filter_text_${filter.name}",
                )
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(pillBg)
                    .let { m ->
                      if (selected) {
                        m.border(
                          width = 0.85.dp,
                          color = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.55f else 0.35f),
                          shape = RoundedCornerShape(50),
                        )
                      } else {
                        m
                      }
                    }
                    .clickable { onSelectSpotlight(filter) }
                    .padding(horizontal = 8.dp, vertical = 7.dp)
                    .testTag("${filterTagPrefix}_${filter.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = filter.labelBn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = pillText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          Surface(
            onClick = onJumpToday,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag(todayButtonTag),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Today, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text(
                text = "আজ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Shared crisp high-contrast day cell for both Bengali and Gregorian calendar grids.
 */
@Composable
fun LiquidCalendarDayCell(
  cell: CalendarDayCell,
  primaryText: String,
  secondaryText: String,
  secondaryColor: Color,
  cellTag: String,
  dimmed: Boolean,
  aspectRatio: Float = 0.78f,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalPonjikaGlass.current
  val defaultBg = if (glass.isDark) Color(0x520E281F) else glass.tileSurface
  val bgColor by animateColorAsState(
    targetValue = when {
      cell.isToday -> MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.28f else 0.16f)
      cell.isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.isDark) 0.85f else 0.88f)
      else -> defaultBg
    },
    animationSpec = tween(180, easing = CalmMotionEase),
    label = "cal_cell_bg_$cellTag",
  )
  val targetAlpha by animateFloatAsState(
    targetValue = if (dimmed) 0.34f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "cal_cell_alpha_$cellTag",
  )
  val borderStroke = when {
    cell.isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    cell.isSelected -> BorderStroke(1.25.dp, MaterialTheme.colorScheme.secondary)
    else -> BorderStroke(0.85.dp, glass.tileBorder)
  }

  Surface(
    onClick = onClick,
    modifier = modifier
      .aspectRatio(aspectRatio)
      .alpha(targetAlpha)
      .testTag(cellTag),
    shape = RoundedCornerShape(11.dp),
    color = bgColor,
    border = borderStroke,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(vertical = 4.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (cell.isPurnima) {
          Box(Modifier.size(5.dp).clip(CircleShape).background(glass.goldAccent))
        } else if (cell.isAmavasya) {
          Box(
            Modifier
              .size(5.dp)
              .clip(CircleShape)
              .border(1.2.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
          )
        }
        if (cell.isEkadashi || cell.festivals.isNotEmpty()) {
          Box(Modifier.size(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
        if (cell.holidays.isNotEmpty()) {
          Box(Modifier.size(5.dp).clip(CircleShape).background(glass.inauspiciousTint))
        }
      }

      Text(
        text = primaryText,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.8.sp, lineHeight = 19.sp),
        fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.SemiBold,
        color = if (cell.holidays.isNotEmpty()) glass.inauspiciousTint else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )

      Text(
        text = secondaryText,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.8.sp, lineHeight = 12.sp),
        fontWeight = FontWeight.Medium,
        color = secondaryColor,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
      )
    }
  }
}

/**
 * Synchronized legend row placed below both Bengali and Gregorian 7-column calendar grids.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SynchronizedCalendarLegendRow(modifier: Modifier = Modifier) {
  val glass = LocalPonjikaGlass.current
  FlowRow(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    CalendarLegendItem(color = glass.goldAccent, label = "পূর্ণিমা", filled = true)
    CalendarLegendItem(color = MaterialTheme.colorScheme.onSurface, label = "অমাবস্যা", filled = false)
    CalendarLegendItem(color = MaterialTheme.colorScheme.primary, label = "উৎসব/একাদশী", filled = true)
    CalendarLegendItem(color = glass.inauspiciousTint, label = "সরকারি ছুটি", filled = true)
  }
}

@Composable
private fun CalendarLegendItem(color: Color, label: String, filled: Boolean) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (filled) {
      Box(Modifier.size(7.dp).clip(CircleShape).background(color))
    } else {
      Box(Modifier.size(7.dp).clip(CircleShape).border(1.5.dp, color, CircleShape))
    }
    Spacer(Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

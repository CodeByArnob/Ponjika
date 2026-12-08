package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.BengaliFontOption
import com.example.domain.model.ThemePreference

private val PonjikaLightColorScheme = lightColorScheme(
  primary = EmeraldBalancedLight,
  onPrimary = Color.White,
  primaryContainer = MintContainerLight,
  onPrimaryContainer = SageInkPrimaryLight,
  secondary = EmeraldSecondaryLight,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFDDF2E5),
  onSecondaryContainer = SageInkPrimaryLight,
  tertiary = ChandanGoldLight,
  onTertiary = Color.White,
  tertiaryContainer = ChandanContainerLight,
  onTertiaryContainer = Color(0xFF382200),
  background = PorcelainSurfaceLight,
  onBackground = SageInkPrimaryLight,
  // Opaque porcelain surface so dialogs, sheets, and menus never bleed background text
  surface = Color(0xFFF8FCF9),
  onSurface = SageInkPrimaryLight,
  surfaceVariant = Color(0xFFE7F1EA),
  onSurfaceVariant = SageInkSecondaryLight,
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFF5FAF6),
  surfaceContainer = Color(0xFFEEF6F0),
  surfaceContainerHigh = Color(0xFFE5EFE8),
  surfaceContainerHighest = Color(0xFFD9E6DD),
  outline = Color(0x5C0A4F30),
  outlineVariant = Color(0x2E0A4F30),
  error = SemanticErrorLight,
  onError = Color.White,
  errorContainer = Color(0xFFFDECEA),
  onErrorContainer = Color(0xFF6B140E),
)

private val PonjikaDarkColorScheme = darkColorScheme(
  primary = JadeGlow,
  onPrimary = Color(0xFF042B1E),
  primaryContainer = EmeraldDeep,
  onPrimaryContainer = MintMist,
  secondary = Color(0xFF9DE0C4),
  onSecondary = Color(0xFF0A2B1F),
  secondaryContainer = Color(0xFF163E2F),
  onSecondaryContainer = Color(0xFFD6F6E9),
  tertiary = ChandanGoldDark,
  onTertiary = Color(0xFF3B2600),
  tertiaryContainer = ChandanContainerDark,
  onTertiaryContainer = Color(0xFFFFE5BA),
  background = NocturnalMossDark,
  onBackground = DarkInkPrimary,
  surface = EmeraldSurfaceDark,
  onSurface = DarkInkPrimary,
  surfaceVariant = EmeraldElevatedDark,
  onSurfaceVariant = DarkInkSecondary,
  surfaceContainerLowest = Color(0xFF040A07),
  surfaceContainerLow = Color(0xFF091712),
  surfaceContainer = Color(0xFF0E221B),
  surfaceContainerHigh = Color(0xFF152D24),
  surfaceContainerHighest = Color(0xFF1E3A30),
  outline = Color(0xFF427F65),
  outlineVariant = Color(0xFF234D3C),
  error = SemanticErrorDark,
  onError = Color(0xFF530E0A),
  errorContainer = Color(0xFF3E1310),
  onErrorContainer = Color(0xFFFFD6D2),
)

private val PonjikaShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

val LocalPonjikaGlass = staticCompositionLocalOf { DarkGlassPalette }

@Composable
fun PonjikaTheme(
  themePreference: ThemePreference = ThemePreference.SYSTEM,
  bengaliFont: BengaliFontOption = BengaliFontOption.NOTO_SANS_BENGALI,
  fontScale: Float = 1.0f,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark = when (themePreference) {
    ThemePreference.SYSTEM -> systemDark
    ThemePreference.LIGHT -> false
    ThemePreference.DARK -> true
  }

  val colorScheme = if (isDark) PonjikaDarkColorScheme else PonjikaLightColorScheme
  val glassPalette = if (isDark) DarkGlassPalette else LightGlassPalette
  val typography = buildPonjikaTypography(bengaliFont, fontScale)

  CompositionLocalProvider(LocalPonjikaGlass provides glassPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = PonjikaShapes,
    ) {
      CompositionLocalProvider(
        LocalContentColor provides colorScheme.onBackground,
        content = content,
      )
    }
  }
}

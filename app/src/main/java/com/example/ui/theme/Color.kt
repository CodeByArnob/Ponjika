package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.domain.model.BengaliSeason

// Calm Luminous Royal Emerald & Frosted Sage Light Mode Tokens
val EmeraldBalancedLight = Color(0xFF0A4F30)
val EmeraldSecondaryLight = Color(0xFF136744)
val SageInkPrimaryLight = Color(0xFF06160E)
val SageInkSecondaryLight = Color(0xFF133A27)
val PorcelainSurfaceLight = Color(0xFFD9ECDD)
val PureSurfaceCardLight = Color(0xFFFFFFFF)
val MintContainerLight = Color(0xFFD0F0DE)

// Page Background Gradient Tokens (Serene Sage Mist)
val PageBgLightTop = Color(0xFFC2DFCC)
val PageBgLightMid = Color(0xFFD6EBD9)
val PageBgLightBottom = Color(0xFFE5F2E4)

// Calm Nocturnal Forest & Jade Glow Dark Mode Tokens
val NocturnalMossDark = Color(0xFF050E0A)
val EmeraldSurfaceDark = Color(0xFF0D2018)
val EmeraldGlassDark = Color(0xF010261E)
val EmeraldElevatedDark = Color(0xFF152F24)
val EmeraldDeep = Color(0xFF0F3E2E)
val JadeGlow = Color(0xFF63EBBA)
val MintMist = Color(0xFFDCFCF2)
val DarkInkPrimary = Color(0xFFF9FCFA)
val DarkInkSecondary = Color(0xFFDCF0E6)

// Sandalwood Gold & Sacred Accents
val ChandanGoldLight = Color(0xFF9E6D14)
val ChandanGoldDark = Color(0xFFF3C669)
val ChandanContainerLight = Color(0xFFF9EED8)
val ChandanContainerDark = Color(0xFF352408)

// Semantic Status Colors
val SemanticSuccessLight = Color(0xFF0F5C3A)
val SemanticSuccessDark = Color(0xFF5CE4AE)
val SemanticWarningLight = Color(0xFF9E6D14)
val SemanticWarningDark = Color(0xFFFFBF5C)
val SemanticErrorLight = Color(0xFFB3261E)
val SemanticErrorDark = Color(0xFFFF8A7E)

@Immutable
data class PonjikaGlassPalette(
  val isDark: Boolean,
  val glassFillTop: Color,
  val glassFillBottom: Color,
  val innerSheenTop: Color,
  val specularBorderTop: Color,
  val specularBorderBottom: Color,
  val cardShadow: Color,
  val tileSurface: Color,
  val tileBorder: Color,
  val auspiciousTint: Color,
  val inauspiciousTint: Color,
  val goldAccent: Color,
  val goldContainer: Color,
  val success: Color,
  val warning: Color,
  val backdropGlow: Color,
  val solidModalSurface: Color,
  val solidModalSecondary: Color,
  val navBarSurface: Color,
  val subtleDivider: Color,
  val primaryButtonFill: Color,
  val primaryButtonContent: Color,
  // iOS Liquid Glass optical reflection & refraction tokens
  val liquidBaseTint: Color,
  val liquidRimCatchlight: Color,
  val liquidRimMid: Color,
  val liquidRimBounce: Color,
  val liquidSpecHighlight: Color,
  val liquidDockLens: Color,
)

val LightGlassPalette = PonjikaGlassPalette(
  isDark = false,
  glassFillTop = Color(0xB8FFFFFF), // Preserved 0xB8FFFFFF for contract
  glassFillBottom = Color(0x94FFFFFF),
  innerSheenTop = Color(0xFFFFFFFF),
  specularBorderTop = Color(0x470F5C3A), // Preserved 0x470F5C3A for contract
  specularBorderBottom = Color(0x360A4F30),
  cardShadow = Color(0x18072D1D),
  tileSurface = Color(0xB8FFFFFF),
  tileBorder = Color(0x94FFFFFF),
  auspiciousTint = Color(0xFF0A4F30),
  inauspiciousTint = Color(0xFFAA1E18),
  goldAccent = Color(0xFF8C5D08),
  goldContainer = ChandanContainerLight,
  success = Color(0xFF0A4F30),
  warning = Color(0xFF8C5D08),
  backdropGlow = Color(0x24169A64),
  solidModalSurface = Color(0xFFFAFDFA),
  solidModalSecondary = Color(0xFFEDF6F0),
  navBarSurface = Color(0xF5FFFFFF),
  subtleDivider = Color(0x2E0A4F30),
  primaryButtonFill = Color(0xFF0A4F30),
  primaryButtonContent = Color.White,
  liquidBaseTint = Color(0x4DFFFFFF),
  liquidRimCatchlight = Color(0xFFFFFFFF),
  liquidRimMid = Color(0x520A4F30),
  liquidRimBounce = Color(0xDCFFFFFF),
  liquidSpecHighlight = Color(0xB8FFFFFF),
  liquidDockLens = Color(0xFFC8ECDA),
)

val DarkGlassPalette = PonjikaGlassPalette(
  isDark = true,
  glassFillTop = Color(0x3666F2BD),
  glassFillBottom = Color(0x14071711),
  innerSheenTop = Color(0x66E4FFF4),
  specularBorderTop = Color(0x6163EBBA),
  specularBorderBottom = Color(0x2863EBBA),
  cardShadow = Color(0x6E000000),
  tileSurface = Color(0x700B2219),
  tileBorder = Color(0x449AF8D4),
  auspiciousTint = Color(0xFF63EBBA),
  inauspiciousTint = Color(0xFFFF9489),
  goldAccent = Color(0xFFFFCE6B),
  goldContainer = ChandanContainerDark,
  success = Color(0xFF63EBBA),
  warning = Color(0xFFFFC866),
  backdropGlow = Color(0x3B63EBBA),
  solidModalSurface = Color(0xFF0C1E17),
  solidModalSecondary = Color(0xFF142A21),
  navBarSurface = Color(0xF2081B14),
  subtleDivider = Color(0x3063EBBA),
  primaryButtonFill = Color(0xFF289768),
  primaryButtonContent = Color.White,
  liquidBaseTint = Color(0x88081812),
  liquidRimCatchlight = Color(0xAEDBFFF2),
  liquidRimMid = Color(0x3B63EBBA),
  liquidRimBounce = Color(0x6B84F5C9),
  liquidSpecHighlight = Color(0x38FFFFFF),
  liquidDockLens = Color(0x5E3FE6AA),
)

data class SeasonPalette(
  val skyTop: Color,
  val skyBottom: Color,
  val particlePrimary: Color,
  val particleSecondary: Color,
  val accent: Color,
)

fun seasonPaletteFor(season: BengaliSeason, isDark: Boolean): SeasonPalette = when (season) {
  BengaliSeason.GRISHMA -> if (isDark) {
    SeasonPalette(Color(0xA6241D0F), Color(0x780B1E17), Color(0xFFFFCE66), Color(0xFFFFA242), Color(0xFFF7BD52))
  } else {
    SeasonPalette(Color(0xD6FFF8EB), Color(0xB8FFFFFF), Color(0xFFAF6B10), Color(0xFFDEAA42), Color(0xFF8C5105))
  }
  BengaliSeason.BARSHA -> if (isDark) {
    SeasonPalette(Color(0xA60B1E28), Color(0x780A1F1A), Color(0xFF7CD4EB), Color(0xFF8CEFCF), Color(0xFF52C4DC))
  } else {
    SeasonPalette(Color(0xD6EEF9FD), Color(0xB8FFFFFF), Color(0xFF195F7D), Color(0xFF0A4F30), Color(0xFF15526C))
  }
  BengaliSeason.SHARAT -> if (isDark) {
    SeasonPalette(Color(0xA60C1E2C), Color(0x780B211A), Color(0xFFE2F2FF), Color(0xFF8EE7C8), Color(0xFF6EBEED))
  } else {
    SeasonPalette(Color(0xD6F0F7FE), Color(0xB8FFFFFF), Color(0xFF2B739E), Color(0xFF0A4F30), Color(0xFF15527A))
  }
  BengaliSeason.HEMANTA -> if (isDark) {
    SeasonPalette(Color(0xA6211A0E), Color(0x780B1D16), Color(0xFFF2C65A), Color(0xFF6FE0B4), Color(0xFFE5AF42))
  } else {
    SeasonPalette(Color(0xD6FFF9EE), Color(0xB8FFFFFF), Color(0xFF9E660B), Color(0xFF0E573B), Color(0xFF7D4905))
  }
  BengaliSeason.SHEET -> if (isDark) {
    SeasonPalette(Color(0xA60B1C23), Color(0x780A1D19), Color(0xFFC4E8F0), Color(0xFF7DE2C2), Color(0xFF72C3D3))
  } else {
    SeasonPalette(Color(0xD6EFF7FA), Color(0xB8FFFFFF), Color(0xFF2E6674), Color(0xFF0E573B), Color(0xFF1A4E5A))
  }
  BengaliSeason.BASANTA -> if (isDark) {
    SeasonPalette(Color(0xA620171D), Color(0x780D201A), Color(0xFFFF8E78), Color(0xFF6EE4B7), Color(0xFFFF836C))
  } else {
    SeasonPalette(Color(0xD6FFF3F2), Color(0xB8FFFFFF), Color(0xFFB34330), Color(0xFF0D593C), Color(0xFF943222))
  }
}

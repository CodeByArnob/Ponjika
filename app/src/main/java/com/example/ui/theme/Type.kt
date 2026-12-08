package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BengaliFontOption

val PlusJakartaSansFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

val NotoSansBengaliFamily = FontFamily(
  Font(R.font.noto_sans_bengali, FontWeight.Normal),
  Font(R.font.noto_sans_bengali_medium, FontWeight.Medium),
  Font(R.font.noto_sans_bengali_semibold, FontWeight.SemiBold),
  Font(R.font.noto_sans_bengali_bold, FontWeight.Bold),
)

val HindSiliguriFamily = FontFamily(
  Font(R.font.hind_siliguri, FontWeight.Normal),
  Font(R.font.hind_siliguri_medium, FontWeight.Medium),
  Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
  Font(R.font.hind_siliguri_bold, FontWeight.Bold),
)

val NotoSerifBengaliFamily = FontFamily(
  Font(R.font.noto_serif_bengali, FontWeight.Normal),
  Font(R.font.noto_serif_bengali_medium, FontWeight.Medium),
  Font(R.font.noto_serif_bengali_semibold, FontWeight.SemiBold),
  Font(R.font.noto_serif_bengali_bold, FontWeight.Bold),
)

fun fontFamilyFor(option: BengaliFontOption): FontFamily = when (option) {
  BengaliFontOption.NOTO_SANS_BENGALI -> NotoSansBengaliFamily
  BengaliFontOption.HIND_SILIGURI -> HindSiliguriFamily
  BengaliFontOption.NOTO_SERIF_BENGALI -> NotoSerifBengaliFamily
}

private val CalmPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val CalmLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.None,
)

fun buildPonjikaTypography(
  bengaliFont: BengaliFontOption,
  fontScale: Float,
): Typography {
  val bnFamily = fontFamilyFor(bengaliFont)
  val s = fontScale.coerceIn(0.85f, 1.3f)

  fun style(
    weight: FontWeight,
    sizeSp: Float,
    lineHeightMultiplier: Float = 1.4f,
    trackingSp: Float = 0f,
  ) = TextStyle(
    fontFamily = bnFamily,
    fontWeight = weight,
    fontSize = (sizeSp * s).sp,
    lineHeight = (sizeSp * lineHeightMultiplier * s).sp,
    letterSpacing = trackingSp.sp,
    platformStyle = CalmPlatformStyle,
    lineHeightStyle = CalmLineHeightStyle,
  )

  return Typography(
    displayLarge = style(FontWeight.Bold, 31f, 1.28f, -0.2f),
    displayMedium = style(FontWeight.Bold, 25f, 1.30f, -0.1f),
    displaySmall = style(FontWeight.Bold, 21f, 1.34f, 0f),
    headlineLarge = style(FontWeight.Bold, 23f, 1.32f, -0.1f),
    headlineMedium = style(FontWeight.Bold, 19.5f, 1.35f, 0f),
    headlineSmall = style(FontWeight.SemiBold, 17.5f, 1.36f, 0f),
    titleLarge = style(FontWeight.Bold, 17.5f, 1.36f, 0f),
    titleMedium = style(FontWeight.SemiBold, 15.5f, 1.38f, 0.05f),
    titleSmall = style(FontWeight.SemiBold, 14f, 1.38f, 0.05f),
    bodyLarge = style(FontWeight.Normal, 15.2f, 1.48f, 0.08f),
    bodyMedium = style(FontWeight.Normal, 14f, 1.44f, 0.08f),
    bodySmall = style(FontWeight.Medium, 12.8f, 1.40f, 0.10f),
    labelLarge = style(FontWeight.SemiBold, 13.4f, 1.35f, 0.08f),
    labelMedium = style(FontWeight.SemiBold, 12.2f, 1.34f, 0.10f),
    labelSmall = style(FontWeight.Medium, 11.4f, 1.32f, 0.10f),
  )
}

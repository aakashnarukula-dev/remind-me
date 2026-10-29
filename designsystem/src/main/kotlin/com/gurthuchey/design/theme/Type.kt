package com.gurthuchey.design.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.gurthuchey.design.R

@OptIn(ExperimentalTextApi::class)
private fun robotoFlex(weight: FontWeight) = Font(
    resId = R.font.roboto_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val RobotoFlex = FontFamily(
    robotoFlex(FontWeight.Normal),
    robotoFlex(FontWeight.Medium),
    robotoFlex(FontWeight.SemiBold),
    robotoFlex(FontWeight.Bold),
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Float) = TextStyle(
    fontFamily = RobotoFlex,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

/** Material 3 type scale, every style on Roboto Flex. */
val RemindMeTypography = Typography(
    displayLarge = style(57, 64, FontWeight.Normal, -0.25f),
    displayMedium = style(45, 52, FontWeight.Normal, 0f),
    displaySmall = style(36, 44, FontWeight.Normal, 0f),
    headlineLarge = style(32, 40, FontWeight.Normal, 0f),
    headlineMedium = style(28, 36, FontWeight.Normal, 0f),
    headlineSmall = style(24, 32, FontWeight.Normal, 0f),
    titleLarge = style(22, 28, FontWeight.Normal, 0f),
    titleMedium = style(16, 24, FontWeight.Medium, 0.15f),
    titleSmall = style(14, 20, FontWeight.Medium, 0.1f),
    bodyLarge = style(16, 24, FontWeight.Normal, 0.5f),
    bodyMedium = style(14, 20, FontWeight.Normal, 0.25f),
    bodySmall = style(12, 16, FontWeight.Normal, 0.4f),
    labelLarge = style(14, 20, FontWeight.Medium, 0.1f),
    labelMedium = style(12, 16, FontWeight.Medium, 0.5f),
    labelSmall = style(11, 16, FontWeight.Medium, 0.5f),
)

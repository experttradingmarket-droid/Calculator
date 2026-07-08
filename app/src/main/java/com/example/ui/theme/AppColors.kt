package com.example.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val background: Color,
    val display: Color,
    val buttonDefault: Color,
    val buttonSecondary: Color,
    val buttonAccent: Color,
    val buttonSci: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textHeader: Color,
    val textButtonSecondary: Color,
    val textButtonAccent: Color
)

val BentoColors = AppColors(
    background = BentoBackground,
    display = BentoDisplay,
    buttonDefault = BentoButtonDefault,
    buttonSecondary = BentoButtonSecondary,
    buttonAccent = BentoButtonAccent,
    buttonSci = BentoButtonSci,
    textPrimary = BentoTextPrimary,
    textSecondary = BentoTextSecondary,
    textHeader = BentoTextHeader,
    textButtonSecondary = BentoTextButtonSecondary,
    textButtonAccent = BentoTextButtonAccent
)

val OceanColors = AppColors(
    background = OceanBackground,
    display = OceanDisplay,
    buttonDefault = OceanButtonDefault,
    buttonSecondary = OceanButtonSecondary,
    buttonAccent = OceanButtonAccent,
    buttonSci = OceanButtonSci,
    textPrimary = OceanTextPrimary,
    textSecondary = OceanTextSecondary,
    textHeader = OceanTextHeader,
    textButtonSecondary = OceanTextButtonSecondary,
    textButtonAccent = OceanTextButtonAccent
)

val SunsetColors = AppColors(
    background = SunsetBackground,
    display = SunsetDisplay,
    buttonDefault = SunsetButtonDefault,
    buttonSecondary = SunsetButtonSecondary,
    buttonAccent = SunsetButtonAccent,
    buttonSci = SunsetButtonSci,
    textPrimary = SunsetTextPrimary,
    textSecondary = SunsetTextSecondary,
    textHeader = SunsetTextHeader,
    textButtonSecondary = SunsetTextButtonSecondary,
    textButtonAccent = SunsetTextButtonAccent
)

val LocalAppColors = staticCompositionLocalOf { BentoColors }

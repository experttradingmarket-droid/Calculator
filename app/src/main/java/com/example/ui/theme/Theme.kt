package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.CompositionLocalProvider

private val DarkAppColorScheme = darkColorScheme(
    primary = BentoButtonAccent,
    secondary = BentoButtonSecondary,
    background = BentoBackground,
    surface = BentoBackground,
    onBackground = BentoTextPrimary,
    onSurface = BentoTextPrimary,
    error = DarkError
)

@Composable
fun MyApplicationTheme(
    appColors: AppColors = BentoColors,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(colorScheme = DarkAppColorScheme, typography = Typography, content = content)
    }
}

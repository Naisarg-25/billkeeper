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

import androidx.compose.ui.graphics.Color

private val NaturalTonesColorScheme = lightColorScheme(
    primary = Color(0xFF4A6741),
    onPrimary = Color.White,
    secondary = Color(0xFF43493E),
    onSecondary = Color.White,
    background = Color(0xFFFBF9F1),
    onBackground = Color(0xFF1C1C17),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1C17),
    surfaceVariant = Color(0xFFF3F4E9),
    onSurfaceVariant = Color(0xFF74796D),
    outline = Color(0xFFE2E4D5)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = NaturalTonesColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

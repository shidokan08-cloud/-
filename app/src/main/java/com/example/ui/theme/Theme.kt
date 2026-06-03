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

private val ElegantDarkColorScheme = darkColorScheme(
  primary = ElegantDarkPrimary,
  secondary = ElegantDarkSecondary,
  background = ElegantDarkBackground,
  surface = ElegantDarkSurface,
  surfaceVariant = ElegantDarkCard,
  onPrimary = ElegantDarkSecondary,
  onSecondary = ElegantDarkText,
  onBackground = ElegantDarkText,
  onSurface = ElegantDarkText,
  outline = ElegantDarkBorder
)

private val DarkColorScheme = ElegantDarkColorScheme

private val LightColorScheme = ElegantDarkColorScheme // Maintain elegant dark as the core identity 

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark mode as requested
  dynamicColor: Boolean = false, // Keep themed branding consistent
  content: @Composable () -> Unit,
) {
  val colorScheme = ElegantDarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

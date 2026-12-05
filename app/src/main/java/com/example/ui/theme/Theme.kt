package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TevhidDarkScheme = darkColorScheme(
  primary = GoldWarm,
  onPrimary = EmeraldDeep,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = GoldLight,
  secondary = EmeraldBright,
  onSecondary = IvoryText,
  secondaryContainer = Color(0xFF103126),
  onSecondaryContainer = IvorySubtle,
  tertiary = GoldLight,
  onTertiary = EmeraldDeep,
  background = EmeraldDeep,
  onBackground = IvoryText,
  surface = EmeraldSurface,
  onSurface = IvoryText,
  surfaceVariant = EmeraldContainer,
  onSurfaceVariant = IvorySubtle,
  outline = Color(0xFF2B4C40),
  outlineVariant = Color(0xFF1D382E),
)

private val TevhidLightScheme = lightColorScheme(
  primary = EmeraldAccentLight,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD6ECE3),
  onPrimaryContainer = Color(0xFF0A3023),
  secondary = GoldDeepLight,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFF3E6C8),
  onSecondaryContainer = Color(0xFF3A2A08),
  tertiary = GoldWarm,
  onTertiary = ParchmentInk,
  background = ParchmentBg,
  onBackground = ParchmentInk,
  surface = ParchmentSurface,
  onSurface = ParchmentInk,
  surfaceVariant = Color(0xFFE5DBC7),
  onSurfaceVariant = ParchmentSubtle,
  outline = Color(0xFFC2B7A1),
  outlineVariant = Color(0xFFDAD1BF),
)

@Composable
fun TevhidTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TevhidDarkScheme else TevhidLightScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = TevhidTypography,
    content = content,
  )
}

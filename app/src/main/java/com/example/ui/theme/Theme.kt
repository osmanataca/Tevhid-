package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TevhidIznikColorScheme = lightColorScheme(
  primary = IznikTeal,
  onPrimary = Color.White,
  primaryContainer = IznikSkySoft,
  onPrimaryContainer = IznikMidnight,
  secondary = CopperAccent,
  onSecondary = Color.White,
  secondaryContainer = CopperSoftBg,
  onSecondaryContainer = DeepSlateInk,
  tertiary = CopperAccent,
  onTertiary = Color.White,
  background = PorcelainMist,
  onBackground = DeepSlateInk,
  surface = TileWhite,
  onSurface = DeepSlateInk,
  surfaceVariant = RecessedSlate,
  onSurfaceVariant = MutedSlateInk,
  outline = PorcelainHairline,
  outlineVariant = PorcelainHairline,
  error = SoftCrimson,
  onError = Color.White,
  errorContainer = Color(0xFFF8E7E6),
  onErrorContainer = Color(0xFF6B2320),
)

private val TevhidShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun TevhidTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = TevhidIznikColorScheme,
    typography = TevhidTypography,
    shapes = TevhidShapes,
    content = content,
  )
}

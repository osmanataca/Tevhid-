package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val TevhidSageColorScheme = darkColorScheme(
  primary = SandCream,
  onPrimary = MossBackground,
  primaryContainer = EucalyptusElevated,
  onPrimaryContainer = SandCream,
  secondary = ChampagneGold,
  onSecondary = MossBackground,
  secondaryContainer = EucalyptusInset,
  onSecondaryContainer = OffWhiteText,
  tertiary = ChampagneGold,
  onTertiary = MossBackground,
  background = MossBackground,
  onBackground = OffWhiteText,
  surface = EucalyptusSurface,
  onSurface = OffWhiteText,
  surfaceVariant = EucalyptusElevated,
  onSurfaceVariant = SageMutedText,
  outline = SageHairline,
  outlineVariant = SageHairlineSoft,
  error = MutedTerracotta,
  onError = MossBackground,
  errorContainer = Color(0xFF3A2724),
  onErrorContainer = Color(0xFFF0D7D1),
)

private val TevhidShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun TevhidTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = TevhidSageColorScheme,
    typography = TevhidTypography,
    shapes = TevhidShapes,
    content = content,
  )
}

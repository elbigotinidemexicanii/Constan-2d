package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ConstanColorScheme = darkColorScheme(
  primary = NoirAmber,
  onPrimary = NoirCarbon,
  primaryContainer = NoirRustDark,
  onPrimaryContainer = NoirParchment,
  secondary = NoirRift,
  onSecondary = NoirCarbon,
  secondaryContainer = NoirRiftDeep,
  onSecondaryContainer = NoirParchment,
  tertiary = NoirBlood,
  onTertiary = NoirParchment,
  background = NoirCarbon,
  onBackground = NoirParchment,
  surface = NoirSlate,
  onSurface = NoirParchment,
  surfaceVariant = NoirSteelMuted,
  onSurfaceVariant = NoirAsh,
  outline = NoirSteel,
  error = NoirBloodBright,
  onError = NoirCarbon,
)

private val ConstanShapes = Shapes(
  extraSmall = RoundedCornerShape(2.dp),
  small = RoundedCornerShape(4.dp),
  medium = RoundedCornerShape(6.dp),
  large = RoundedCornerShape(8.dp),
)

@Composable
fun ConstanTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = ConstanColorScheme,
    typography = ConstanTypography,
    shapes = ConstanShapes,
    content = content,
  )
}

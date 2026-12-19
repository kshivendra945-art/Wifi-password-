package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = SkySignal,
    onPrimary = OnSkySignal,
    primaryContainer = SkySignalContainer,
    onPrimaryContainer = SkySignal,
    secondary = EmeraldSignal,
    onSecondary = OnEmeraldSignal,
    secondaryContainer = EmeraldSignalContainer,
    onSecondaryContainer = EmeraldSignal,
    tertiary = AmberAlert,
    background = MidnightCanvas,
    onBackground = SlateTextPrimary,
    surface = MidnightSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceElevated,
    surfaceContainerHigh = MidnightSurfaceHighest,
    outline = MidnightOutline,
    error = CoralError,
    errorContainer = CoralErrorContainer,
    onError = Color(0xFF3F0B10),
    onErrorContainer = CoralError,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SkySignalDeep,
    onPrimary = Color.White,
    primaryContainer = LightSkyContainer,
    onPrimaryContainer = SkySignalDeep,
    secondary = LightEmerald,
    onSecondary = Color.White,
    secondaryContainer = LightEmeraldContainer,
    onSecondaryContainer = LightEmerald,
    tertiary = Color(0xFFB45309),
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceElevated,
    surfaceContainerHigh = Color(0xFFDCE8F5),
    outline = LightOutline,
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    onError = Color.White,
    onErrorContainer = Color(0xFF7F1D1D),
  )

private val WifiFinderShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun WifiFinderTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = WifiFinderTypography,
    shapes = WifiFinderShapes,
    content = content,
  )
}

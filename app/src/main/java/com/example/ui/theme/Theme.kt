package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BhaktiLightColorScheme =
  lightColorScheme(
    primary = Maroon,
    onPrimary = Parchment,
    primaryContainer = ParchmentDark,
    onPrimaryContainer = Maroon,
    secondary = Saffron,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = Maroon,
    tertiary = Marigold,
    onTertiary = MaroonDeep,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Maroon,
    background = Parchment,
    onBackground = StoneInk,
    surface = ParchmentCard,
    onSurface = StoneInk,
    surfaceVariant = ParchmentDark,
    onSurfaceVariant = StoneMuted,
    outline = GoldBorder,
    outlineVariant = Color(0xFFE5D5B7),
    error = LiveCrimson,
    onError = Color.White,
  )

private val BhaktiDarkColorScheme =
  darkColorScheme(
    primary = Marigold,
    onPrimary = MaroonDeep,
    primaryContainer = Maroon,
    onPrimaryContainer = Marigold,
    secondary = SaffronLight,
    onSecondary = MaroonDeep,
    secondaryContainer = MaroonLight,
    onSecondaryContainer = WarmCream,
    tertiary = GoldBorder,
    onTertiary = MaroonDeep,
    tertiaryContainer = NightElevated,
    onTertiaryContainer = Marigold,
    background = NightSurface,
    onBackground = WarmCream,
    surface = NightCard,
    onSurface = WarmCream,
    surfaceVariant = NightElevated,
    onSurfaceVariant = WarmMuted,
    outline = GoldBorder,
    outlineVariant = Color(0xFF5A4236),
    error = Color(0xFFF87171),
    onError = MaroonDeep,
  )

@Composable
fun BhaktiSangrahTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) BhaktiDarkColorScheme else BhaktiLightColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

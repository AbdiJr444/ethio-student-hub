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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = HubSkyCyan,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF172554),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = HubViolet,
    onTertiary = Color.White,
    background = HubDarkBgTop,
    onBackground = HubDarkTextPrimary,
    surface = HubDarkSurface,
    onSurface = HubDarkTextPrimary,
    surfaceVariant = Color(0xFF1E3A6D),
    onSurfaceVariant = HubDarkTextSecondary,
    outline = HubDarkBorderGlass
)

private val LightColorScheme = lightColorScheme(
    primary = HubRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = HubIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = HubSkyCyan,
    onTertiary = Color.White,
    background = HubLightBgBottom,
    onBackground = HubLightTextPrimary,
    surface = HubLightSurface,
    onSurface = HubLightTextPrimary,
    surfaceVariant = Color(0xFFEFF6FF),
    onSurfaceVariant = HubLightTextSecondary,
    outline = HubLightBorderGlass
)

val HubShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = HubShapes,
        content = content
    )
}

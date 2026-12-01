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

private val LightColors = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = Color.White,
    primaryContainer = SurfaceLavenderCard,
    onPrimaryContainer = InkIndigo,
    secondary = MintTeal,
    onSecondary = Color.White,
    secondaryContainer = MintTealSoft,
    onSecondaryContainer = InkIndigo,
    tertiary = CoralOrange,
    onTertiary = Color.White,
    tertiaryContainer = CoralOrangeSoft,
    onTertiaryContainer = InkIndigo,
    background = LavenderBg,
    onBackground = InkIndigo,
    surface = SurfaceWhite,
    onSurface = InkIndigo,
    surfaceVariant = SurfaceSoftTint,
    onSurfaceVariant = InkMuted,
    outline = BorderSoft,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = PrimaryVioletLight,
    onPrimary = DarkBg,
    primaryContainer = DarkSurfaceHigh,
    onPrimaryContainer = DarkInk,
    secondary = MintTeal,
    onSecondary = DarkBg,
    secondaryContainer = Color(0xFF1E3C3B),
    onSecondaryContainer = MintTealSoft,
    tertiary = CoralOrange,
    onTertiary = DarkBg,
    tertiaryContainer = Color(0xFF42261E),
    onTertiaryContainer = CoralOrangeSoft,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    outline = Color(0xFF3D385C),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF4A1F24),
    onErrorContainer = ErrorSoft
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PetitsGeniesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

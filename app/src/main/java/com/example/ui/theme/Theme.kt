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

private val LightColorScheme = lightColorScheme(
    primary = PrimaryCoral,
    onPrimary = Color.White,
    primaryContainer = PrimaryPeachContainer,
    onPrimaryContainer = OnPrimaryPeachContainer,
    secondary = SecondaryMint,
    onSecondary = Color.White,
    secondaryContainer = SecondaryMintContainer,
    onSecondaryContainer = OnSecondaryMintContainer,
    tertiary = TertiarySky,
    onTertiary = Color.White,
    tertiaryContainer = TertiarySkyContainer,
    onTertiaryContainer = OnTertiarySkyContainer,
    background = CreamBackground,
    onBackground = InkDark,
    surface = WarmSurface,
    onSurface = InkDark,
    surfaceVariant = SoftSand,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorRoseContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8AA6),
    onPrimary = Color(0xFF4A081A),
    primaryContainer = Color(0xFF752139),
    onPrimaryContainer = PrimaryPeachContainer,
    secondary = Color(0xFF56DEC4),
    onSecondary = Color(0xFF003B30),
    secondaryContainer = Color(0xFF125447),
    onSecondaryContainer = SecondaryMintContainer,
    tertiary = Color(0xFF84C1FF),
    onTertiary = Color(0xFF002F5C),
    tertiaryContainer = Color(0xFF194B7F),
    onTertiaryContainer = TertiarySkyContainer,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = Color(0xFF5A454E),
    error = Color(0xFFFF7A9D),
    onError = Color(0xFF4A0013)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun PinyinGardenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

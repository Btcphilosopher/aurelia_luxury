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
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    secondary = RichBronze,
    tertiary = PureGold,
    background = ObsidianBlack,
    surface = CharcoalGrey,
    onPrimary = Color.White,
    onSecondary = PlatinumSilver,
    onTertiary = PlatinumSilver,
    onBackground = PlatinumSilver,
    onSurface = PlatinumSilver,
    surfaceVariant = SlateGrey,
    onSurfaceVariant = LightSteel
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalGold,
    secondary = RichBronze,
    tertiary = PureGold,
    background = ObsidianBlack,
    surface = CharcoalGrey,
    onPrimary = Color.White,
    onSecondary = PlatinumSilver,
    onTertiary = PlatinumSilver,
    onBackground = PlatinumSilver,
    onSurface = PlatinumSilver,
    surfaceVariant = SlateGrey,
    onSurfaceVariant = LightSteel
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to false for Clean Minimalism light theme
    dynamicColor: Boolean = false, // Disabled to lock in our proprietary brand design
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

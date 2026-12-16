package com.example.agropistachi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PistachioPrimary,
    onPrimary = ObsidianBackground,
    primaryContainer = ObsidianSurfaceVariant,
    onPrimaryContainer = PistachioSecondary,
    secondary = SoilCopper,
    onSecondary = ObsidianBackground,
    tertiary = TerracottaAccent,
    background = ObsidianBackground,
    onBackground = OnObsidian,
    surface = ObsidianSurface,
    onSurface = OnObsidianSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = OnObsidianSurface
)

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = ParchmentSurface,
    primaryContainer = ParchmentSurfaceVariant,
    onPrimaryContainer = ForestSecondary,
    secondary = AgronomicBronze,
    onSecondary = ParchmentSurface,
    tertiary = WarningTerracotta,
    background = ParchmentBackground,
    onBackground = OnParchment,
    surface = ParchmentSurface,
    onSurface = OnParchmentSurface,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = OnParchmentSurface
)

@Composable
fun AgropistachiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Default to false to preserve the cohesive Botanical Agritech identity across devices
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

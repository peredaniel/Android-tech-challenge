package com.prietomartinez.techchallenge.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme =
    lightColorScheme(
        primary = SystemBlueLight,
        onPrimary = Color.White,
        secondary = SystemGray,
        secondaryContainer = SystemBlueContainerLight,
        onSecondaryContainer = SystemBlueLight,
        background = SystemBackgroundLight,
        onBackground = LabelLight,
        surface = SystemBackgroundLight,
        onSurface = LabelLight,
        surfaceVariant = SecondarySystemBackgroundLight,
        onSurfaceVariant = SecondaryLabelLight,
        surfaceContainer = SecondarySystemBackgroundLight,
        surfaceContainerHigh = SecondarySystemBackgroundLight,
        surfaceContainerHighest = SecondarySystemBackgroundLight,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = SystemBlueDark,
        onPrimary = Color.White,
        secondary = SystemGray,
        secondaryContainer = SystemBlueContainerDark,
        onSecondaryContainer = SystemBlueDark,
        background = SystemBackgroundDark,
        onBackground = LabelDark,
        surface = SystemBackgroundDark,
        onSurface = LabelDark,
        surfaceVariant = SecondarySystemBackgroundDark,
        onSurfaceVariant = SecondaryLabelDark,
        surfaceContainer = SecondarySystemBackgroundDark,
        surfaceContainerHigh = SecondarySystemBackgroundDark,
        surfaceContainerHighest = SecondarySystemBackgroundDark,
    )

/**
 * The app's theme. Dynamic colour is off on purpose: the app looks the same on
 * every device, like the iOS app, and the snapshot tests stay deterministic.
 */
@Composable
fun SingAlongTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

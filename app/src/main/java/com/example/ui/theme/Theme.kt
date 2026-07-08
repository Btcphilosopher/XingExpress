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

private val DarkColorScheme = darkColorScheme(
    primary = XingPrimaryDark,
    secondary = XingSecondaryDark,
    tertiary = XingAccentDark,
    background = XingBackgroundDark,
    surface = XingSurfaceDark,
    onPrimary = XingBackgroundDark,
    onSecondary = XingBackgroundDark,
    onTertiary = XingBackgroundDark,
    onBackground = XingTextPrimaryDark,
    onSurface = XingTextPrimaryDark,
    surfaceVariant = XingSurfaceDark,
    onSurfaceVariant = XingTextSecondaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = XingPrimaryLight,
    secondary = XingSecondaryLight,
    tertiary = XingAccentLight,
    background = XingBackgroundLight,
    surface = XingSurfaceLight,
    onPrimary = XingSurfaceLight,
    onSecondary = XingSurfaceLight,
    onTertiary = XingSurfaceLight,
    onBackground = XingTextPrimaryLight,
    onSurface = XingTextPrimaryLight,
    surfaceVariant = XingBackgroundLight,
    onSurfaceVariant = XingTextSecondaryLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set to false by default to preserve the premium custom branding (deep blue & orange)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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

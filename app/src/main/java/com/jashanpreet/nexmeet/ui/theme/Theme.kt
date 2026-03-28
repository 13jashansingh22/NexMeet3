package com.jashanpreet.nexmeet.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = InstaPrimaryDark,
    secondary = InstaSecondaryDark,
    tertiary = InstaTertiaryDark,
    onPrimary = InstaBackgroundDark,
    primaryContainer = Color(0xFF202B52),
    onPrimaryContainer = InstaOnSurfaceDark,
    secondaryContainer = Color(0xFF123A4A),
    onSecondaryContainer = InstaOnSurfaceDark,
    background = InstaBackgroundDark,
    surface = InstaSurfaceDark,
    onSurface = InstaOnSurfaceDark,
    surfaceVariant = Color(0xFF1B2546),
    outline = Color(0xFF8E9BC7)
)

private val LightColorScheme = lightColorScheme(
    primary = InstaPrimaryLight,
    secondary = InstaSecondaryLight,
    tertiary = InstaTertiaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1E6FF),
    onPrimaryContainer = Color(0xFF1D2560),
    secondaryContainer = Color(0xFFDDF8FF),
    onSecondaryContainer = Color(0xFF0F3D4A),
    background = InstaBackgroundLight,
    surface = InstaSurfaceLight,
    onSurface = InstaOnSurfaceLight,
    surfaceVariant = Color(0xFFEEF1FF),
    outline = Color(0xFF6A7396)
)

@Composable
fun NexMeetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
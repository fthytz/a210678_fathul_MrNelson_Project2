package com.example.a21068_fathul_mrnelson_lab4.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    secondary = GreenGrey80,
    tertiary = LightGreen80,
    primaryContainer = Green40,
    onPrimaryContainer = Green80,
    secondaryContainer = GreenGrey40,
    onSecondaryContainer = GreenGrey80
)

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    secondary = GreenGrey40,
    tertiary = LightGreen40,
    primaryContainer = GreenGrey80,
    onPrimaryContainer = Green40,
    secondaryContainer = LightGreen80,
    onSecondaryContainer = Green40,
    background = GreenBackground,
    surface = Color.White,
    surfaceVariant = Color(0xFFE8F5E9),
    onSurface = DarkGreenText,
    onSurfaceVariant = DarkGreenText.copy(alpha = 0.7f)
)

@Composable
fun A21068_fathul_MrNelson_lab4Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

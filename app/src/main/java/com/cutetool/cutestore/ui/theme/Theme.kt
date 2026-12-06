package com.cutetool.cutestore.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF8A4F63),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF3A0A1D),
    secondary = Color(0xFF74565F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E2),
    onSecondaryContainer = Color(0xFF2B151C),
    tertiary = Color(0xFF7D5638),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC2),
    onTertiaryContainer = Color(0xFF2E1500),
    background = Color(0xFFFCFCFF),
    onBackground = Color(0xFF191C1E),
    surface = Color(0xFFFCFCFF),
    onSurface = Color(0xFF191C1E),
    surfaceVariant = Color(0xFFDEE3EA),
    onSurfaceVariant = Color(0xFF41474D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7FA),
    surfaceContainer = Color(0xFFF1F2F5),
    surfaceContainerHigh = Color(0xFFEBECF0),
    surfaceContainerHighest = Color(0xFFE5E6EA),
    outline = Color(0xFF72787E)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB1C6),
    onPrimary = Color(0xFF531D30),
    primaryContainer = Color(0xFF6E3548),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = Color(0xFFE3BDC6),
    onSecondary = Color(0xFF422931),
    secondaryContainer = Color(0xFF5A3F47),
    onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = Color(0xFFEFBD94),
    onTertiary = Color(0xFF47290F),
    tertiaryContainer = Color(0xFF603F24),
    onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF0F1113),
    onBackground = Color(0xFFE1E2E5),
    surface = Color(0xFF0F1113),
    onSurface = Color(0xFFE1E2E5),
    surfaceVariant = Color(0xFF41474D),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceContainerLowest = Color(0xFF0A0C0E),
    surfaceContainerLow = Color(0xFF181A1D),
    surfaceContainer = Color(0xFF1D1F23),
    surfaceContainerHigh = Color(0xFF272A2E),
    surfaceContainerHighest = Color(0xFF32353A),
    outline = Color(0xFF8B9198)
)

private fun buildCustomColorScheme(accent: AccentColor, darkTheme: Boolean) = if (darkTheme) {
    darkColorScheme(
        primary = Color(accent.primaryDark),
        onPrimary = Color(0xFF003450),
        primaryContainer = Color(accent.primaryDark).copy(alpha = 0.35f),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFFB8C8D9),
        onSecondary = Color(0xFF22323F),
        secondaryContainer = Color(0xFF394956),
        onSecondaryContainer = Color(0xFFD3E5F5),
        tertiary = Color(accent.primaryDark),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF0F1113),
        onBackground = Color(0xFFE1E2E5),
        surface = Color(0xFF0F1113),
        onSurface = Color(0xFFE1E2E5),
        surfaceVariant = Color(0xFF41474D),
        onSurfaceVariant = Color(0xFFC1C7CE),
        surfaceContainerLowest = Color(0xFF0A0C0E),
        surfaceContainerLow = Color(0xFF181A1D),
        surfaceContainer = Color(0xFF1D1F23),
        surfaceContainerHigh = Color(0xFF272A2E),
        surfaceContainerHighest = Color(0xFF32353A),
        outline = Color(0xFF8B9198)
    )
} else {
    lightColorScheme(
        primary = Color(accent.primaryLight),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(accent.primaryLight).copy(alpha = 0.18f),
        onPrimaryContainer = Color(accent.primaryLight),
        secondary = Color(0xFF50606E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD3E5F5),
        onSecondaryContainer = Color(0xFF0C1D29),
        tertiary = Color(accent.primaryLight),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFCFCFF),
        onBackground = Color(0xFF191C1E),
        surface = Color(0xFFFCFCFF),
        onSurface = Color(0xFF191C1E),
        surfaceVariant = Color(0xFFDEE3EA),
        onSurfaceVariant = Color(0xFF41474D),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7FA),
        surfaceContainer = Color(0xFFF1F2F5),
        surfaceContainerHigh = Color(0xFFEBECF0),
        surfaceContainerHighest = Color(0xFFE5E6EA),
        outline = Color(0xFF72787E)
    )
}

@Composable
fun CuteStoreTheme(
    themeMode: AppThemeMode = ThemePreferences.currentThemeMode.value,
    dynamicColor: Boolean = ThemePreferences.dynamicColorEnabled.value,
    accentColor: AccentColor = ThemePreferences.currentAccentColor.value,
    amoledMode: Boolean = ThemePreferences.amoledModeEnabled.value,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val context = LocalContext.current
    var colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> buildCustomColorScheme(accentColor, darkTheme)
    }

    if (darkTheme && amoledMode) {
        colorScheme = colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceBright = Color(0xFF1E1E1E),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF080808),
            surfaceContainer = Color(0xFF121212),
            surfaceContainerHigh = Color(0xFF1A1A1A),
            surfaceContainerHighest = Color(0xFF242424)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

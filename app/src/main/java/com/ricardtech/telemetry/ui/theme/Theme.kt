package com.ricardtech.telemetry.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta exata do site Aptabase (Appwrite Blue)
val BgDark = Color(0xFF07090F)
val SurfaceDark = Color(0xFF0E121B)
val CardDark = Color(0xFF141925)
val BorderDark = Color(0xFF1E2430)
val PrimaryBlue = Color(0xFF3B82F6)
val PrimaryBlueLight = Color(0xFF60A5FA)
val PrimaryBlueDeep = Color(0xFF2563EB)
val SuccessGreen = Color(0xFF2EB872)
val WarningAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFDC2626)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextMutedDark = Color(0xFF8892A2)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    secondary = PrimaryBlueLight,
    onSecondary = Color.White,
    background = BgDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextMutedDark,
    outline = BorderDark,
    error = DangerRed
)

private val LightColors = lightColorScheme(
    primary = PrimaryBlueDeep,
    onPrimary = Color.White,
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    background = Color(0xFFFCFCFD),
    onBackground = Color(0xFF151B28),
    surface = Color.White,
    onSurface = Color(0xFF151B28),
    surfaceVariant = Color(0xFFF3F4F8),
    onSurfaceVariant = Color(0xFF677083),
    outline = Color(0xFFE2E6EE),
    error = Color(0xFFE53E3E)
)

@Composable
fun RicardTelemetryTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

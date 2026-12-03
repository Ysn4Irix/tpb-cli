package com.ysn4irix.tpb.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class TpbSemanticColors(
    val seedHealthy: Color,
    val seedModerate: Color,
    val seedLow: Color,
    val trustedBadge: Color,
    val accentSubtle: Color,
    val surfaceAlt: Color,
    val mutedText: Color,
)

val LocalTpbSemanticColors = staticCompositionLocalOf {
    TpbSemanticColors(
        seedHealthy = Color(0xFF22C55E),
        seedModerate = Color(0xFFF59E0B),
        seedLow = Color(0xFFFB7185),
        trustedBadge = Color(0xFF00E599),
        accentSubtle = Color(0xFF06261B),
        surfaceAlt = Color(0xFF1A1D21),
        mutedText = Color(0xFF8E96A0),
    )
}

private val TpbDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00E599),
    onPrimary = Color(0xFF001A10),
    primaryContainer = Color(0xFF06261B),
    onPrimaryContainer = Color(0xFF00E599),
    secondary = Color(0xFF14B8A6),
    onSecondary = Color(0xFF041615),
    secondaryContainer = Color(0xFF1A1D21),
    onSecondaryContainer = Color(0xFFF3F4F6),
    tertiary = Color(0xFF22C55E),
    onTertiary = Color(0xFF001A0B),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111315),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1A1D21),
    onSurfaceVariant = Color(0xFF8E96A0),
    outline = Color(0xFF2D333B),
    outlineVariant = Color(0xFF262A30),
    error = Color(0xFFFB7185),
    onError = Color(0xFF21040B),
)

private val TpbLightColorScheme = lightColorScheme(
    primary = Color(0xFF047857),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF047857),
    secondary = Color(0xFF0F766E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7ECEC),
    onSecondaryContainer = Color(0xFF111827),
    tertiary = Color(0xFF15803D),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFEDEDED),
    onSurfaceVariant = Color(0xFF52525B),
    outline = Color(0xFFD4D4D8),
    outlineVariant = Color(0xFFE4E4E7),
    error = Color(0xFFE11D48),
    onError = Color(0xFFFFFFFF),
)

private val DarkSemantics = TpbSemanticColors(
    seedHealthy = Color(0xFF22C55E),
    seedModerate = Color(0xFFF59E0B),
    seedLow = Color(0xFFFB7185),
    trustedBadge = Color(0xFF00E599),
    accentSubtle = Color(0xFF06261B),
    surfaceAlt = Color(0xFF1A1D21),
    mutedText = Color(0xFF8E96A0),
)

private val LightSemantics = TpbSemanticColors(
    seedHealthy = Color(0xFF15803D),
    seedModerate = Color(0xFFB45309),
    seedLow = Color(0xFFE11D48),
    trustedBadge = Color(0xFF047857),
    accentSubtle = Color(0xFFDCFCE7),
    surfaceAlt = Color(0xFFEDEDED),
    mutedText = Color(0xFF52525B),
)

private val TpbTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
    ),
)

@Composable
fun TpbTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TpbDarkColorScheme else TpbLightColorScheme
    val semantics = if (darkTheme) DarkSemantics else LightSemantics

    CompositionLocalProvider(LocalTpbSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TpbTypography,
            content = content,
        )
    }
}

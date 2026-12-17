@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.permissionguard.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permissionguard.app.R

/** Core color tokens for the dark, slate-navy PermissionGuard look. */
object GuardColors {
    val Background = Color(0xFF070D19)
    val Surface = Color(0xFF0D1627)
    val SurfaceRaised = Color(0xFF121D31)
    val SurfaceHigh = Color(0xFF18253C)
    val Hairline = Color(0xFF24334D)
    val HairlineSoft = Color(0xFF1A2740)

    val TextPrimary = Color(0xFFF2F6FC)
    val TextSecondary = Color(0xFF9AABC4)
    val TextMuted = Color(0xFF70829D)

    val Azure = Color(0xFF5BAEFF)
    val AzureSoft = Color(0xFF8CC8FF)
    val AzureDeep = Color(0xFF0E3560)

    val Teal = Color(0xFF36D6C3)
    val TealDeep = Color(0xFF0C3E3E)

    val Green = Color(0xFF4ADE9F)
    val GreenDeep = Color(0xFF0B3328)
    val GreenBorder = Color(0xFF1D5E4A)

    val Amber = Color(0xFFF7B955)
    val AmberDeep = Color(0xFF3B2A0E)
    val AmberBorder = Color(0xFF6B4A16)

    val Coral = Color(0xFFFF7D72)
    val CoralDeep = Color(0xFF3E1A1D)
    val CoralBorder = Color(0xFF703037)
}

private val GuardColorScheme = darkColorScheme(
    primary = GuardColors.Azure,
    onPrimary = Color(0xFF041426),
    primaryContainer = GuardColors.AzureDeep,
    onPrimaryContainer = Color(0xFFD7EBFF),
    secondary = GuardColors.Teal,
    onSecondary = Color(0xFF032B28),
    secondaryContainer = GuardColors.TealDeep,
    onSecondaryContainer = Color(0xFFB8FFF4),
    tertiary = GuardColors.TextSecondary,
    onTertiary = Color(0xFF0A1322),
    tertiaryContainer = GuardColors.SurfaceHigh,
    onTertiaryContainer = Color(0xFFE2EAF6),
    background = GuardColors.Background,
    onBackground = GuardColors.TextPrimary,
    surface = GuardColors.Surface,
    onSurface = GuardColors.TextPrimary,
    surfaceVariant = GuardColors.SurfaceRaised,
    onSurfaceVariant = GuardColors.TextSecondary,
    surfaceContainerLowest = GuardColors.Background,
    surfaceContainerLow = GuardColors.Surface,
    surfaceContainer = GuardColors.SurfaceRaised,
    surfaceContainerHigh = GuardColors.SurfaceHigh,
    surfaceContainerHighest = Color(0xFF1E2D48),
    outline = GuardColors.Hairline,
    outlineVariant = GuardColors.HairlineSoft,
    error = GuardColors.Coral,
    onError = Color(0xFF2B0709),
    errorContainer = GuardColors.CoralDeep,
    onErrorContainer = Color(0xFFFFDAD7),
    scrim = Color(0xFF000000)
)

private val WixMadeforDisplay = FontFamily(
    Font(R.font.wix_madefor_display, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.wix_madefor_display, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.wix_madefor_display, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.wix_madefor_display, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.wix_madefor_display, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

private val InstrumentSans = FontFamily(
    Font(R.font.instrument_sans, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.instrument_sans, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.instrument_sans, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.instrument_sans, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

val SplineSansMono = FontFamily(
    Font(R.font.spline_sans_mono, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.spline_sans_mono, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.spline_sans_mono, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.spline_sans_mono, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

/** Monospace styles for package IDs and tabular counts. */
val MonoCaption = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 15.sp,
    letterSpacing = 0.1.sp,
    fontFeatureSettings = "tnum"
)

val MonoLabel = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
    fontFeatureSettings = "tnum"
)

val MonoBody = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontFeatureSettings = "tnum"
)

val MonoMetric = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Bold,
    fontSize = 27.sp,
    lineHeight = 31.sp,
    letterSpacing = (-0.8).sp,
    fontFeatureSettings = "tnum"
)

val MonoDisplay = TextStyle(
    fontFamily = SplineSansMono,
    fontWeight = FontWeight.Bold,
    fontSize = 42.sp,
    lineHeight = 46.sp,
    letterSpacing = (-1.8).sp,
    fontFeatureSettings = "tnum"
)

private val GuardTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp
    ),
    displayMedium = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.7).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = WixMadeforDisplay,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InstrumentSans,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    )
)

private val GuardShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun PermissionGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GuardColorScheme,
        typography = GuardTypography,
        shapes = GuardShapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class ClasExtendedColors(
    val heroTop: Color,
    val heroMid: Color,
    val heroBottom: Color,
    val period: Color,
    val predictedPeriod: Color,
    val fertile: Color,
    val fertileFill: Color,
    val ovulation: Color,
    val sleep: Color,
    val mood: Color,
    val success: Color,
    val successFill: Color,
    val error: Color,
    val errorFill: Color,
    val cardElevated: Color,
    val softDivider: Color,
    val isDark: Boolean,
) {
    val heroBrush: Brush
        get() = Brush.verticalGradient(listOf(heroTop, heroMid, heroBottom))
}

val LightClasColors = ClasExtendedColors(
    heroTop = HeroTopLight,
    heroMid = HeroMidLight,
    heroBottom = HeroBottomLight,
    period = PeriodRoseLight,
    predictedPeriod = PredictedRoseLight,
    fertile = FertileRoseLight,
    fertileFill = FertileFillLight,
    ovulation = OvulationBerryLight,
    sleep = SleepMauveLight,
    mood = MoodCoralLight,
    success = SuccessRoseLight,
    successFill = SuccessFillLight,
    error = ErrorBerryLight,
    errorFill = ErrorFillLight,
    cardElevated = BlushSurfaceLight,
    softDivider = BlushOutlineVariantLight,
    isDark = false,
)

val DarkClasColors = ClasExtendedColors(
    heroTop = HeroTopDark,
    heroMid = HeroMidDark,
    heroBottom = HeroBottomDark,
    period = PeriodRoseDark,
    predictedPeriod = PredictedRoseDark,
    fertile = FertileRoseDark,
    fertileFill = FertileFillDark,
    ovulation = OvulationBerryDark,
    sleep = SleepMauveDark,
    mood = MoodCoralDark,
    success = SuccessRoseDark,
    successFill = SuccessFillDark,
    error = ErrorBerryDark,
    errorFill = ErrorFillDark,
    cardElevated = PlumSurfaceDark,
    softDivider = PlumOutlineVariantDark,
    isDark = true,
)

val LocalClasColors = staticCompositionLocalOf { LightClasColors }

private val LightColorScheme = lightColorScheme(
    primary = RosePrimaryLight,
    onPrimary = RoseOnPrimaryLight,
    primaryContainer = RosePrimaryContainerLight,
    onPrimaryContainer = RoseOnPrimaryContainerLight,
    secondary = RoseSecondaryLight,
    onSecondary = RoseOnSecondaryLight,
    secondaryContainer = RoseSecondaryContainerLight,
    onSecondaryContainer = RoseOnSecondaryContainerLight,
    tertiary = MauveTertiaryLight,
    onTertiary = MauveOnTertiaryLight,
    tertiaryContainer = MauveTertiaryContainerLight,
    onTertiaryContainer = MauveOnTertiaryContainerLight,
    background = BlushBackgroundLight,
    onBackground = BlushOnBackgroundLight,
    surface = BlushSurfaceLight,
    onSurface = BlushOnSurfaceLight,
    surfaceVariant = BlushSurfaceVariantLight,
    onSurfaceVariant = BlushOnSurfaceVariantLight,
    outline = BlushOutlineLight,
    outlineVariant = BlushOutlineVariantLight,
    error = ErrorBerryLight,
    errorContainer = ErrorFillLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = RoseOnPrimaryDark,
    primaryContainer = RosePrimaryContainerDark,
    onPrimaryContainer = RoseOnPrimaryContainerDark,
    secondary = RoseSecondaryDark,
    onSecondary = RoseOnSecondaryDark,
    secondaryContainer = RoseSecondaryContainerDark,
    onSecondaryContainer = RoseOnSecondaryContainerDark,
    tertiary = MauveTertiaryDark,
    onTertiary = MauveOnTertiaryDark,
    tertiaryContainer = MauveTertiaryContainerDark,
    onTertiaryContainer = MauveOnTertiaryContainerDark,
    background = PlumBackgroundDark,
    onBackground = PlumOnBackgroundDark,
    surface = PlumSurfaceDark,
    onSurface = PlumOnSurfaceDark,
    surfaceVariant = PlumSurfaceVariantDark,
    onSurfaceVariant = PlumOnSurfaceVariantDark,
    outline = PlumOutlineDark,
    outlineVariant = PlumOutlineVariantDark,
    error = ErrorBerryDark,
    errorContainer = ErrorFillDark,
)

val ClasShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

object ClasTheme {
    val extendedColors: ClasExtendedColors
        @Composable get() = LocalClasColors.current
}

@Composable
fun ClasAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkClasColors else LightClasColors

    CompositionLocalProvider(
        LocalClasColors provides extended,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ClasTypography,
            shapes = ClasShapes,
            content = content,
        )
    }
}

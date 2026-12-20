package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WattSenseLightScheme = lightColorScheme(
    primary = WsLightPrimary,
    onPrimary = WsLightOnPrimary,
    primaryContainer = WsLightPrimaryContainer,
    onPrimaryContainer = WsLightOnPrimaryContainer,
    secondary = WsLightSecondary,
    onSecondary = WsLightOnSecondary,
    secondaryContainer = WsLightSecondaryContainer,
    onSecondaryContainer = WsLightOnSecondaryContainer,
    tertiary = WsLightTertiary,
    onTertiary = WsLightOnTertiary,
    tertiaryContainer = WsLightTertiaryContainer,
    onTertiaryContainer = WsLightOnTertiaryContainer,
    error = WsLightError,
    onError = WsLightOnError,
    errorContainer = WsLightErrorContainer,
    onErrorContainer = WsLightOnErrorContainer,
    background = WsLightBackground,
    onBackground = WsLightOnBackground,
    surface = WsLightSurface,
    surfaceDim = WsLightSurfaceDim,
    surfaceBright = WsLightSurfaceBright,
    surfaceContainerLowest = WsLightSurfaceContainerLowest,
    surfaceContainerLow = WsLightSurfaceContainerLow,
    surfaceContainer = WsLightSurfaceContainer,
    surfaceContainerHigh = WsLightSurfaceContainerHigh,
    surfaceContainerHighest = WsLightSurfaceContainerHighest,
    onSurface = WsLightOnSurface,
    surfaceVariant = WsLightSurfaceVariant,
    onSurfaceVariant = WsLightOnSurfaceVariant,
    outline = WsLightOutline,
    outlineVariant = WsLightOutlineVariant,
    inverseSurface = WsLightInverseSurface,
    inverseOnSurface = WsLightInverseOnSurface,
    inversePrimary = WsLightInversePrimary,
)

private val WattSenseDarkScheme = darkColorScheme(
    primary = WsDarkPrimary,
    onPrimary = WsDarkOnPrimary,
    primaryContainer = WsDarkPrimaryContainer,
    onPrimaryContainer = WsDarkOnPrimaryContainer,
    secondary = WsDarkSecondary,
    onSecondary = WsDarkOnSecondary,
    secondaryContainer = WsDarkSecondaryContainer,
    onSecondaryContainer = WsDarkOnSecondaryContainer,
    tertiary = WsDarkTertiary,
    onTertiary = WsDarkOnTertiary,
    tertiaryContainer = WsDarkTertiaryContainer,
    onTertiaryContainer = WsDarkOnTertiaryContainer,
    error = WsDarkError,
    onError = WsDarkOnError,
    errorContainer = WsDarkErrorContainer,
    onErrorContainer = WsDarkOnErrorContainer,
    background = WsDarkBackground,
    onBackground = WsDarkOnBackground,
    surface = WsDarkSurface,
    surfaceDim = WsDarkSurfaceDim,
    surfaceBright = WsDarkSurfaceBright,
    surfaceContainerLowest = WsDarkSurfaceContainerLowest,
    surfaceContainerLow = WsDarkSurfaceContainerLow,
    surfaceContainer = WsDarkSurfaceContainer,
    surfaceContainerHigh = WsDarkSurfaceContainerHigh,
    surfaceContainerHighest = WsDarkSurfaceContainerHighest,
    onSurface = WsDarkOnSurface,
    surfaceVariant = WsDarkSurfaceVariant,
    onSurfaceVariant = WsDarkOnSurfaceVariant,
    outline = WsDarkOutline,
    outlineVariant = WsDarkOutlineVariant,
    inverseSurface = WsDarkInverseSurface,
    inverseOnSurface = WsDarkInverseOnSurface,
    inversePrimary = WsDarkInversePrimary,
)

data class WattSenseSemanticColors(
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val wasteBand: Color,
    val isDark: Boolean,
)

val LocalWattSenseColors = staticCompositionLocalOf {
    WattSenseSemanticColors(
        warning = WsWarning,
        warningContainer = WsWarningContainer,
        onWarningContainer = WsOnWarningContainer,
        wasteBand = WsWasteBandLight,
        isDark = false,
    )
}

val WattSenseShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun WattSenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) WattSenseDarkScheme else WattSenseLightScheme
    val semantic = if (darkTheme) {
        WattSenseSemanticColors(
            warning = WsDarkWarningContainer,
            warningContainer = WsDarkWarningContainer,
            onWarningContainer = WsDarkOnWarningContainer,
            wasteBand = WsWasteBandDark,
            isDark = true,
        )
    } else {
        WattSenseSemanticColors(
            warning = WsWarning,
            warningContainer = WsWarningContainer,
            onWarningContainer = WsOnWarningContainer,
            wasteBand = WsWasteBandLight,
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalWattSenseColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WattSenseTypography,
            shapes = WattSenseShapes,
            content = content,
        )
    }
}

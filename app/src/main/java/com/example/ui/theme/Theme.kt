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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GmpSemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val cyanAccent: Color,
    val cyanContainer: Color,
    val onCyanContainer: Color,
    val blueAccent: Color,
    val blueContainer: Color,
    val onBlueContainer: Color,
    val headerDarkStart: Color,
    val headerVioletEnd: Color,
    val headerTealEnd: Color,
    val headerAmberEnd: Color,
    val headerIndigoEnd: Color
)

val LocalGmpColors = staticCompositionLocalOf {
    GmpSemanticColors(
        success = EmeraldSuccessLight,
        successContainer = EmeraldContainerLight,
        onSuccessContainer = OnEmeraldContainerLight,
        cyanAccent = CyanStationLight,
        cyanContainer = CyanContainerLight,
        onCyanContainer = OnCyanContainerLight,
        blueAccent = BlueOperatorLight,
        blueContainer = BlueContainerLight,
        onBlueContainer = OnBlueContainerLight,
        headerDarkStart = HeaderSlateDarkStart,
        headerVioletEnd = HeaderVioletEnd,
        headerTealEnd = HeaderTealEnd,
        headerAmberEnd = HeaderAmberEnd,
        headerIndigoEnd = HeaderIndigoEnd
    )
}

private val LightGmpColorScheme = lightColorScheme(
    primary = IndigoPrimaryLight,
    onPrimary = OnIndigoPrimaryLight,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = OnIndigoContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = OnTealSecondaryLight,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = OnTealContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = OnAmberTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    error = RoseErrorLight,
    onError = OnRoseErrorLight,
    errorContainer = RoseContainerLight,
    onErrorContainer = OnRoseContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkGmpColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = OnIndigoPrimaryDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = OnTealSecondaryDark,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    error = RoseErrorDark,
    onError = OnRoseErrorDark,
    errorContainer = RoseContainerDark,
    onErrorContainer = OnRoseContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

val GmpShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GummyTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkGmpColorScheme else LightGmpColorScheme
    val semanticColors = if (darkTheme) {
        GmpSemanticColors(
            success = EmeraldSuccessDark,
            successContainer = EmeraldContainerDark,
            onSuccessContainer = OnEmeraldContainerDark,
            cyanAccent = CyanStationDark,
            cyanContainer = CyanContainerDark,
            onCyanContainer = OnCyanContainerDark,
            blueAccent = BlueOperatorDark,
            blueContainer = BlueContainerDark,
            onBlueContainer = OnBlueContainerDark,
            headerDarkStart = HeaderSlateDarkStart,
            headerVioletEnd = HeaderVioletEnd,
            headerTealEnd = HeaderTealEnd,
            headerAmberEnd = HeaderAmberEnd,
            headerIndigoEnd = HeaderIndigoEnd
        )
    } else {
        GmpSemanticColors(
            success = EmeraldSuccessLight,
            successContainer = EmeraldContainerLight,
            onSuccessContainer = OnEmeraldContainerLight,
            cyanAccent = CyanStationLight,
            cyanContainer = CyanContainerLight,
            onCyanContainer = OnCyanContainerLight,
            blueAccent = BlueOperatorLight,
            blueContainer = BlueContainerLight,
            onBlueContainer = OnBlueContainerLight,
            headerDarkStart = HeaderSlateDarkStart,
            headerVioletEnd = HeaderVioletEnd,
            headerTealEnd = HeaderTealEnd,
            headerAmberEnd = HeaderAmberEnd,
            headerIndigoEnd = HeaderIndigoEnd
        )
    }

    CompositionLocalProvider(LocalGmpColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = GmpShapes,
            content = content
        )
    }
}

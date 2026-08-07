package com.alltranslator.ui.theme

import com.alltranslator.domain.AppThemeMode
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/** @deprecated Use MaterialTheme.colorScheme — kept for any legacy refs */
val NavigationBlue = StitchColors.PrimaryContainer
val OnNavigationBlue = StitchColors.OnPrimaryContainer
val OnNavigationBlueMuted = StitchColors.OnSurfaceVariant

private val StitchDarkScheme = darkColorScheme(
    primary = StitchColors.Primary,
    onPrimary = StitchColors.OnPrimary,
    primaryContainer = StitchColors.PrimaryContainer,
    onPrimaryContainer = StitchColors.OnPrimaryContainer,
    secondary = StitchColors.Secondary,
    onSecondary = StitchColors.OnSecondary,
    secondaryContainer = StitchColors.SecondaryContainer,
    onSecondaryContainer = StitchColors.OnSecondaryContainer,
    tertiary = StitchColors.Tertiary,
    onTertiary = StitchColors.OnTertiary,
    tertiaryContainer = StitchColors.TertiaryContainer,
    background = StitchColors.Background,
    onBackground = StitchColors.OnBackground,
    surface = StitchColors.Surface,
    onSurface = StitchColors.OnSurface,
    onSurfaceVariant = StitchColors.OnSurfaceVariant,
    surfaceVariant = StitchColors.SurfaceVariant,
    surfaceContainerLowest = StitchColors.SurfaceContainerLowest,
    surfaceContainerLow = StitchColors.SurfaceContainerLow,
    surfaceContainer = StitchColors.SurfaceContainer,
    surfaceContainerHigh = StitchColors.SurfaceContainerHigh,
    surfaceContainerHighest = StitchColors.SurfaceContainerHighest,
    outline = StitchColors.Outline,
    outlineVariant = StitchColors.OutlineVariant,
    error = StitchColors.Error,
    onError = StitchColors.OnError,
    inversePrimary = StitchColors.InversePrimary,
)

/** Light / white theme — Nocturnal Precision companion palette */
private val StitchLightScheme = lightColorScheme(
    primary = Color(0xFF494BD6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1E0FF),
    onPrimaryContainer = Color(0xFF07006C),
    secondary = Color(0xFF006B5E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2F5E8),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFF92002A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDADB),
    background = Color(0xFFF8F9FC),
    onBackground = Color(0xFF1A1F33),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1F33),
    onSurfaceVariant = Color(0xFF5C6070),
    surfaceVariant = Color(0xFFE3E6F0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F4FA),
    surfaceContainer = Color(0xFFEDEEF6),
    surfaceContainerHigh = Color(0xFFE3E6F0),
    surfaceContainerHighest = Color(0xFFD8DCE8),
    outline = Color(0xFF747686),
    outlineVariant = Color(0xFFC7C4D7),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    inversePrimary = Color(0xFFC0C1FF),
)

private val StitchShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun TranslatorTheme(
    themeMode: AppThemeMode = AppThemeMode.Dark,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        AppThemeMode.Dark -> true
        AppThemeMode.Light -> false
        AppThemeMode.System -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDarkTheme) StitchDarkScheme else StitchLightScheme,
        typography = createStitchTypography(),
        shapes = StitchShapes,
    ) {
        content()
    }
}

/** Section label style (uppercase, accent) */
val stitchSectionLabel: TextStyle
    @Composable get() = StitchType.sectionLabel.copy(
        color = MaterialTheme.colorScheme.primary,
    )

@Composable
fun stitchBorderSubtle(): Color =
    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

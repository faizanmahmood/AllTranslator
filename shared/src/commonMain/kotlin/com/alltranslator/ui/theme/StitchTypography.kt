package com.alltranslator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

private val StitchFontFamily = FontFamily.SansSerif

private fun stitchTextStyle(
    weight: FontWeight,
    size: Float,
    lineHeight: Float,
    letterSpacing: Float = 0f,
): TextStyle = TextStyle(
    fontFamily = StitchFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)

/** Material 3–aligned type scale; single sans family for visual consistency. */
fun createStitchTypography(): Typography = Typography(
    displayLarge = stitchTextStyle(FontWeight.Normal, 57f, 64f, -0.25f),
    displayMedium = stitchTextStyle(FontWeight.Normal, 45f, 52f, 0f),
    displaySmall = stitchTextStyle(FontWeight.Normal, 36f, 44f, 0f),
    headlineLarge = stitchTextStyle(FontWeight.SemiBold, 32f, 40f, 0f),
    headlineMedium = stitchTextStyle(FontWeight.SemiBold, 28f, 36f, 0f),
    headlineSmall = stitchTextStyle(FontWeight.SemiBold, 24f, 32f, 0f),
    titleLarge = stitchTextStyle(FontWeight.Medium, 22f, 28f, 0f),
    titleMedium = stitchTextStyle(FontWeight.Medium, 16f, 24f, 0.15f),
    titleSmall = stitchTextStyle(FontWeight.Medium, 14f, 20f, 0.1f),
    bodyLarge = stitchTextStyle(FontWeight.Normal, 16f, 24f, 0.5f),
    bodyMedium = stitchTextStyle(FontWeight.Normal, 14f, 20f, 0.25f),
    bodySmall = stitchTextStyle(FontWeight.Normal, 12f, 16f, 0.4f),
    labelLarge = stitchTextStyle(FontWeight.Medium, 14f, 20f, 0.1f),
    labelMedium = stitchTextStyle(FontWeight.Medium, 12f, 16f, 0.5f),
    labelSmall = stitchTextStyle(FontWeight.Medium, 11f, 16f, 0.5f),
)

/** Semantic styles used across screens — prefer these over raw typography slots. */
object StitchType {
    val screenTitle: TextStyle
        @Composable get() = MaterialTheme.typography.headlineSmall

    val sectionTitle: TextStyle
        @Composable get() = MaterialTheme.typography.titleMedium

    val listTitle: TextStyle
        @Composable get() = MaterialTheme.typography.titleMedium

    val listSubtitle: TextStyle
        @Composable get() = MaterialTheme.typography.bodySmall

    val body: TextStyle
        @Composable get() = MaterialTheme.typography.bodyLarge

    val bodySecondary: TextStyle
        @Composable get() = MaterialTheme.typography.bodyMedium

    val caption: TextStyle
        @Composable get() = MaterialTheme.typography.bodySmall

    val chip: TextStyle
        @Composable get() = MaterialTheme.typography.labelLarge

    val navLabel: TextStyle
        @Composable get() = MaterialTheme.typography.labelMedium

    val sectionLabel: TextStyle
        @Composable get() = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.SemiBold,
        )

    val brandTitle: TextStyle
        @Composable get() = MaterialTheme.typography.titleLarge

    val languagePicker: TextStyle
        @Composable get() = MaterialTheme.typography.titleMedium

    val textField: TextStyle
        @Composable get() = MaterialTheme.typography.bodyLarge
}

@Composable
fun stitchTextFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
)

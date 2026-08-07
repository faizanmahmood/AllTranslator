package com.alltranslator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alltranslator.ui.theme.StitchColors
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.theme.stitchBorderSubtle

object StitchDimens {
    val ScreenPadding = 20.dp
    val StackGap = 12.dp
    val CardGap = 16.dp
    val SafeContentTop = 8.dp
    val BottomNavClearance = 88.dp
}

@Composable
fun Modifier.glassPanel(): Modifier {
    val shape = RoundedCornerShape(12.dp)
    return this
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f))
        .border(1.dp, stitchBorderSubtle(), shape)
}

@Composable
fun GradientBrandText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle? = null,
) {
    val resolvedStyle = style ?: StitchType.brandTitle
    Text(
        text = text,
        modifier = modifier,
        style = resolvedStyle.copy(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.secondary,
                ),
            ),
        ),
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glassPanel(),
        content = content,
    )
}

@Composable
fun StitchSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, stitchBorderSubtle(), RoundedCornerShape(12.dp)),
    ) {
        StitchSectionLabelText(
            text = title,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        HorizontalDivider(color = stitchBorderSubtle())
        Column(modifier = Modifier.padding(vertical = 4.dp), content = content)
    }
}

@Composable
fun StitchSettingsRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = StitchType.listTitle, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = StitchType.listSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke(this)
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = StitchColors.BorderSubtle,
    )
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    ),
                ),
                alpha = if (enabled) 1f else 0.4f,
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = StitchColors.SurfaceContainerLowest)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = StitchType.sectionTitle,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Column(
        modifier = modifier
            .glassPanel()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            label,
            style = StitchType.caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun LanguageCodeChip(
    code: String,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = code.uppercase(),
        style = StitchType.chip,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
fun RecentHistoryCard(
    sourceText: String,
    translatedText: String,
    sourceCode: String,
    targetCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(72.dp)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    sourceText,
                    style = StitchType.bodySecondary,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    translatedText,
                    style = StitchType.listTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    LanguageCodeChip(sourceCode, MaterialTheme.colorScheme.primary)
                    Text("→", style = StitchType.caption, color = MaterialTheme.colorScheme.outline)
                    LanguageCodeChip(targetCode, MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun StitchScreenContainer(
    modifier: Modifier = Modifier,
    safePaddingTop: Boolean = true,
    safePaddingBottom: Boolean = true,
    /** Extra scroll space above the bottom tab bar (main tabs only). */
    bottomNavClearance: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = StitchDimens.ScreenPadding)
            .then(
                if (safePaddingTop) {
                    Modifier.padding(top = StitchDimens.SafeContentTop)
                } else {
                    Modifier
                },
            )
            .then(
                if (safePaddingBottom) {
                    Modifier.navigationBarsPadding()
                } else {
                    Modifier
                },
            )
            .then(
                if (bottomNavClearance) {
                    Modifier.padding(bottom = StitchDimens.BottomNavClearance)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(StitchDimens.StackGap),
        content = content,
    )
}

package com.alltranslator.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.alltranslator.ui.theme.StitchType

@Composable
fun StitchScreenTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        text = text,
        modifier = modifier,
        style = StitchType.screenTitle,
        color = color,
    )
}

@Composable
fun StitchBodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Text(
        text = text,
        modifier = modifier,
        style = StitchType.body,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun StitchCaptionText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        style = StitchType.caption,
        color = color,
        textAlign = textAlign,
    )
}

@Composable
fun StitchSectionLabelText(
    text: String,
    modifier: Modifier = Modifier,
    uppercase: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = if (uppercase) text.uppercase() else text,
        modifier = modifier,
        style = StitchType.sectionLabel,
        color = color,
    )
}

@Composable
fun stitchDialogTitleStyle(): TextStyle = StitchType.sectionTitle

package com.alltranslator.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alltranslator.platform.rememberProfileImageBitmap
import com.alltranslator.ui.theme.StitchColors

@Composable
fun ProfileAvatar(
    imageBytes: ByteArray?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    initials: String = "AT",
    onClick: (() -> Unit)? = null,
    contentDescription: String = "Profile photo",
) {
    val bitmap = rememberProfileImageBitmap(imageBytes)
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(2.dp, StitchColors.Primary.copy(alpha = 0.3f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                modifier = Modifier.size(size),
                contentScale = ContentScale.Crop,
            )
        } else if (size <= 40.dp) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.55f),
            )
        } else {
            Text(
                text = initials,
                style = com.alltranslator.ui.theme.StitchType.sectionTitle,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

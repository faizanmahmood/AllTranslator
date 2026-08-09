package com.alltranslator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.alltranslator.ui.navigation.BottomTab
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.theme.stitchBorderSubtle

@Composable
fun StitchTopBar(
    title: String = "",
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit,
    profileImageBytes: ByteArray? = null,
    showBrandTitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .border(width = 1.dp, color = stitchBorderSubtle())
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(
                Icons.Default.Menu,
                contentDescription = "Open menu",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        if (showBrandTitle) {
            GradientBrandText(text = "All Translator", style = StitchType.brandTitle)
        } else {
            Text(
                text = title,
                style = StitchType.brandTitle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        ProfileAvatar(
            imageBytes = profileImageBytes,
            size = 32.dp,
            onClick = onProfileClick,
            contentDescription = "Profile — tap to change photo",
        )
    }
}

@Composable
fun StitchBottomBar(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.95f))
            .border(1.dp, stitchBorderSubtle(), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomTab.entries.forEach { tab ->
            StitchBottomNavItem(
                tab = tab,
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
            )
        }
    }
}

@Composable
private fun StitchBottomNavItem(
    tab: BottomTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val icon = when (tab) {
        BottomTab.Translate -> Icons.Default.Translate
        BottomTab.Chat -> Icons.AutoMirrored.Filled.Chat
        BottomTab.Camera -> Icons.Default.CameraAlt
        BottomTab.History -> Icons.Default.History
    }
    val bg = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = tab.label, tint = contentColor, modifier = Modifier.size(24.dp))
        Text(
            tab.label,
            style = StitchType.navLabel,
            color = contentColor,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

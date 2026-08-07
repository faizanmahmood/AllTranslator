package com.alltranslator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.alltranslator.ui.navigation.BottomTab
import com.alltranslator.ui.navigation.DrawerAction
import com.alltranslator.ui.navigation.DrawerDestination
import com.alltranslator.ui.navigation.SHOW_DRAWER_PROMO_ACTIONS
import com.alltranslator.ui.theme.StitchType
import com.alltranslator.ui.theme.stitchBorderSubtle

@Composable
fun AppDrawerSheet(
    selectedBottomTab: BottomTab,
    selectedDrawer: DrawerDestination?,
    profileImageBytes: ByteArray?,
    onProfileClick: () -> Unit,
    onBottomTabClick: (BottomTab) -> Unit,
    onDrawerDestinationClick: (DrawerDestination) -> Unit,
    onDrawerActionClick: (DrawerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(
        modifier = modifier.width(320.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 24.dp),
        ) {
            DrawerProfileHeader(
                profileImageBytes = profileImageBytes,
                onProfileClick = onProfileClick,
            )

            Spacer(modifier = Modifier.height(8.dp))

            BottomTab.entries.forEach { tab ->
                DrawerNavRow(
                    label = tab.label,
                    icon = when (tab) {
                        BottomTab.Translate -> Icons.Default.Translate
                        BottomTab.Chat -> Icons.AutoMirrored.Filled.Chat
                        BottomTab.Camera -> Icons.Default.CameraAlt
                        BottomTab.History -> Icons.Default.History
                    },
                    selected = selectedDrawer == null && selectedBottomTab == tab,
                    onClick = { onBottomTabClick(tab) },
                )
            }

            DrawerSectionDivider()

            DrawerDestination.entries.forEach { destination ->
                DrawerNavRow(
                    label = destination.title,
                    icon = when (destination) {
                        DrawerDestination.Offline -> Icons.Default.CloudDownload
                        DrawerDestination.Dictionary -> Icons.Default.Book
                        DrawerDestination.Settings -> Icons.Default.Settings
                        DrawerDestination.About -> Icons.Default.Info
                        DrawerDestination.Terms -> Icons.Default.Description
                    },
                    selected = selectedDrawer == destination,
                    onClick = { onDrawerDestinationClick(destination) },
                )
            }

            if (SHOW_DRAWER_PROMO_ACTIONS) {
                DrawerSectionDivider()
                DrawerAction.entries.forEach { action ->
                    DrawerNavRow(
                        label = action.title,
                        icon = when (action) {
                            DrawerAction.RateUs -> Icons.Default.Star
                            DrawerAction.MoreApps -> Icons.Default.Apps
                            DrawerAction.ShareApp -> Icons.Default.Share
                        },
                        selected = false,
                        onClick = { onDrawerActionClick(action) },
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "All Translator",
                style = StitchType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}

@Composable
private fun DrawerProfileHeader(
    profileImageBytes: ByteArray?,
    onProfileClick: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(
                imageBytes = profileImageBytes,
                onClick = onProfileClick,
                contentDescription = "Profile — tap to change photo",
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("All Translator", style = StitchType.sectionTitle)
                Text(
                    "Neural translation",
                    style = StitchType.caption,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .border(width = 1.dp, color = stitchBorderSubtle(), shape = RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.CloudDone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Online & offline modes",
                style = StitchType.bodySecondary,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DrawerSectionDivider() {
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 24.dp),
        color = stitchBorderSubtle(),
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    val bg = if (selected) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, style = StitchType.listTitle, color = contentColor)
    }
}

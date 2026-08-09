package com.alltranslator.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfilePictureDialog(
    hasPhoto: Boolean,
    canPick: Boolean,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text("Profile photo") },
        text = {
            Column {
                Text(
                    if (canPick) {
                        "Choose a photo from your gallery. It appears in the top bar and side menu."
                    } else {
                        "Profile photos are supported on Android in this build."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hasPhoto && canPick) {
                    TextButton(
                        onClick = onRemove,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text("Remove photo", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        },
        confirmButton = {
            if (canPick) {
                TextButton(onClick = onPick) {
                    Text("Choose photo")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

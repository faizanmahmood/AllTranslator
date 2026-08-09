package com.alltranslator.ui.platform

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Hardware back is Android-specific; iOS uses in-app navigation only.
}

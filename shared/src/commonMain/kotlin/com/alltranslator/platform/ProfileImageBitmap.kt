package com.alltranslator.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberProfileImageBitmap(imageBytes: ByteArray?): ImageBitmap?

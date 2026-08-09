package com.alltranslator.platform

object SpeechPermissionBridge {
    var hasRecordAudioPermission: () -> Boolean = { false }

    var requestRecordAudioPermission: (
        onGranted: () -> Unit,
        onDenied: (String) -> Unit,
    ) -> Unit = { _, onDenied ->
        onDenied("Microphone permission is not configured")
    }
}

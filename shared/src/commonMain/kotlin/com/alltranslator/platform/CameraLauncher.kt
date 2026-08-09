package com.alltranslator.platform

/** Android registers handlers from MainActivity; other platforms no-op. */
object CameraLauncher {
    var onImageCaptured: ((ByteArray) -> Unit)? = null
        set(value) {
            field = value
            val pending = pendingImageBytes
            if (value != null && pending != null) {
                pendingImageBytes = null
                value.invoke(pending)
            }
        }

    var onCaptureFinished: (() -> Unit)? = null

    var captureHandler: (() -> Unit)? = null
    var galleryHandler: (() -> Unit)? = null

    private var pendingImageBytes: ByteArray? = null

    fun deliverImage(bytes: ByteArray) {
        if (bytes.isEmpty()) return
        val handler = onImageCaptured
        if (handler != null) {
            handler.invoke(bytes)
            onCaptureFinished?.invoke()
        } else {
            pendingImageBytes = bytes
        }
    }

    fun requestCapture() {
        captureHandler?.invoke() ?: error("Camera not available on this platform")
    }

    fun requestGallery() {
        galleryHandler?.invoke() ?: captureHandler?.invoke() ?: error("Gallery not available on this platform")
    }
}

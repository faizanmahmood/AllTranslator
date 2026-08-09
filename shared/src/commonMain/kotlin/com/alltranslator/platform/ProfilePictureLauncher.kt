package com.alltranslator.platform

/** Android registers a gallery picker from MainActivity; other platforms no-op. */
object ProfilePictureLauncher {
    var onImagePicked: ((ByteArray) -> Unit)? = null
        set(value) {
            field = value
            val pending = pendingImageBytes
            if (value != null && pending != null) {
                pendingImageBytes = null
                value.invoke(pending)
            }
        }

    var pickHandler: (() -> Unit)? = null

    private var pendingImageBytes: ByteArray? = null

    fun deliverImage(bytes: ByteArray) {
        if (bytes.isEmpty()) return
        val handler = onImagePicked
        if (handler != null) {
            handler.invoke(bytes)
        } else {
            pendingImageBytes = bytes
        }
    }

    fun requestPick() {
        pickHandler?.invoke()
    }

    val isPickSupported: Boolean
        get() = pickHandler != null
}

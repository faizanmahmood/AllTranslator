package com.alltranslator

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.alltranslator.di.AndroidContextHolder
import com.alltranslator.di.androidContext
import com.alltranslator.platform.CameraLauncher
import com.alltranslator.platform.ProfilePictureLauncher
import com.alltranslator.platform.SpeechPermissionBridge
import kotlin.math.max
import kotlin.math.roundToInt
import com.alltranslator.platform.releaseAndroidSpeechService
import java.io.ByteArrayOutputStream
import java.io.File

class MainActivity : ComponentActivity() {

    private var pendingPhotoFile: File? = null

    private val pickVisualMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        deliverImage(readImageBytes(uri))
    }

    private val pickProfileImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        ProfilePictureLauncher.deliverImage(compressProfileImage(readImageBytes(uri)))
    }

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingPhotoFile
        pendingPhotoFile = null
        if (!success || file == null || !file.exists()) return@registerForActivityResult
        deliverImage(file.readBytes())
        file.delete()
    }

    private val takePicturePreview = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        bitmap ?: return@registerForActivityResult
        deliverImage(bitmap.toJpegBytes())
    }

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            pickVisualMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }
    }

    private var pendingSpeechGranted: (() -> Unit)? = null
    private var pendingSpeechDenied: ((String) -> Unit)? = null

    private val requestRecordAudioPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            pendingSpeechGranted?.invoke()
        } else {
            pendingSpeechDenied?.invoke("Microphone permission denied — enable it in Settings to use voice input")
        }
        pendingSpeechGranted = null
        pendingSpeechDenied = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        androidContext = applicationContext
        AndroidContextHolder.activity = this
        CameraLauncher.captureHandler = { openCamera() }
        CameraLauncher.galleryHandler = { openGallery() }
        ProfilePictureLauncher.pickHandler = { openProfileGallery() }
        SpeechPermissionBridge.hasRecordAudioPermission = {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        }
        SpeechPermissionBridge.requestRecordAudioPermission = { onGranted, onDenied ->
            if (SpeechPermissionBridge.hasRecordAudioPermission()) {
                onGranted()
            } else {
                pendingSpeechGranted = onGranted
                pendingSpeechDenied = onDenied
                requestRecordAudioPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
        setContent { App() }
    }

    override fun onDestroy() {
        releaseAndroidSpeechService()
        if (AndroidContextHolder.activity === this) {
            AndroidContextHolder.activity = null
        }
        super.onDestroy()
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openGallery() {
        pickVisualMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    private fun openProfileGallery() {
        pickProfileImage.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    private fun launchCamera() {
        runCatching { launchFullResolutionCamera() }
            .onFailure { takePicturePreview.launch(null) }
    }

    private fun launchFullResolutionCamera() {
        val file = File(cacheDir, "ocr_capture_${System.currentTimeMillis()}.jpg")
        pendingPhotoFile = file
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file,
        )
        takePicture.launch(uri)
    }

    private fun readImageBytes(uri: Uri): ByteArray {
        contentResolver.openInputStream(uri)?.use { stream ->
            return stream.readBytes()
        }
        val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
        return bitmap.toJpegBytes().also { bitmap.recycle() }
    }

    private fun Bitmap.toJpegBytes(quality: Int = 95): ByteArray {
        val stream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }

    private fun deliverImage(bytes: ByteArray) {
        CameraLauncher.deliverImage(bytes)
    }

    private fun compressProfileImage(bytes: ByteArray): ByteArray {
        val source = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return bytes
        val maxSide = 512
        val scale = minOf(
            maxSide.toFloat() / max(source.width, 1),
            maxSide.toFloat() / max(source.height, 1),
            1f,
        )
        val targetWidth = max(1, (source.width * scale).roundToInt())
        val targetHeight = max(1, (source.height * scale).roundToInt())
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true).also {
                if (it !== source) source.recycle()
            }
        } else {
            source
        }
        return scaled.toJpegBytes(quality = 88).also {
            if (scaled !== source) scaled.recycle()
        }
    }
}

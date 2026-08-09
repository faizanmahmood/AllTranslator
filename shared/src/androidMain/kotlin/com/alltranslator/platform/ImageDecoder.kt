package com.alltranslator.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Canvas
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.alltranslator.di.androidContext
import java.io.ByteArrayInputStream
import kotlin.math.max
import kotlin.math.roundToInt

internal object ImageDecoder {
    private const val MAX_EDGE = 3000
    private const val MIN_EDGE = 1600

    fun decodeForOcr(imageBytes: ByteArray): Bitmap {
        val rotation = readRotation(imageBytes)
        val decoded = decodeBitmap(imageBytes)
        val rotated = applyRotation(decoded, rotation)
        val enhanced = enhanceForOcr(rotated)
        if (enhanced !== rotated) rotated.recycle()
        return upscaleIfTooSmall(enhanced)
    }

    private fun decodeBitmap(imageBytes: ByteArray): Bitmap {
        val context = androidContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val source = android.graphics.ImageDecoder.createSource(imageBytes)
                return android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            error("Could not read image dimensions")
        }
        val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, MAX_EDGE)
        return BitmapFactory.decodeByteArray(
            imageBytes,
            0,
            imageBytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inMutable = true
            },
        ) ?: error("Could not decode image")
    }

    private fun enhanceForOcr(bitmap: Bitmap): Bitmap {
        val output = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(
                ColorMatrix().apply {
                    set(
                        floatArrayOf(
                            1.35f, 0f, 0f, 0f, -35f,
                            0f, 1.35f, 0f, 0f, -35f,
                            0f, 0f, 1.35f, 0f, -35f,
                            0f, 0f, 0f, 1f, 0f,
                        ),
                    )
                },
            )
        }
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return output
    }

    private fun readRotation(imageBytes: ByteArray): Int {
        return try {
            val exif = ExifInterface(ByteArrayInputStream(imageBytes))
            when (
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: Exception) {
            0
        }
    }

    private fun applyRotation(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap) bitmap.recycle()
        return rotated
    }

    private fun calculateSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var sample = 1
        while (width / sample > maxEdge || height / sample > maxEdge) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private fun upscaleIfTooSmall(bitmap: Bitmap): Bitmap {
        val longEdge = max(bitmap.width, bitmap.height)
        if (longEdge >= MIN_EDGE) return bitmap
        val scale = MIN_EDGE.toFloat() / longEdge
        val newW = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
        val newH = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bitmap, newW, newH, true)
        if (scaled != bitmap) bitmap.recycle()
        return scaled
    }
}

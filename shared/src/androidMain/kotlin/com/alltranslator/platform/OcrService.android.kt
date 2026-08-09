package com.alltranslator.platform

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

actual fun createOcrService(): OcrService = AndroidOcrService()

class AndroidOcrService : OcrService {
    private val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val chineseRecognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    private val devanagariRecognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    private val japaneseRecognizer = TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
    private val koreanRecognizer = TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())

    override suspend fun recognizeText(imageBytes: ByteArray, languageCode: String): String =
        withContext(Dispatchers.Default) {
            require(imageBytes.isNotEmpty()) { "Image is empty" }
            val bitmap = ImageDecoder.decodeForOcr(imageBytes)
            try {
                val recognizer = recognizerFor(languageCode)
                val rotations = listOf(0, 90, 180, 270)
                var lastError: String? = null
                for (rotation in rotations) {
                    val image = InputImage.fromBitmap(bitmap, rotation)
                    val text = runCatching { extractText(recognizer.process(image).await()) }
                        .getOrElse { e ->
                            lastError = e.message
                            ""
                        }
                    if (text.isNotBlank()) {
                        return@withContext text
                    }
                }
                error(
                    lastError?.let {
                        "No text found. Use a sharper photo, good lighting, and set source language to match the text."
                    } ?: "No text found. Set source language to match text in the image (e.g. English for English).",
                )
            } finally {
                bitmap.recycle()
            }
        }

    private suspend fun extractText(result: Text): String {
        val aggregated = result.text.trim()
        if (aggregated.isNotBlank()) return normalizeExtractedText(aggregated)
        val fromBlocks = result.textBlocks
            .flatMap { block -> block.lines }
            .flatMap { line -> line.elements }
            .joinToString(" ") { element -> element.text.trim() }
            .trim()
        if (fromBlocks.isNotBlank()) return normalizeExtractedText(fromBlocks)
        return ""
    }

    private fun recognizerFor(languageCode: String): TextRecognizer =
        when (scriptFor(languageCode)) {
            OcrScript.CHINESE -> chineseRecognizer
            OcrScript.DEVANAGARI -> devanagariRecognizer
            OcrScript.JAPANESE -> japaneseRecognizer
            OcrScript.KOREAN -> koreanRecognizer
            OcrScript.LATIN -> latinRecognizer
        }

    private fun normalizeExtractedText(raw: String): String =
        raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")

    private enum class OcrScript {
        LATIN,
        CHINESE,
        DEVANAGARI,
        JAPANESE,
        KOREAN,
    }

    private fun scriptFor(languageCode: String): OcrScript {
        val code = languageCode.lowercase().substringBefore('-')
        return when (code) {
            "zh", "zh-tw" -> OcrScript.CHINESE
            "hi", "mr", "ne", "sa", "bn", "pa", "gu", "ta", "te", "kn", "ml", "or", "as" -> OcrScript.DEVANAGARI
            "ja" -> OcrScript.JAPANESE
            "ko" -> OcrScript.KOREAN
            else -> OcrScript.LATIN
        }
    }
}

package com.alltranslator.platform

actual fun createOcrService(): OcrService = object : OcrService {
    override suspend fun recognizeText(imageBytes: ByteArray, languageCode: String): String {
        error("Camera OCR on iOS will be added in a future update")
    }
}

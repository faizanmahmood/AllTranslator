package com.alltranslator.platform

interface OcrService {
    /**
     * @param languageCode Source language hint (e.g. "en", "hi") for script-specific OCR on Android.
     */
    suspend fun recognizeText(imageBytes: ByteArray, languageCode: String = "en"): String
}

expect fun createOcrService(): OcrService

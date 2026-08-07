package com.alltranslator.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class MyMemoryApi(private val client: HttpClient) {
    suspend fun translate(text: String, sourceCode: String, targetCode: String): String {
        val normalizedSource = normalizeCode(sourceCode)
        val normalizedTarget = normalizeCode(targetCode)
        val response: MyMemoryResponse = client.get("https://api.mymemory.translated.net/get") {
            parameter("q", text)
            parameter("langpair", "$normalizedSource|$normalizedTarget")
        }.body()
        val translated = response.responseData.translatedText.trim()
        if (translated.isBlank() || translated.equals(text, ignoreCase = true) && response.responseStatus != 200) {
            error(response.responseDetails.ifBlank { "Translation failed" })
        }
        return translated
    }

    private fun normalizeCode(code: String): String = when (code.lowercase()) {
        "zh-tw" -> "zh-TW"
        "zh" -> "zh-CN"
        else -> code.substringBefore('-').lowercase()
    }
}

@Serializable
private data class MyMemoryResponse(
    @SerialName("responseData") val responseData: ResponseData,
    @SerialName("responseStatus") val responseStatus: Int = 200,
    @SerialName("responseDetails") val responseDetails: String = "",
)

@Serializable
private data class ResponseData(
    @SerialName("translatedText") val translatedText: String,
)

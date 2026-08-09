package com.alltranslator.platform

import com.alltranslator.data.LanguageCatalog
import com.alltranslator.data.PreferencesStore
import com.alltranslator.data.network.isNetworkError
import com.alltranslator.data.network.userFriendlyNetworkMessage
import com.alltranslator.data.remote.MyMemoryApi
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

actual fun createTranslationEngine(
    onlineApi: MyMemoryApi,
    preferences: PreferencesStore,
): TranslationEngine = AndroidMlKitTranslationEngine(onlineApi, preferences)

class AndroidMlKitTranslationEngine(
    private val onlineApi: MyMemoryApi,
    private val preferences: PreferencesStore,
) : TranslationEngine {
    private val online = OnlineTranslationEngine(onlineApi)
    private val modelManager = RemoteModelManager.getInstance()

    override suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String,
        preferOffline: Boolean,
    ): TranslationEngineResult {
        if (preferOffline) {
            tryOffline(text, sourceCode, targetCode)?.let { return it }
            if (canUseMlKit(sourceCode, targetCode)) {
                error(
                    "Offline packs not ready. Open the Offline tab, download ${sourceCode.uppercase()} " +
                        "and ${targetCode.uppercase()}, then try again.",
                )
            }
        }

        return try {
            translateOnline(text, sourceCode, targetCode)
        } catch (e: Exception) {
            if (isNetworkError(e)) {
                tryOffline(text, sourceCode, targetCode)?.let { return it }
                throw Exception(userFriendlyNetworkMessage(e), e)
            }
            throw e
        }
    }

    private suspend fun tryOffline(
        text: String,
        sourceCode: String,
        targetCode: String,
    ): TranslationEngineResult? {
        if (!canUseMlKit(sourceCode, targetCode)) return null
        val sourceMl = toMlKitCode(sourceCode) ?: return null
        val targetMl = toMlKitCode(targetCode) ?: return null
        if (!isModelDownloaded(sourceMl) || !isModelDownloaded(targetMl)) return null
        return try {
            val translator = buildTranslator(sourceMl, targetMl)
            val translated = translator.translate(text).await()
            translator.close()
            TranslationEngineResult(translated, wasOffline = true)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun translateOnline(
        text: String,
        sourceCode: String,
        targetCode: String,
    ): TranslationEngineResult = online.translate(text, sourceCode, targetCode, preferOffline = false)

    override suspend fun isLanguageDownloaded(languageCode: String): Boolean {
        val mlCode = toMlKitCode(languageCode) ?: return false
        return isModelDownloaded(mlCode)
    }

    override suspend fun downloadLanguage(languageCode: String, onProgress: (Float) -> Unit) {
        val mlCode = toMlKitCode(languageCode)
            ?: throw IllegalArgumentException("Offline pack not available for $languageCode")
        val english = TranslateLanguage.ENGLISH
        val conditions = DownloadConditions.Builder()
            .apply {
                if (!preferences.allowMobileDataDownloads) {
                    requireWifi()
                }
            }
            .build()

        suspendCoroutine { cont ->
            val toEn = Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(mlCode)
                    .setTargetLanguage(english)
                    .build(),
            )
            onProgress(0.2f)
            toEn.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    onProgress(0.6f)
                    val fromEn = Translation.getClient(
                        TranslatorOptions.Builder()
                            .setSourceLanguage(english)
                            .setTargetLanguage(mlCode)
                            .build(),
                    )
                    fromEn.downloadModelIfNeeded(conditions)
                        .addOnSuccessListener {
                            onProgress(1f)
                            toEn.close()
                            fromEn.close()
                            cont.resume(Unit)
                        }
                        .addOnFailureListener { e ->
                            toEn.close()
                            fromEn.close()
                            cont.resumeWithException(e)
                        }
                }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
    }

    override suspend fun deleteLanguage(languageCode: String) {
        val mlCode = toMlKitCode(languageCode) ?: return
        val model = TranslateRemoteModel.Builder(mlCode).build()
        modelManager.deleteDownloadedModel(model)
    }

    private suspend fun isModelDownloaded(mlCode: String): Boolean =
        try {
            val model = TranslateRemoteModel.Builder(mlCode).build()
            modelManager.isModelDownloaded(model).await()
        } catch (_: Exception) {
            false
        }

    private fun buildTranslator(sourceMl: String, targetMl: String): Translator =
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(sourceMl)
                .setTargetLanguage(targetMl)
                .build(),
        )

    private fun canUseMlKit(sourceCode: String, targetCode: String): Boolean =
        toMlKitCode(sourceCode) != null && toMlKitCode(targetCode) != null

    private fun toMlKitCode(code: String): String? {
        val normalized = code.lowercase().substringBefore('-')
        val mapped = when (normalized) {
            "zh" -> TranslateLanguage.CHINESE
            "zh-tw" -> TranslateLanguage.CHINESE
            else -> normalized
        }
        return TranslateLanguage.fromLanguageTag(mapped)
            ?: LanguageCatalog.byCode(code)?.let {
                TranslateLanguage.fromLanguageTag(it.code.substringBefore('-').lowercase())
            }
    }
}

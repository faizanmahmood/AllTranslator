package com.alltranslator.data.remote

import com.alltranslator.domain.DictionaryEntry
import com.alltranslator.domain.Meaning
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

class DictionaryApi(private val client: HttpClient) {
    suspend fun lookup(word: String, languageCode: String = "en"): DictionaryEntry? {
        val lang = languageCode.substringBefore('-').lowercase()
        if (lang != "en") return null
        val response = client.get("https://api.dictionaryapi.dev/api/v2/entries/en/${word.trim()}")
        if (response.status == HttpStatusCode.NotFound) return null
        if (response.status.value !in 200..299) return null
        val entries: List<ApiEntry> = response.body()
        val first = entries.firstOrNull() ?: return null
        return DictionaryEntry(
            word = first.word,
            phonetic = first.phonetic ?: first.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text,
            meanings = first.meanings.map { meaning ->
                Meaning(
                    partOfSpeech = meaning.partOfSpeech,
                    definitions = meaning.definitions.mapNotNull { it.definition }.take(3),
                    synonyms = meaning.synonyms.take(5),
                    antonyms = meaning.antonyms.take(5),
                )
            },
        )
    }
}

@Serializable
private data class ApiEntry(
    val word: String,
    val phonetic: String? = null,
    val phonetics: List<Phonetic> = emptyList(),
    val meanings: List<ApiMeaning> = emptyList(),
)

@Serializable
private data class Phonetic(val text: String? = null)

@Serializable
private data class ApiMeaning(
    val partOfSpeech: String,
    val definitions: List<ApiDefinition> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
)

@Serializable
private data class ApiDefinition(val definition: String? = null)

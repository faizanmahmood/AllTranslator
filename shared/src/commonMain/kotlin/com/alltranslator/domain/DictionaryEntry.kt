package com.alltranslator.domain

data class DictionaryEntry(
    val word: String,
    val phonetic: String?,
    val meanings: List<Meaning>,
)

data class Meaning(
    val partOfSpeech: String,
    val definitions: List<String>,
    val synonyms: List<String>,
    val antonyms: List<String>,
)

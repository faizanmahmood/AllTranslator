package com.alltranslator.domain

import kotlinx.serialization.Serializable

@Serializable
data class Language(
    val code: String,
    val name: String,
    val nativeName: String = name,
    val supportsOffline: Boolean = false,
) {
    val displayLabel: String
        get() = if (nativeName != name) "$name ($nativeName)" else name
}

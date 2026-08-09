package com.alltranslator.data.network

fun isNetworkError(throwable: Throwable): Boolean {
    val message = throwable.message?.lowercase().orEmpty()
    return message.contains("unable to resolve host") ||
        message.contains("unknown host") ||
        message.contains("no address associated") ||
        message.contains("failed to connect") ||
        message.contains("network is unreachable") ||
        message.contains("connection refused") ||
        message.contains("timeout") ||
        message.contains("socket") ||
        throwable.cause?.let { isNetworkError(it) } == true
}

fun userFriendlyNetworkMessage(throwable: Throwable): String =
    when {
        throwable.message?.contains("unable to resolve host", ignoreCase = true) == true ->
            "Cannot reach translation server. Check internet/DNS, or download Offline packs (Offline tab) and use Offline mode."
        isNetworkError(throwable) ->
            "No internet connection. Download language packs from the Offline tab, then switch mode to Offline."
        else -> throwable.message ?: "Translation failed"
    }

package com.alltranslator.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android

actual fun createHttpClient(): HttpClient = createBaseHttpClient(
    Android.create {
        connectTimeout = 30_000
        socketTimeout = 30_000
    },
)

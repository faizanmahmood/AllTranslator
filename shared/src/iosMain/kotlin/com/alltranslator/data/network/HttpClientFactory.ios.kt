package com.alltranslator.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createHttpClient(): HttpClient = createBaseHttpClient(Darwin.create())

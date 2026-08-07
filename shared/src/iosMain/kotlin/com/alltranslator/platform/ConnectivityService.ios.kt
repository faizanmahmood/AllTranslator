package com.alltranslator.platform

actual fun createConnectivityService(): ConnectivityService = object : ConnectivityService {
    override fun isOnline(): Boolean = true
}

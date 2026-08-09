package com.alltranslator.platform

interface ConnectivityService {
    fun isOnline(): Boolean
}

expect fun createConnectivityService(): ConnectivityService

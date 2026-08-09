package com.alltranslator.platform

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.alltranslator.di.androidContext

actual fun createConnectivityService(): ConnectivityService = object : ConnectivityService {
    override fun isOnline(): Boolean {
        val context = androidContext ?: return true
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return true
        val network = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

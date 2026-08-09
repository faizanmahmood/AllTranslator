package com.alltranslator.platform

interface AppPromotion {
    fun rateApp()
    fun shareApp()
    fun openMoreApps()
}

expect fun createAppPromotion(): AppPromotion

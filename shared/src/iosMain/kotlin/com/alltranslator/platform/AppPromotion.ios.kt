package com.alltranslator.platform

actual fun createAppPromotion(): AppPromotion = IosAppPromotion()

class IosAppPromotion : AppPromotion {
    override fun rateApp() = Unit
    override fun shareApp() = Unit
    override fun openMoreApps() = Unit
}

package com.alltranslator.platform

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import com.alltranslator.di.AndroidContextHolder

actual fun createAppPromotion(): AppPromotion = AndroidAppPromotion()

class AndroidAppPromotion : AppPromotion {
    private val context get() = AndroidContextHolder.activity ?: AndroidContextHolder.context

    override fun rateApp() {
        val ctx = context ?: return
        val packageName = ctx.packageName
        val marketUri = Uri.parse("market://details?id=$packageName")
        val webUri = Uri.parse(
            "https://play.google.com/store/apps/details?id=${AppStoreInfo.PLAY_STORE_PACKAGE}",
        )
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, marketUri))
        } catch (_: ActivityNotFoundException) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    override fun shareApp() {
        val ctx = context ?: return
        val link = "https://play.google.com/store/apps/details?id=${AppStoreInfo.PLAY_STORE_PACKAGE}"
        val message = "Check out ${AppStoreInfo.APP_NAME} — translate 100+ languages offline and online:\n$link"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, AppStoreInfo.APP_NAME)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        ctx.startActivity(Intent.createChooser(intent, "Share ${AppStoreInfo.APP_NAME}"))
    }

    override fun openMoreApps() {
        val ctx = context ?: return
        val searchUri = Uri.parse(
            "https://play.google.com/store/search?q=${AppStoreInfo.PLAY_STORE_DEVELOPER_QUERY}&c=apps",
        )
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, searchUri))
        } catch (_: ActivityNotFoundException) {
            // No store app — ignore
        }
    }
}

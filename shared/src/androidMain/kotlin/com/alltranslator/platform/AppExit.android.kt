package com.alltranslator.platform

import com.alltranslator.di.AndroidContextHolder

actual fun exitApplication() {
    AndroidContextHolder.activity?.finish()
}

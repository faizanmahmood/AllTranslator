package com.alltranslator.di

import android.app.Activity
import android.content.Context

object AndroidContextHolder {
    var context: Context? = null
    var activity: Activity? = null
}

var androidContext: Context?
    get() = AndroidContextHolder.context
    set(value) {
        AndroidContextHolder.context = value
    }

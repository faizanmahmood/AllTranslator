package com.alltranslator.platform

import com.alltranslator.data.PreferencesStore
import com.alltranslator.data.remote.MyMemoryApi

actual fun createTranslationEngine(
    onlineApi: MyMemoryApi,
    preferences: PreferencesStore,
): TranslationEngine = OnlineTranslationEngine(onlineApi)

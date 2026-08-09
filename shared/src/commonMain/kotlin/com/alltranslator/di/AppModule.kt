package com.alltranslator.di

import com.alltranslator.data.HistoryRepository
import com.alltranslator.data.PreferencesStore
import com.alltranslator.data.TranslationRepository
import com.alltranslator.data.network.createHttpClient
import com.alltranslator.data.remote.DictionaryApi
import com.alltranslator.data.remote.MyMemoryApi
import com.alltranslator.platform.createAppPromotion
import com.alltranslator.platform.createConnectivityService
import com.alltranslator.platform.createLanguageIdentificationService
import com.alltranslator.platform.createOcrService
import com.alltranslator.platform.createSpeechService
import com.alltranslator.platform.createTranslationEngine
import com.alltranslator.presentation.conversation.ConversationViewModel
import com.alltranslator.presentation.dictionary.DictionaryViewModel
import com.alltranslator.presentation.history.HistoryViewModel
import com.alltranslator.presentation.languages.LanguagePacksViewModel
import com.alltranslator.presentation.onboarding.OnboardingViewModel
import com.alltranslator.presentation.profile.UserProfileViewModel
import com.alltranslator.presentation.settings.SettingsViewModel
import com.alltranslator.ui.theme.AppThemeController
import com.alltranslator.presentation.translator.TranslatorViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single { Settings() }
    single { PreferencesStore(get()) }
    single { AppThemeController(get()) }
    single { createTranslationEngine(get(), get()) }
    single { createConnectivityService() }
    single { createSpeechService() }
    single { createAppPromotion() }
    single { createOcrService() }
    single { createLanguageIdentificationService() }
    single { MyMemoryApi(get()) }
    single { DictionaryApi(get()) }
    single { HistoryRepository(get()) }
    single { TranslationRepository(get(), get(), get(), get()) }

    viewModel { TranslatorViewModel(get(), get(), get(), get()) }
    viewModel { ConversationViewModel(get(), get()) }
    viewModel { HistoryViewModel(get()) }
    viewModel { LanguagePacksViewModel(get(), get()) }
    viewModel { DictionaryViewModel(get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { UserProfileViewModel(get()) }
}

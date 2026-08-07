package com.alltranslator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.alltranslator.di.appModule
import com.alltranslator.ui.AppShell
import com.alltranslator.ui.theme.AppThemeController
import com.alltranslator.ui.theme.TranslatorTheme
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    KoinApplication(application = { modules(appModule) }) {
        val themeController: AppThemeController = koinInject()
        val themeMode by themeController.themeMode.collectAsState()
        TranslatorTheme(themeMode = themeMode) {
            AppShell(appVersion = "1.0.1")
        }
    }
}

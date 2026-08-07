package com.alltranslator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.alltranslator.presentation.onboarding.OnboardingViewModel
import com.alltranslator.presentation.profile.UserProfileViewModel
import com.alltranslator.presentation.translator.TranslatorViewModel
import com.alltranslator.platform.AppPromotion
import com.alltranslator.platform.exitApplication
import com.alltranslator.ui.components.AppDrawerSheet
import com.alltranslator.ui.components.ExitAppDialog
import com.alltranslator.ui.components.ProfilePictureDialog
import com.alltranslator.ui.components.StitchBottomBar
import com.alltranslator.ui.components.StitchTopBar
import com.alltranslator.ui.components.isImeVisible
import com.alltranslator.ui.platform.PlatformBackHandler
import com.alltranslator.ui.navigation.BottomTab
import com.alltranslator.ui.navigation.DrawerAction
import com.alltranslator.ui.navigation.DrawerDestination
import com.alltranslator.ui.screens.AboutScreen
import com.alltranslator.ui.screens.CameraScreen
import com.alltranslator.ui.screens.ConversationScreen
import com.alltranslator.ui.screens.DictionaryScreen
import com.alltranslator.ui.screens.HistoryScreen
import com.alltranslator.ui.screens.LanguagePacksScreen
import com.alltranslator.ui.screens.OnboardingScreen
import com.alltranslator.ui.screens.SplashScreen
import com.alltranslator.ui.screens.SettingsScreen
import com.alltranslator.ui.screens.TermsScreen
import com.alltranslator.ui.screens.TranslateScreen
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppShell(appVersion: String = "1.0.1") {
    val onboardingVm: OnboardingViewModel = koinViewModel()
    var showSplash by remember { mutableStateOf(true) }
    var showOnboarding by remember { mutableStateOf(!onboardingVm.isComplete()) }
    var bottomTab by remember { mutableStateOf(BottomTab.Translate) }
    var drawerScreen by remember { mutableStateOf<DrawerDestination?>(null) }
    val translatorVm: TranslatorViewModel = koinViewModel()
    val appPromotion: AppPromotion = koinInject()
    val profileVm: UserProfileViewModel = koinViewModel()
    val profileImageBytes by profileVm.profileImageBytes.collectAsState()
    var showProfileDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = androidx.compose.material3.DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val openProfilePicker = {
        showProfileDialog = true
    }

    when {
        showSplash -> {
            SplashScreen(onFinished = { showSplash = false })
            return
        }
        showOnboarding -> {
            OnboardingScreen(onFinished = { showOnboarding = false })
            return
        }
    }

    val keyboardVisible = isImeVisible()
    val showMainChrome = drawerScreen == null
    val isOnTranslateHome = drawerScreen == null && bottomTab == BottomTab.Translate

    PlatformBackHandler {
        when {
            showExitDialog -> showExitDialog = false
            showProfileDialog -> showProfileDialog = false
            drawerState.isOpen -> scope.launch { drawerState.close() }
            !isOnTranslateHome -> {
                drawerScreen = null
                bottomTab = BottomTab.Translate
            }
            else -> showExitDialog = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerSheet(
                selectedBottomTab = bottomTab,
                selectedDrawer = drawerScreen,
                profileImageBytes = profileImageBytes,
                onProfileClick = openProfilePicker,
                onBottomTabClick = { tab ->
                    drawerScreen = null
                    bottomTab = tab
                    scope.launch { drawerState.close() }
                },
                onDrawerDestinationClick = { destination ->
                    drawerScreen = destination
                    scope.launch { drawerState.close() }
                },
                onDrawerActionClick = { action ->
                    when (action) {
                        DrawerAction.RateUs -> appPromotion.rateApp()
                        DrawerAction.MoreApps -> appPromotion.openMoreApps()
                        DrawerAction.ShareApp -> appPromotion.shareApp()
                    }
                    scope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                StitchTopBar(
                    showBrandTitle = true,
                    profileImageBytes = profileImageBytes,
                    onProfileClick = openProfilePicker,
                    onMenuClick = {
                        scope.launch {
                            if (drawerState.isOpen) drawerState.close() else drawerState.open()
                        }
                    },
                )
            },
            bottomBar = {
                if (!keyboardVisible && showMainChrome) {
                    StitchBottomBar(
                        selectedTab = bottomTab,
                        onTabSelected = { tab ->
                            drawerScreen = null
                            bottomTab = tab
                        },
                    )
                }
            },
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                when (drawerScreen) {
                    DrawerDestination.Offline -> LanguagePacksScreen()
                    DrawerDestination.Dictionary -> DictionaryScreen()
                    DrawerDestination.Settings -> SettingsScreen()
                    DrawerDestination.About -> AboutScreen(
                        appVersion = appVersion,
                        onRateApp = { appPromotion.rateApp() },
                        onShareApp = { appPromotion.shareApp() },
                    )
                    DrawerDestination.Terms -> TermsScreen()
                    null -> when (bottomTab) {
                        BottomTab.Translate -> TranslateScreen(
                            viewModel = translatorVm,
                            onNavigateToChat = { bottomTab = BottomTab.Chat },
                            onNavigateToCamera = { bottomTab = BottomTab.Camera },
                            onNavigateToHistory = { bottomTab = BottomTab.History },
                            onNavigateToDictionary = { drawerScreen = DrawerDestination.Dictionary },
                        )
                        BottomTab.Chat -> ConversationScreen()
                        BottomTab.Camera -> CameraScreen(viewModel = translatorVm)
                        BottomTab.History -> HistoryScreen(
                            onOpenEntry = { source, translated ->
                                translatorVm.pasteFromHistory(source, translated)
                                bottomTab = BottomTab.Translate
                            },
                        )
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        ExitAppDialog(
            onConfirm = {
                showExitDialog = false
                exitApplication()
            },
            onDismiss = { showExitDialog = false },
        )
    }

    if (showProfileDialog) {
        ProfilePictureDialog(
            hasPhoto = profileImageBytes != null,
            canPick = profileVm.canPickProfilePicture,
            onPick = {
                showProfileDialog = false
                profileVm.pickProfilePicture()
            },
            onRemove = {
                showProfileDialog = false
                profileVm.removeProfilePicture()
            },
            onDismiss = { showProfileDialog = false },
        )
    }
}

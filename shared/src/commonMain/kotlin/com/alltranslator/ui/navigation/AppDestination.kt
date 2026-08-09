package com.alltranslator.ui.navigation

enum class BottomTab(val label: String) {
    Translate("Translate"),
    Chat("Chat"),
    Camera("Camera"),
    History("History"),
}

enum class DrawerDestination(val title: String) {
    Offline("Offline languages"),
    Dictionary("Dictionary"),
    Settings("Settings"),
    About("About"),
    Terms("Terms & conditions"),
}

enum class DrawerAction(val title: String) {
    RateUs("Rate us"),
    MoreApps("More apps"),
    ShareApp("Share app"),
}

/** Set to true when Rate us / More apps / Share app are ready for release. */
const val SHOW_DRAWER_PROMO_ACTIONS = false

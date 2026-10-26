package com.example.languagelearning.core.ui.navigation

/** Các thao tác điều hướng và callback từ màn hình. */
class ScreenActions(
    val navigate: (String) -> Unit = {},
    val back: () -> Unit = {},
    val perform: (String) -> Unit = {   },
    val replace: (String) -> Unit = navigate,
) {
    companion object { val Preview = ScreenActions() }
}

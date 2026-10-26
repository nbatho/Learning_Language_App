package com.example.languagelearning.core.ui.navigation

/** Pure navigation callbacks; operations are connected to each feature later. */
class ScreenActions(
    val navigate: (String) -> Unit = {},
    val back: () -> Unit = {},
    val perform: (String) -> Unit = { /* TO-DO: Connect an operation to its feature ViewModel. */ },
    val replace: (String) -> Unit = navigate,
) {
    companion object { val Preview = ScreenActions() }
}

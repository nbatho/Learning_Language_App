package com.example.languagelearning.feature.lookup.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

enum class SearchHistoryState { Available, Empty }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Available: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6076
 * Empty: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6407
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun SearchHistoryScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: SearchHistoryState = SearchHistoryState.Available,
) {
    V2Screen(if (state == SearchHistoryState.Available) LookupRoutes.SearchHistoryAvailable else LookupRoutes.SearchHistoryEmpty, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchHistoryScreenAvailablePreview() {
    StudyChineseTheme { SearchHistoryScreen(state = SearchHistoryState.Available) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchHistoryScreenEmptyPreview() {
    StudyChineseTheme { SearchHistoryScreen(state = SearchHistoryState.Empty) }
}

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

/** Hiển thị lịch sử tra cứu hoặc trạng thái chưa có dữ liệu. */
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

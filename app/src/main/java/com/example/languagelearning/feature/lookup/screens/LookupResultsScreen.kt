package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

enum class LookupResultSource { Search, History }

@Composable
fun LookupResultsScreen(actions: ScreenActions = ScreenActions.Preview, source: LookupResultSource = LookupResultSource.Search) {
    V2Screen(if (source == LookupResultSource.Search) LookupRoutes.LookupResults else LookupRoutes.HistoryResults, actions)
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsPreview() { StudyChineseTheme { LookupResultsScreen() } }

@Preview(showBackground = true)
@Composable
private fun HistoryResultsPreview() { StudyChineseTheme { LookupResultsScreen(source = LookupResultSource.History) } }

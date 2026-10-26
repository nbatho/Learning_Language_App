package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

/** Language-specific Figma layouts share a single destination UI contract. */
@Composable
fun WordDetailsScreen(actions: ScreenActions = ScreenActions.Preview, language: LookupLanguage = LookupLanguage.Chinese) {
    V2Screen(if (language == LookupLanguage.Chinese) LookupRoutes.WordChinese else LookupRoutes.WordEnglish, actions)
}

@Preview(showBackground = true)
@Composable
private fun ChineseWordPreview() { StudyChineseTheme { WordDetailsScreen() } }

@Preview(showBackground = true)
@Composable
private fun EnglishWordPreview() { StudyChineseTheme { WordDetailsScreen(language = LookupLanguage.English) } }

package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

enum class AddedCardLanguage { Chinese, English }

/** Thông báo kết quả thêm thẻ ôn tập. */
@Composable
fun CardAddedScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: AddedCardLanguage = AddedCardLanguage.Chinese,
) {
    V2Screen(if (state == AddedCardLanguage.Chinese) LookupRoutes.CardAddedChinese else LookupRoutes.CardAddedEnglish, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenChinesePreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenEnglishPreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.English) }
}

/** Chưa có từ này */
@Composable
fun WordNotFoundScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.WordNotFound, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WordNotFoundScreenPreview() {
    StudyChineseTheme { WordNotFoundScreen() }
}

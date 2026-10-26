package com.example.languagelearning.feature.review.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.review.navigation.ReviewRoutes

/** Thêm một bước tiến */
@Composable
fun ReviewResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(ReviewRoutes.ReviewResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ReviewResultScreenPreview() {
    StudyChineseTheme { ReviewResultScreen() }
}

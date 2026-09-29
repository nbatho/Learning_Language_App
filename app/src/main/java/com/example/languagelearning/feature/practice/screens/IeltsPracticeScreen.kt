package com.example.languagelearning.feature.practice.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor

/** Figma PRACTICE-07, report 1.6. Writing and self-practice Speaking are separate. */
@Composable
fun IeltsPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen {
        StudyHeader("Tiếng Anh · Luyện tập", stringResource(R.string.writing_hub_title), stringResource(R.string.writing_hub_subtitle))
        StudyNavigationRow(stringResource(R.string.writing_arrange), stringResource(R.string.writing_arrange_description),
            onClick = { actions.navigate("PRACTICE-08") })
        StudyNavigationRow(stringResource(R.string.writing_gap), stringResource(R.string.writing_gap_description),
            onClick = { actions.navigate("PRACTICE-20") })
        StudyNavigationRow(stringResource(R.string.practice_07_008), stringResource(R.string.practice_07_009),
            onClick = { actions.navigate("PRACTICE-09") })
        StudyPanel(color = StudyColor.Highlight) {
            StudyText(stringResource(R.string.writing_no_band))
        }
    }
}

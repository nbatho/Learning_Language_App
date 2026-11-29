package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.AssessmentRubric
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.assessment.skillLabel

/** Tiêu chí chấm */
@Composable
fun ScoringCriteriaScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ScoringCriteria, actions)
}

@Composable
internal fun LiveScoringCriteriaScreen(rubrics: List<AssessmentRubric>, actions: ScreenActions) {
    StudyScreen {
        V2TopBar(
            stringResource(R.string.v2_test_10_001),
            stringResource(R.string.v2_test_10_002),
            actions.back,
        )
        if (rubrics.isEmpty()) StudyText(stringResource(R.string.assessment_rubric_unavailable))
        rubrics.forEach { rubric ->
            StudyText(skillLabel(rubric.skill), size = 18, weight = FontWeight.ExtraBold)
            if (rubric.criteria.isEmpty()) StudyText(stringResource(R.string.assessment_rubric_unavailable))
            rubric.criteria.forEach { criterion ->
                var expanded by remember(criterion) { mutableStateOf(false) }
                StudyPanel {
                    StudyText(criterion.title, weight = FontWeight.ExtraBold)
                    criterion.description?.let { StudyText(it) }
                    if (criterion.levels.isNotEmpty()) {
                        StudyButton(
                            stringResource(if (expanded) R.string.assessment_rubric_hide_levels else R.string.assessment_rubric_show_levels),
                            { expanded = !expanded },
                            background = StudyColor.Surface,
                            border = StudyColor.Outline,
                        )
                        if (expanded) criterion.levels.forEachIndexed { index, level ->
                            StudyText(stringResource(R.string.assessment_rubric_level, index, level))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ScoringCriteriaScreenPreview() {
    StudyChineseTheme { ScoringCriteriaScreen() }
}

/** Yêu cầu xem lại */
@Composable
fun RequestReviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.RequestReview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestReviewScreenPreview() {
    StudyChineseTheme { RequestReviewScreen() }
}

/** Đã gửi yêu cầu */
@Composable
fun ReviewRequestedScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ReviewRequested, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ReviewRequestedScreenPreview() {
    StudyChineseTheme { ReviewRequestedScreen() }
}

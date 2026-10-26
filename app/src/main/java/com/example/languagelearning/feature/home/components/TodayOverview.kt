package com.example.languagelearning.feature.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes

/** Shared layout for the two course-specific Home frames; all values remain preview data. */
@Composable
fun TodayOverview(ielts: Boolean, actions: ScreenActions) {
    StudyScreen {
        StudyHeader(
            stringResource(if (ielts) R.string.home_02_001 else R.string.home_01_001),
            stringResource(if (ielts) R.string.redesign_ielts_title else R.string.redesign_home_title),
            stringResource(R.string.redesign_home_subtitle),
        )
        StudyPanel(color = StudyColor.Primary, onClick = { actions.navigate(if (ielts) LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview) }) {
            StudyText(stringResource(R.string.redesign_next_lesson), size = 12, lineHeight = 17,
                weight = FontWeight.Bold, color = StudyColor.OnPrimary)
            StudyText(stringResource(if (ielts) R.string.home_02_009 else R.string.home_01_009),
                size = 20, lineHeight = 28, weight = FontWeight.ExtraBold, color = StudyColor.OnPrimary)
            StudyText(stringResource(if (ielts) R.string.redesign_ielts_lesson_duration else R.string.redesign_hsk_lesson_duration),
                size = 15, lineHeight = 21, weight = FontWeight.Bold, color = StudyColor.OnPrimary)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(0.36f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StudyText(stringResource(R.string.redesign_streak), size = 24, lineHeight = 34, weight = FontWeight.ExtraBold)
                StudyText(stringResource(R.string.redesign_streak_label), size = 12, lineHeight = 17, weight = FontWeight.Bold, color = StudyColor.Muted)
            }
            Column(Modifier.weight(0.64f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StudyText(stringResource(if (ielts) R.string.redesign_ielts_minutes else R.string.redesign_hsk_minutes),
                    size = 16, lineHeight = 23, weight = FontWeight.Bold, color = StudyColor.Muted)
                StudyProgress(if (ielts) 1f / 3f else 16f / 25f)
                StudyText(stringResource(R.string.redesign_daily_goal), size = 12, lineHeight = 17, weight = FontWeight.Bold, color = StudyColor.Muted)
            }
        }
        Column {
            HorizontalDivider(color = StudyColor.Border.resolve())
            StudyNavigationRow(
                stringResource(if (ielts) R.string.redesign_home_ielts_review else R.string.redesign_home_review),
                stringResource(if (ielts) R.string.home_02_015 else R.string.home_01_013),
                onClick = { actions.navigate(if (ielts) ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome) }, titleSize = 19,
            )
        }
        StudyNavigationRow(stringResource(R.string.redesign_today_schedule),
            stringResource(R.string.redesign_schedule_description), onClick = { actions.navigate(PlannerRoutes.CurrentPlan) }, divider = false)
    }
}

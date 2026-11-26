package com.example.languagelearning.feature.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2ActionRow
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.domain.model.SelfPracticeSkill
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.practice.screens.SelfPracticeScreen

/** Routes that show or lead to self-practice; everything else in the practice feature is unaffected. */
val selfPracticeRoutes = setOf(PracticeRoutes.SelfPractice, PracticeRoutes.SpeakingPractice, PracticeRoutes.SelfAssessment,
    PracticeRoutes.PracticeSaved, PracticeRoutes.IeltsPractice, PracticeRoutes.PracticeHome)

/**
 * Binds the Figma speaking flow (PRACTICE-09 → 17 → 19) and both practice hubs to real course prompts.
 * Recording itself is still the design placeholder until the shared recorder (FE-15) exists; nothing
 * recorded or written leaves the device.
 */
@Composable
fun SelfPracticeRoute(route: String, actions: ScreenActions, viewModel: SelfPracticeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    fun openList(skill: SelfPracticeSkill) {
        viewModel.close(); viewModel.selectSkill(skill); actions.navigate(PracticeRoutes.SelfPractice)
    }
    when (route) {
        PracticeRoutes.SelfPractice -> {
            LaunchedEffect(viewModel, state.courseId, state.skill) { if (!state.list.loaded) viewModel.load() }
            SelfPracticeScreen(state, actions, viewModel::selectSkill, { viewModel.load(more = true) }, { viewModel.load() },
                onOpen = { prompt ->
                    viewModel.open(prompt)
                    if (state.skill == SelfPracticeSkill.SPEAKING) actions.navigate(PracticeRoutes.SpeakingPractice)
                },
                onDraft = viewModel::draft, onComplete = viewModel::complete, onClose = viewModel::close)
        }
        PracticeRoutes.SpeakingPractice -> {
            val prompt = state.current?.takeIf { it.skill == SelfPracticeSkill.SPEAKING.code }
            // Opened without a chosen prompt (e.g. restored stack): pick one first.
            LaunchedEffect(prompt == null) { if (prompt == null) { viewModel.selectSkill(SelfPracticeSkill.SPEAKING); actions.replace(PracticeRoutes.SelfPractice) } }
            V2Screen(route, actions, V2Bindings(texts = mapOf(
                "IELTS · Speaking" to stringResource(R.string.self_practice_title) + " · " + stringResource(R.string.self_practice_speaking),
                "Talk about your day" to stringResource(R.string.self_practice_title),
                "Part 1" to stringResource(R.string.self_practice_speaking),
                "What do you enjoy studying?" to prompt?.prompt.orEmpty(),
                "Explain what you like and why." to prompt?.guidance.orEmpty(),
            )))
        }
        PracticeRoutes.SelfAssessment -> {
            LaunchedEffect(state.saved) { if (state.saved) actions.replace(PracticeRoutes.PracticeSaved) }
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf("CTA / Đánh dấu đã tự luyện" to viewModel::complete),
                texts = mapOf("IELTS · Tự đánh giá" to stringResource(R.string.self_practice_title) + " · " + stringResource(R.string.self_practice_speaking)),
                busy = state.saving, error = state.error,
            ))
        }
        PracticeRoutes.PracticeSaved -> V2Screen(route, actions, V2Bindings(
            handlers = mapOf("Secondary / Luyện câu khác" to { openList(SelfPracticeSkill.SPEAKING) }),
            texts = mapOf("Về Trang chủ IELTS" to stringResource(R.string.self_practice_back_home)),
        ))
        PracticeRoutes.IeltsPractice -> V2Screen(route, actions, V2Bindings(
            handlers = mapOf("Row / Your everyday life" to { openList(SelfPracticeSkill.SPEAKING) }),
            texts = mapOf("Your everyday life" to stringResource(R.string.self_practice_home_row),
                "Speaking · EN-S01 · ghi âm và nghe lại" to stringResource(R.string.self_practice_home_row_detail)),
        ))
        // The HSK hub has no self-practice entry in the design; it is added under the introduction.
        PracticeRoutes.PracticeHome -> V2Screen(route, actions, V2Bindings(slots = mapOf("Chọn một kỹ năng để bắt đầu." to {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StudyText("Chọn một kỹ năng để bắt đầu.", size = 14, lineHeight = 20, color = StudyColor.Muted)
                V2ActionRow(stringResource(R.string.self_practice_home_row), stringResource(R.string.self_practice_home_row_detail),
                    "8f8fe.svg", { openList(SelfPracticeSkill.WRITING) })
            }
        })))
    }
}

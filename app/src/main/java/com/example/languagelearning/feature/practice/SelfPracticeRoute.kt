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
import com.example.languagelearning.core.ui.components.OperationStatus
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.components.StudyHeader
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2ActionRow
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.core.ui.v2.V2BackButton
import com.example.languagelearning.domain.model.SelfPracticeSkill
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.practice.screens.SelfPracticeScreen

/** Routes that show or lead to self-practice; everything else in the practice feature is unaffected. */
val selfPracticeRoutes = setOf(PracticeRoutes.SelfPractice, PracticeRoutes.SpeakingPractice, PracticeRoutes.SelfAssessment,
    PracticeRoutes.PracticeSaved, PracticeRoutes.IeltsPractice, PracticeRoutes.PracticeHome)

/**
 * Self-practice uses course prompts and records only the learner's explicit completion.
 */
@Composable
fun SelfPracticeRoute(route: String, actions: ScreenActions, viewModel: SelfPracticeViewModel,
    enabled: (LearningFeature) -> Boolean) {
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
        PracticeRoutes.SpeakingPractice, PracticeRoutes.SelfAssessment, PracticeRoutes.PracticeSaved -> {
            val prompt = state.current?.takeIf { it.skill == SelfPracticeSkill.SPEAKING.code }
            LaunchedEffect(prompt == null) { if (prompt == null) { viewModel.selectSkill(SelfPracticeSkill.SPEAKING); actions.replace(PracticeRoutes.SelfPractice) } }
            fun leave() { viewModel.close(); actions.back() }
            StudyScreen(footer = if (prompt == null) null else ({
                if (state.saved) StudyButton(stringResource(R.string.self_practice_other), ::leave)
                else StudyButton(stringResource(R.string.self_practice_done), viewModel::complete, loading = state.saving)
            })) {
                V2TopBar(stringResource(R.string.self_practice_title), stringResource(R.string.self_practice_speaking), ::leave)
                prompt?.let {
                    StudyText(it.prompt, size = 20, lineHeight = 28)
                    it.guidance?.let { guidance -> StudyText(guidance, color = StudyColor.Muted) }
                    if (!state.saved) StudyText(stringResource(R.string.self_practice_speak_on_your_own))
                }
                OperationStatus(state.error, if (state.saved) stringResource(R.string.self_practice_saved) else null)
            }
        }
        PracticeRoutes.IeltsPractice, PracticeRoutes.PracticeHome -> {
            val english = route == PracticeRoutes.IeltsPractice
            StudyScreen {
                V2BackButton(actions.back)
                StudyHeader(
                    stringResource(if (english) R.string.v2_practice_07_001 else R.string.v2_practice_01_001),
                    stringResource(if (english) R.string.v2_practice_07_002 else R.string.v2_practice_01_002),
                    stringResource(R.string.practice_01_003),
                )
                if (enabled(LearningFeature.VOCABULARY)) V2ActionRow(stringResource(R.string.dict_topics), "",
                    "87bd7.svg", { actions.navigate(PracticeRoutes.TopicVocabulary) })
                if (enabled(LearningFeature.GRAMMAR)) V2ActionRow(stringResource(R.string.practice_01_007), "",
                    "24db7.svg", { actions.navigate(PracticeRoutes.GrammarLevels) })
                if (enabled(LearningFeature.PRONUNCIATION)) V2ActionRow(stringResource(R.string.practice_01_010), "",
                    "7cf67.svg", { actions.navigate(PracticeRoutes.Pronunciation) })
                if (enabled(LearningFeature.WRITING)) {
                    V2ActionRow(stringResource(R.string.v2_practice_01_010), "", "8f8fe.svg", {
                        actions.navigate(if (english) PracticeRoutes.WritingArrangeEnglish else PracticeRoutes.WritingArrangeChinese)
                    })
                    V2ActionRow(stringResource(R.string.v2_practice_01_014), "", "8f8fe.svg", {
                        actions.navigate(if (english) PracticeRoutes.WritingGapEnglish else PracticeRoutes.WritingGapChinese)
                    })
                    V2ActionRow(stringResource(R.string.self_practice_writing), "", "8f8fe.svg", { openList(SelfPracticeSkill.WRITING) })
                }
                if (enabled(LearningFeature.SPEAKING)) V2ActionRow(stringResource(R.string.self_practice_speaking), "",
                    "7cf67.svg", { openList(SelfPracticeSkill.SPEAKING) })
                if (!english) V2ActionRow(stringResource(R.string.hanzi_reference_practice), "",
                    "8f8fe.svg", { actions.navigate(HanziRoutes.Library) })
                if (enabled(LearningFeature.GAMES)) V2ActionRow(stringResource(R.string.practice_01_014), "",
                    "af379.svg", { actions.navigate(PracticeRoutes.VocabularyGames) }, tone = StudyColor.BlueTint)
            }
        }
    }
}

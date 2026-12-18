package com.example.languagelearning.feature.auth.screens

import android.media.MediaPlayer
import androidx.annotation.ArrayRes
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2ActionRow
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

internal enum class GuestCourse(
    @field:StringRes val title: Int,
    @field:StringRes val summary: Int,
    @field:StringRes val description: Int,
    @field:ArrayRes val modules: Int,
    @field:StringRes val sampleTitle: Int,
    @field:StringRes val sampleText: Int,
    @field:RawRes val audio: Int,
    val icon: String,
    val tone: StudyColor,
    val detailRoute: String,
    val sampleRoute: String,
    val questions: List<GuestQuestion>,
) {
    HSK(
        R.string.guest_hsk_title, R.string.guest_hsk_summary, R.string.guest_hsk_description,
        R.array.guest_hsk_modules, R.string.guest_hsk_sample_title, R.string.guest_hsk_sample_text,
        R.raw.guest_hsk_greetings, "87bd7.svg", StudyColor.Highlight, AuthRoutes.GuestHsk, AuthRoutes.GuestHskSample,
        listOf(
            GuestQuestion(R.string.guest_hsk_question_1, R.array.guest_hsk_choices_1, 1, R.string.guest_hsk_explanation_1),
            GuestQuestion(R.string.guest_hsk_question_2, R.array.guest_hsk_choices_2, 0, R.string.guest_hsk_explanation_2),
        ),
    ),
    IELTS(
        R.string.guest_ielts_title, R.string.guest_ielts_summary, R.string.guest_ielts_description,
        R.array.guest_ielts_modules, R.string.guest_ielts_sample_title, R.string.guest_ielts_sample_text,
        R.raw.guest_ielts_library, "b2f03.svg", StudyColor.BlueTint, AuthRoutes.GuestIelts, AuthRoutes.GuestIeltsSample,
        listOf(
            GuestQuestion(R.string.guest_ielts_question_1, R.array.guest_ielts_choices_1, 2, R.string.guest_ielts_explanation_1),
            GuestQuestion(R.string.guest_ielts_question_2, R.array.guest_ielts_choices_2, 1, R.string.guest_ielts_explanation_2),
        ),
    ),
}

internal data class GuestQuestion(
    @field:StringRes val prompt: Int,
    @field:ArrayRes val options: Int,
    val correctIndex: Int,
    @field:StringRes val explanation: Int,
)

@Composable
internal fun GuestCatalogScreen(actions: ScreenActions) {
    StudyScreen {
        V2TopBar(stringResource(R.string.guest_mode), stringResource(R.string.remote_catalog), actions.back)
        StudyText(stringResource(R.string.guest_catalog_description), color = StudyColor.Muted)
        GuestCourse.entries.forEach { course ->
            V2ActionRow(
                title = stringResource(course.title),
                description = stringResource(course.summary),
                asset = course.icon,
                onClick = { actions.navigate(course.detailRoute) },
                tone = course.tone,
            )
        }
    }
}

@Composable
internal fun GuestCourseScreen(course: GuestCourse, actions: ScreenActions) {
    StudyScreen(footer = {
        StudyButton(stringResource(R.string.guest_start_sample), { actions.navigate(course.sampleRoute) })
    }) {
        V2TopBar(stringResource(R.string.remote_course_details), stringResource(course.title), actions.back)
        StudyText(stringResource(course.description), color = StudyColor.Text)
        StudyText(stringResource(R.string.guest_modules), size = 18, weight = FontWeight.ExtraBold)
        for (module in stringArrayResource(course.modules)) {
            StudyText(module, color = StudyColor.Text)
        }
        StudyText(stringResource(R.string.guest_sample_label), size = 18, weight = FontWeight.ExtraBold)
        StudyText(stringResource(course.sampleTitle), color = StudyColor.Text)
    }
}

@Composable
internal fun GuestSampleScreen(course: GuestCourse, actions: ScreenActions) {
    StudyScreen {
        V2TopBar(stringResource(R.string.guest_sample_label), stringResource(course.sampleTitle), actions.back)
        StudyText(stringResource(R.string.guest_sample_instruction), color = StudyColor.Muted)
        GuestSampleAudio(course.audio)
        StudyText(stringResource(R.string.guest_sample_transcript), size = 17, weight = FontWeight.ExtraBold)
        StudyText(stringResource(course.sampleText), size = 17, lineHeight = 26, color = StudyColor.Text)
        course.questions.forEach { question -> GuestQuestionCard(question) }
        StudyText(stringResource(R.string.guest_account_hint), color = StudyColor.Muted)
        StudyButton(stringResource(R.string.guest_sign_in), { actions.navigate(AuthRoutes.Login) })
    }
}

@Composable
private fun GuestQuestionCard(question: GuestQuestion) {
    var selected by rememberSaveable(question.prompt) { mutableIntStateOf(-1) }
    val correct = selected == question.correctIndex
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyText(stringResource(question.prompt), weight = FontWeight.ExtraBold)
        stringArrayResource(question.options).forEachIndexed { index, label ->
            StudyButton(label, { selected = index },
                background = if (selected == index) StudyColor.Highlight else StudyColor.Surface,
                align = TextAlign.Start)
        }
        if (selected >= 0) {
            val heading = stringResource(if (correct) R.string.guest_correct else R.string.guest_incorrect)
            StudyText(
                heading + " " + stringResource(question.explanation),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = if (correct) StudyColor.SuccessInk else StudyColor.Warning,
            )
        }
    }
}

@Composable
private fun GuestSampleAudio(@RawRes audio: Int) {
    val context = LocalContext.current
    var player by remember(audio) { mutableStateOf<MediaPlayer?>(null) }
    var failed by remember(audio) { mutableStateOf(false) }

    fun release() {
        player?.release()
        player = null
    }

    DisposableEffect(audio) { onDispose { release() } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { release() }

    StudyButton(
        stringResource(if (player == null) R.string.guest_play_audio else R.string.guest_stop_audio),
        onClick = {
            failed = false
            if (player != null) release()
            else runCatching {
                val local = requireNotNull(MediaPlayer.create(context, audio))
                player = local
                local.setOnCompletionListener { release() }
                local.setOnErrorListener { _, _, _ -> release(); failed = true; true }
                local.start()
            }.onFailure {
                release()
                failed = true
            }
        },
        background = StudyColor.Surface,
    )
    if (failed) StudyText(stringResource(R.string.guest_audio_error), color = StudyColor.Warning)
}

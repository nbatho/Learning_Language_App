package com.example.languagelearning.feature.practice.writing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.practice.writing.*

/** Hiển thị bài luyện viết, điểm lượt đầu và các lựa chọn đã lưu. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WritingPresentation(
    language: WritingLanguage, mode: WritingMode, state: WritingSession, showResume: Boolean,
    actions: ScreenActions, update: (WritingSession) -> Unit, resume: () -> Unit, leave: () -> Unit,
) {
    val samples = writingSamples(language)
    val question = samples[state.questionIndex.coerceIn(samples.indices)]
    val arrange = mode == WritingMode.ARRANGE
    val zh = language == WritingLanguage.ZH
    val words = if (arrange) question.tokens else question.options
    val pinyin = if (arrange) question.tokenPinyin else question.optionPinyin
    val code = if (zh) "ZH" else "EN"
    val count = if (state.reviewing) state.reviewQueue.size else samples.size
    val route = when {
        showResume -> PracticeRoutes.WritingResume
        state.finished -> "WRITING-RESULT-$code"
        state.checked -> if (zh) { if (state.correct) PracticeRoutes.WritingZhCorrect else PracticeRoutes.WritingZhWrong }
            else if (state.correct) PracticeRoutes.WritingEnCorrect else PracticeRoutes.WritingEnWrong
        !arrange && state.selected.isNotEmpty() -> "WRITING-$code-SELECTED"
        arrange && state.selected.isNotEmpty() -> "WRITING-$code-ARRANGED"
        zh -> if (arrange) PracticeRoutes.WritingArrangeChinese else PracticeRoutes.WritingGapChinese
        else -> if (arrange) PracticeRoutes.WritingArrangeEnglish else PracticeRoutes.WritingGapEnglish
    }
    val wordBank: @Composable () -> Unit = {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            words.forEachIndexed { id, word ->
                WritingToken(word, pinyin.getOrNull(id).takeIf { zh && state.pinyin }, "option-$id", id in state.selected,
                    enabled = !state.checked && (!arrange || id !in state.selected), faded = arrange && id in state.selected,
                    wrong = state.checked && !arrange && id in state.selected && !state.correct,
                    correct = state.checked && !arrange && id == question.answer,
                    onClick = { update(state.select(id, mode)) })
            }
        }
    }
    val answer: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().heightIn(min = 80.dp).clip(RoundedCornerShape(16.dp))
            .background(StudyColor.Track.resolve()).border(2.dp, StudyColor.Outline.resolve(), RoundedCornerShape(16.dp)).padding(14.dp),
            contentAlignment = Alignment.CenterStart) {
            if (state.selected.isEmpty()) StudyText(stringResource(R.string.writing_empty), size = 14, lineHeight = 20, weight = FontWeight.Bold, color = StudyColor.Muted)
            else FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.selected.forEach { id -> WritingToken(words[id], pinyin.getOrNull(id).takeIf { zh && state.pinyin }, "selected-$id", true,
                    enabled = !state.checked, onClick = { update(state.select(id, mode)) }) }
            }
        }
    }
    val feedback: @Composable () -> Unit = {
        V2Part(route, "V2/Banner", Modifier.fillMaxWidth().testTag("writing-feedback").semantics { liveRegion = LiveRegionMode.Polite },
            V2Bindings(texts = mapOf(
                "Tiêu đề trạng thái" to stringResource(if (state.correct) R.string.writing_correct else R.string.writing_wrong),
                "Mô tả ngắn điều đã xảy ra và việc nên làm tiếp." to (question.sentence +
                    (if (zh && state.pinyin) "\n${question.pinyin}" else "") + "\n" + stringResource(question.explanation)),
            )))
    }
    V2Screen(route, actions, V2Bindings(handlers = mapOf("Back" to leave), slots = buildMap {
        put("V2/TopBar", {
            V2Part(route, "V2/TopBar", Modifier.fillMaxWidth().semantics { contentDescription = "Câu ${state.index + 1} / $count" },
                V2Bindings(handlers = mapOf("Back" to leave), texts = mapOf(
                    "Thẻ 3 / 12" to stringResource(if (state.reviewing) R.string.writing_retry else if (arrange) R.string.writing_arrange else R.string.writing_gap),
                    "00:48" to "${state.index + 1} / $count",
                )))
        })
        put("V2/ProgressBar", { StudyProgress(if (state.finished) 1f else state.index.toFloat() / count.coerceAtLeast(1)) })
        put("Pinyin toggle", {
            Row(Modifier.clip(RoundedCornerShape(999.dp)).background((if (state.pinyin) StudyColor.Highlight else StudyColor.Track).resolve())
                .clickable(role = Role.Switch) { update(state.copy(pinyin = !state.pinyin)) }
                .semantics { contentDescription = "Hiện pinyin"; toggleableState = if (state.pinyin) androidx.compose.ui.state.ToggleableState.On else androidx.compose.ui.state.ToggleableState.Off }
                .padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(24.dp, 14.dp).background((if (state.pinyin) StudyColor.Primary else StudyColor.Border).resolve(), RoundedCornerShape(99.dp)),
                    contentAlignment = if (state.pinyin) Alignment.CenterEnd else Alignment.CenterStart) {
                    Box(Modifier.padding(2.dp).size(10.dp).background(StudyColor.White.resolve(), RoundedCornerShape(99.dp)))
                }
                StudyText(if (state.pinyin) "Pinyin: Bật" else "Pinyin: Tắt", size = 12, lineHeight = 16, weight = FontWeight.ExtraBold)
            }
        })
        put("Prompt", {
            Column(Modifier.fillMaxWidth().background(StudyColor.BlueTint.resolve(), RoundedCornerShape(16.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StudyText(if (arrange) "DỊCH CÂU NÀY" else "CHỌN TỪ ĐIỀN VÀO CHỖ TRỐNG", size = 11, lineHeight = 16, weight = FontWeight.ExtraBold, color = StudyColor.Blue)
                StudyText(stringResource(question.prompt), size = 18, lineHeight = 26, weight = FontWeight.ExtraBold)
                if (!arrange) StudyText(question.gap, size = 24, lineHeight = 34, weight = FontWeight.ExtraBold)
            }
        })
        put("Answer area", answer)
        put("Word bank", if (arrange && state.checked) answer else wordBank)
        if (state.checked) put("V2/Banner", feedback)
        if (state.finished) {
            put("Stats", {
                V2Part(route, "Stats", Modifier.testTag("writing-score"), V2Bindings(texts = mapOf(
                    "2 / 3" to "${state.firstScore} / ${samples.size}", "3 phút" to "${samples.size} câu", "Thời gian" to "Đã kiểm tra")))
            })
            put("V2/InfoCard", {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.firstResults.forEachIndexed { index, correct -> if (!correct) {
                        V2Part(route, "V2/InfoCard", Modifier.fillMaxWidth(), V2Bindings(texts = mapOf(
                            "Mô-đun 1" to "Cần luyện thêm", "Làm quen & chào hỏi" to samples[index].sentence,
                            "ZH01–04 · Pinyin, chào hỏi, giới thiệu, thông tin cá nhân" to stringResource(samples[index].explanation))))
                    } }
                }
            })
        }
        put("Primary action", {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    showResume -> {
                        StudyButton(stringResource(R.string.writing_resume), resume)
                        StudyButton(stringResource(R.string.exercise_restart), { update(WritingSession(pinyin = state.pinyin)); resume() }, background = StudyColor.Surface, foreground = StudyColor.Heading)
                    }
                    state.finished -> {
                        if (state.firstScore < samples.size) StudyButton(stringResource(R.string.writing_retry), { update(state.review()) })
                        StudyButton(stringResource(R.string.writing_restart), { update(WritingSession(pinyin = state.pinyin)) }, background = StudyColor.Surface, foreground = StudyColor.Heading)
                        StudyButton(stringResource(R.string.writing_back), actions.back, background = StudyColor.Surface, foreground = StudyColor.Heading)
                    }
                    else -> StudyButton(stringResource(if (state.checked) R.string.writing_continue else R.string.writing_check),
                        { update(if (state.checked) state.next(samples.size) else state.check(if (arrange) question.order else listOf(question.answer), mode, words.size)) },
                        Modifier.testTag("writing-check"), enabled = state.checked || state.canCheck(mode, words.size))
                }
            }
        })
    }, texts = if (showResume) mapOf("Đã kiểm tra 1 / 3 câu" to "Đã kiểm tra ${state.firstResults.size} / ${samples.size} câu") else emptyMap()))
}

@Composable
private fun WritingToken(word: String, pinyin: String?, tag: String, selected: Boolean, enabled: Boolean, faded: Boolean = false,
    wrong: Boolean = false, correct: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.alpha(if (faded) .45f else 1f).testTag(tag).clip(RoundedCornerShape(16.dp))
        .background((if (wrong) StudyColor.DangerTint else if (correct || selected) StudyColor.Highlight else StudyColor.Surface).resolve())
        .border(BorderStroke(2.dp, (if (wrong) StudyColor.Error else if (correct || selected) StudyColor.PrimaryEdge else StudyColor.Border).resolve()), RoundedCornerShape(16.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { this.selected = selected }
        .padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        StudyText(word, size = 17, lineHeight = 24, weight = FontWeight.ExtraBold)
        if (pinyin != null) StudyText(pinyin, size = 10, lineHeight = 14, color = StudyColor.Muted)
    }
}

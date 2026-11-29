package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes

private data class ToneQuestion(val hanzi: String, val syllable: String, val options: List<String>, val answer: Int)

private val ma = listOf("mā", "má", "mǎ", "mà")
private val hao = listOf("hāo", "háo", "hǎo", "hào")
private val shu = listOf("shū", "shú", "shǔ", "shù")
private val shi = listOf("shī", "shí", "shǐ", "shì")
private val questions = listOf(
    ToneQuestion("妈", "ma", ma, 0),
    ToneQuestion("麻", "ma", ma, 1),
    ToneQuestion("好", "hao", hao, 2),
    ToneQuestion("树", "shu", shu, 3),
    ToneQuestion("书", "shu", shu, 0),
    ToneQuestion("十", "shi", shi, 1),
    ToneQuestion("马", "ma", ma, 2),
    ToneQuestion("是", "shi", shi, 3),
    ToneQuestion("暑", "shu", shu, 2),
    ToneQuestion("浩", "hao", hao, 3),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PinyinToneQuizScreen(actions: ScreenActions) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var choice by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    val total = questions.size
    if (index == total) {
        StudyScreen(footer = {
            StudyButton(stringResource(R.string.hanzi_tone_retry), { index = 0; choice = -1; score = 0 })
        }) {
            V2TopBar(stringResource(R.string.v2_hanzi_12_001), stringResource(R.string.hanzi_tone_complete), actions.back)
            StudyText(stringResource(R.string.hanzi_tone_score, score, total), size = 22, weight = FontWeight.ExtraBold)
        }
        return
    }
    val question = questions[index]
    val answered = choice >= 0
    val correct = choice == question.answer
    val speak = rememberChineseSpeech(question.hanzi)
    val playbackLabel = stringResource(R.string.hanzi_tone_listen)
    val rightTone = stringResource(R.string.hanzi_tone_number, question.answer + 1)
    val feedback = stringResource(R.string.hanzi_tone_feedback, rightTone, question.options[question.answer], question.hanzi)
    val route = HanziRoutes.PinyinToneQuiz
    V2Screen(route, actions, V2Bindings(
        preserveGeometry = true,
        texts = mapOf(
            "I310:7280;263:2815" to stringResource(R.string.hanzi_tone_question, index + 1, total),
            "I310:7280;263:2821" to stringResource(R.string.hanzi_tone_progress, index + 1, total),
        ),
        hidden = if (answered) emptySet() else setOf("310:7341"),
        slots = mapOf(
            "310:7297" to { StudyProgress((index + 1f) / total) },
            "310:7299" to {
                V2Part(route, "310:7299", Modifier.fillMaxWidth().semantics { contentDescription = playbackLabel },
                    V2Bindings(preserveGeometry = true, handlers = mapOf("310:7299" to speak),
                        texts = mapOf("I310:7299;282:4109" to stringResource(R.string.hanzi_tone_audio_detail, question.syllable))))
            },
            "310:7328" to {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    question.options.forEachIndexed { option, pinyin ->
                        val right = answered && option == question.answer
                        val wrong = option == choice && !right
                        val shape = RoundedCornerShape(16.dp)
                        val edge = when {
                            right -> StudyColor.PrimaryEdge
                            wrong -> StudyColor.Error
                            else -> StudyColor.Border
                        }.resolve()
                        val surface = when {
                            right -> StudyColor.Highlight
                            wrong -> StudyColor.DangerTint
                            else -> StudyColor.Surface
                        }.resolve()
                        Column(Modifier.widthIn(min = 62.dp).heightIn(min = 48.dp).clip(shape)
                            .background(edge).padding(bottom = 2.dp).clip(shape).background(surface).border(2.dp, edge, shape)
                            .clickable(enabled = !answered, role = Role.Button) {
                                if (choice < 0) {
                                    choice = option
                                    if (option == question.answer) score++
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            StudyText(pinyin, size = 17, lineHeight = 24, weight = FontWeight.ExtraBold,
                                color = if (wrong) StudyColor.Error else StudyColor.Heading)
                            if (right || wrong) StudyText(
                                if (right) rightTone else stringResource(R.string.hanzi_tone_your_choice),
                                size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
                        }
                    }
                }
            },
            "310:7341" to {
                if (correct) {
                    StudyPanel(color = StudyColor.Highlight, border = StudyColor.PrimaryEdge, gap = 2) {
                        StudyText(stringResource(R.string.hanzi_tone_correct), color = StudyColor.SuccessInk,
                            size = 16, weight = FontWeight.ExtraBold)
                        StudyText(feedback, size = 13, lineHeight = 19)
                    }
                } else {
                    V2Part(route, "310:7341", Modifier.fillMaxWidth(), V2Bindings(
                        preserveGeometry = true, texts = mapOf("I310:7341;282:4198" to feedback)))
                }
            },
            "Primary action" to {
                StudyButton(stringResource(if (index + 1 == total) R.string.hanzi_tone_finish else R.string.v2_hanzi_12_015),
                    { if (choice >= 0) { index++; choice = -1 } }, enabled = answered)
            },
        ),
    ))
}

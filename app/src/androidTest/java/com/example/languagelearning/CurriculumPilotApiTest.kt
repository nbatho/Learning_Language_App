package com.example.languagelearning

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.assessment.SaveResponseRequest
import com.example.languagelearning.data.assessment.StartAttemptRequest
import com.example.languagelearning.data.assessment.SubmitAttemptRequest
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.LoginRequest
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.exercise.SubmitAnswerRequest
import com.example.languagelearning.data.grammar.GrammarApi
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.lesson.toDomain
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.practice.StartPracticeRequest
import com.example.languagelearning.feature.lesson.LessonUiState
import com.example.languagelearning.feature.lesson.screens.LessonContentScreen
import com.google.gson.JsonArray
import com.google.gson.JsonPrimitive
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CurriculumPilotApiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun englishPilot() = runPilot(
        "en", "IELTS Academic nền tảng · Học thử", "Hiện tại đơn: chủ ngữ và động từ",
        listOf(listOf(1), listOf(0), listOf(2, 0, 3, 1), listOf(0), listOf(1)),
        listOf(0, 2, 1, 0, 1, 2, 1, 0, 2, 0),
    )

    @Test fun chinesePilot() = runPilot(
        "zh", "HSK 3.0 nền tảng · Học thử", "Dùng 是 và 叫 khi giới thiệu",
        listOf(listOf(1), listOf(2), listOf(0), listOf(1), listOf(2)),
        listOf(1, 2, 0, 1, 0, 2, 1, 0, 2, 0),
    )

    private fun runPilot(
        language: String, courseTitle: String, grammarTitle: String,
        practiceAnswers: List<List<Int>>, examAnswers: List<Int>,
    ) = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val baseUrl = args.getString("pilotApiUrl")
        assumeTrue("Requires a dedicated pilot API and test account", !baseUrl.isNullOrBlank())
        val retrofit = createRetrofit(requireNotNull(baseUrl))
        val auth = retrofit.create(AuthApi::class.java)
        val account = LoginRequest(requireNotNull(args.getString("pilotEmail")), requireNotNull(args.getString("pilotPassword")))
        val session = requireNotNull(auth.login(account).data)
        val bearer = "Bearer ${requireNotNull(session.accessToken)}"
        val courses = retrofit.create(CourseApi::class.java)
        val course = courses.listEnrollments(bearer).data.orEmpty().filterNotNull().single { it.title == courseTitle }
        val courseId = requireNotNull(course.id)
        assertEquals(language, course.languageCode)

        val lessons = retrofit.create(LessonApi::class.java)
        val summary = requireNotNull(lessons.listLessons(bearer, courseId).data?.items?.single())
        val lesson = requireNotNull(lessons.getLesson(bearer, requireNotNull(summary.id)).data).toDomain()
        val content = requireNotNull(lesson.content)
        assertEquals(3, content.blocks.size)
        compose.setContent {
            LessonContentScreen(LessonUiState(lesson = lesson), ScreenActions.Preview, {}, {}, ielts = language == "en")
        }
        compose.onNodeWithText(requireNotNull(content.objective)).assertIsDisplayed()

        val grammar = retrofit.create(GrammarApi::class.java)
        val point = grammar.listGrammarPoints(bearer, language).data?.items.orEmpty()
            .filterNotNull().single { it.title == grammarTitle }
        val grammarId = requireNotNull(point.id)
        assertTrue(requireNotNull(grammar.getGrammarPoint(bearer, grammarId).data).examples.orEmpty().size >= 2)
        val exercises = retrofit.create(ExerciseApi::class.java)
        val items = exercises.listLessonExercises(bearer, lesson.id).data.orEmpty().filterNotNull()
        val linkedItems = grammar.listGrammarExercises(bearer, grammarId).data.orEmpty().filterNotNull()
        assertEquals(practiceAnswers.size, items.size)
        assertEquals(items.map { it.id }, linkedItems.map { it.id })
        val practice = retrofit.create(PracticeApi::class.java)
        val practiceSession = requireNotNull(practice.startPracticeSession(
            bearer, StartPracticeRequest(lesson.id, lesson.contentVersion, requestId()),
        ).data)
        for ((index, item) in items.withIndex()) {
            val options = item.options.orEmpty().filterNotNull()
            val answerIds = practiceAnswers[index].map { requireNotNull(options[it].id) }
            val value = if (item.type == "ordering") JsonArray().apply { answerIds.forEach { add(it) } }
                else JsonPrimitive(answerIds.single())
            val feedback = requireNotNull(exercises.submitAnswer(
                bearer, requireNotNull(item.id),
                SubmitAnswerRequest(requireNotNull(practiceSession.id), lesson.contentVersion, value, requestId()),
            ).data)
            assertEquals(true, feedback.correct)
            assertTrue(!feedback.explanation.isNullOrBlank())
        }
        assertTrue(!lessons.getLessonProgress(bearer, lesson.id).data?.completedAt.isNullOrBlank())

        val assessments = retrofit.create(AssessmentApi::class.java)
        val assessmentId = requireNotNull(assessments.listAssessments(bearer, courseId).data?.items?.single()?.id)
        val assignment = assessments.listAssignments(bearer).data.orEmpty()
            .filterNotNull().single { it.assessmentId == assessmentId }
        val attempt = requireNotNull(assessments.startAttempt(
            bearer, requireNotNull(assignment.id), StartAttemptRequest(requestId()),
        ).data)
        val attemptId = requireNotNull(attempt.id)
        val sections = requireNotNull(assessments.getAttemptContent(bearer, attemptId).data).sections.orEmpty().filterNotNull()
        val examItems = sections.flatMap { it.items.orEmpty().filterNotNull() }
        assertEquals(examAnswers.size, examItems.size)
        assertTrue(sections.single { it.skill == "reading" }.items.orEmpty().all { !it?.stimulus?.text.isNullOrBlank() })
        for ((index, item) in examItems.withIndex()) {
            val answerId = requireNotNull(item.options.orEmpty().filterNotNull()[examAnswers[index]].id)
            assessments.saveResponse(bearer, attemptId, requireNotNull(item.id),
                SaveResponseRequest(value = JsonPrimitive(answerId), expectedVersion = 0, clientRequestId = requestId()))
        }
        assessments.submitAttempt(bearer, attemptId, SubmitAttemptRequest(requestId()))
        val result = requireNotNull(assessments.getResult(bearer, attemptId).data)
        assertEquals("graded", result.status)
        assertEquals(100.0, requireNotNull(result.totalScore), 0.001)
        assertEquals(true, result.passed)
    }

    private fun requestId() = UUID.randomUUID().toString()
}

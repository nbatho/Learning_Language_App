package com.example.languagelearning

import android.media.MediaPlayer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.network.createUploadClient
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.assessment.SaveResponseRequest
import com.example.languagelearning.data.assessment.StartAttemptRequest
import com.example.languagelearning.data.assessment.SubmitAttemptRequest
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.LoginRequest
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.pronunciation.CreateMediaRequest
import com.example.languagelearning.data.pronunciation.PronunciationApi
import com.google.gson.JsonPrimitive
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoundationStagingApiTest {
    @Test fun playsListeningAndSubmitsNineAssessments() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val endpoint = args.getString("foundationApiUrl")
        assumeTrue("Requires a dedicated foundation test API and learner", !endpoint.isNullOrBlank())
        val base = URI(requireNotNull(endpoint))
        require(base.path == "/api/v2/" && base.userInfo == null && base.query == null)
        require(base.scheme == "https" || (base.scheme == "http" && base.host in setOf("127.0.0.1", "10.0.2.2")))
        val retrofit = createRetrofit(base.toString())
        val auth = retrofit.create(AuthApi::class.java)
        val login = LoginRequest(requireNotNull(args.getString("foundationEmail")), requireNotNull(args.getString("foundationPassword")))
        val bearer = "Bearer ${requireNotNull(auth.login(login).data?.accessToken)}"
        try {
            val courses = retrofit.create(CourseApi::class.java)
            val assessments = retrofit.create(AssessmentApi::class.java)
            val media = retrofit.create(PronunciationApi::class.java)
            val uploads = createUploadClient()
            val enrollments = courses.listEnrollments(bearer).data.orEmpty().filterNotNull()
            val english = enrollments.single { it.languageCode == "en" && it.title == "IELTS Academic · Nền tảng" }
            val chinese = enrollments.single { it.languageCode == "zh" && it.title == "Tiếng Trung · Nền tảng theo HSK 3.0" }
            val exams = listOf(english to 2, chinese to 3).flatMap { (course, modules) ->
                val courseId = requireNotNull(course.id)
                assertEquals(modules, courses.listUnits(bearer, courseId).data.orEmpty().size)
                val registered = assessments.listAssessments(bearer, courseId).data?.items.orEmpty().filterNotNull()
                assertEquals(modules + 2, registered.size)
                registered
            }
            val assignments = assessments.listAssignments(bearer).data.orEmpty().filterNotNull()
            val assignedExams = exams.map { exam -> exam to assignments.single { it.assessmentId == exam.id } }
            assertTrue("Use a test learner with fresh assignments", assignedExams.all { (_, assignment) ->
                assignment.attemptCount == 0 && assignment.latestAttemptId == null
            })

            for ((exam, assignment) in assignedExams) {
                val attempt = assessments.startAttempt(bearer, requireNotNull(assignment.id), StartAttemptRequest(requestId()))
                val attemptId = requireNotNull(attempt.data?.id)
                val content = requireNotNull(assessments.getAttemptContent(bearer, attemptId).data)
                val sections = content.sections.orEmpty().filterNotNull()
                val listening = sections.single { it.skill == "listening" }.items.orEmpty().filterNotNull()
                val clips = listening.map { item ->
                    assertEquals("audio", item.stimulus?.type)
                    val url = base.resolve(requireNotNull(item.stimulus?.mediaUrl))
                    require(url.scheme == base.scheme && url.authority == base.authority)
                    assertTrue(url.path.startsWith("/media/curriculum/"))
                    url.toString()
                }.distinct()
                val final = exam.type == "module_final"
                assertEquals(if (final) 5 else 3, listening.size)
                val durations = clips.associateWith { play(it) }
                val items = sections.flatMap { it.items.orEmpty().filterNotNull() }
                assertEquals(if (final) 12 else 10, items.size)
                for (item in items) {
                    // Leave room for the other exam endpoints in the hosted API's request window.
                    if (base.scheme == "https") delay(850)
                    val response = when (item.type) {
                        "multiple_choice" -> SaveResponseRequest(
                            value = JsonPrimitive(requireNotNull(item.options.orEmpty().firstNotNullOf { it?.id })),
                            expectedVersion = 0, clientRequestId = requestId(),
                        )
                        "writing" -> SaveResponseRequest(
                            value = JsonPrimitive("Bài nộp kiểm thử tự động trên staging."),
                            expectedVersion = 0, clientRequestId = requestId(),
                        )
                        "speaking" -> {
                            val clip = clips.first()
                            val mediaId = uploadSpeakingFixture(media, bearer, uploads, clip, durations.getValue(clip))
                            SaveResponseRequest(mediaId = mediaId, expectedVersion = 0, clientRequestId = requestId())
                        }
                        else -> error("Unsupported foundation question: ${item.type}")
                    }
                    val saved = assessments.saveResponse(bearer, attemptId, requireNotNull(item.id), response)
                    assertEquals(1, saved.data?.version)
                }
                val expected = if (final) "pending_review" else "graded"
                val submitted = assessments.submitAttempt(bearer, attemptId, SubmitAttemptRequest(requestId()))
                assertEquals(exam.title, expected, submitted.data?.status)
                val result = requireNotNull(assessments.getResult(bearer, attemptId).data)
                assertEquals(exam.title, expected, result.status)
                if (final) assertEquals(true, result.scoresHidden) else assertTrue(result.totalScore != null)
            }
        } finally {
            auth.logout(bearer)
        }
    }

    private suspend fun play(url: String): Int {
        val player = MediaPlayer()
        try {
            player.setDataSource(url)
            player.prepare()
            assertTrue("Expected playable listening audio", player.duration > 500)
            player.setVolume(0f, 0f)
            player.start()
            withTimeout(5_000) {
                while (player.currentPosition < 200) delay(50)
            }
            return player.duration
        } finally {
            player.release()
        }
    }

    private suspend fun uploadSpeakingFixture(
        media: PronunciationApi, bearer: String, client: OkHttpClient, clip: String, durationMs: Int,
    ): String {
        val bytes = client.newCall(Request.Builder().url(clip).build()).execute().use {
            assertEquals(200, it.code)
            requireNotNull(it.body).bytes()
        }
        val pending = media.createMedia(bearer, CreateMediaRequest(
            "audio/wav", bytes.size.toLong(), durationMs, consent = true, clientRequestId = requestId(), purpose = "assessment",
        ))
        val row = requireNotNull(pending.data)
        val put = Request.Builder().url(requireNotNull(row.uploadUrl))
            .put(bytes.toRequestBody("audio/wav".toMediaType())).build()
        client.newCall(put).execute().use { assertTrue("Speaking upload HTTP ${it.code}", it.isSuccessful) }
        val id = requireNotNull(row.id)
        assertEquals("ready", media.completeMedia(bearer, id).data?.status)
        return id
    }

    private fun requestId() = UUID.randomUUID().toString()
}

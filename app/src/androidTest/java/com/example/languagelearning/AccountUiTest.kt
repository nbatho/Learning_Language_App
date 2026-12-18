package com.example.languagelearning

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.app.navigation.*
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.preferences.AppTheme
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.DefaultAuthRepository
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.*
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HandwritingRepository
import java.io.File
import java.io.IOException
import java.time.Instant
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AccountUiTest {
    @get:Rule val compose = createComposeRule()
    private class FakeApi : AuthApi, UserApi {
    override suspend fun logoutAll(bearer: String): ApiResponse<ConfirmationDto> =
        error("Unexpected test call: test:logoutAll")
    override suspend fun changePassword(bearer: String, body: com.example.languagelearning.data.auth.ChangePasswordRequest): ApiResponse<ConfirmationDto> =
        error("Unexpected test call: test:changePassword")
    override suspend fun deleteAccount(bearer: String, body: com.example.languagelearning.data.profile.DeleteAccountRequest): ApiResponse<ConfirmationDto> =
        error("Unexpected test call: test:deleteAccount")

        var user = User("ui-test-user", "An", "an@example.com")
        var resets = 0
        var logouts = 0
        var failPreferences = false
        var failStats = false
        private fun User.dto() = UserDto(
            id, displayName, email, preferredLanguage, timezone, uiLocale, explanationLocale, roles,
        )
        private fun <T> response(data: T) = ApiResponse(data, "ui-test")
        private fun session() = response(AuthSessionDto("access", "refresh", Instant.now().plusSeconds(3600).toString(), user.dto()))
        override suspend fun register(body: RegisterRequest) = response(ReceiptDto(user.id, "pending_verification"))
        override suspend fun requestOtp(body: EmailRequest) = response(ConfirmationDto(true))
        override suspend fun verifyOtp(body: VerifyOtpRequest): ApiResponse<ConfirmationDto> {
            if (body.code != "123456") throw AppException("INVALID_OTP", "Mã sai hoặc hết hạn.")
            return response(ConfirmationDto(true))
        }
        override suspend fun login(body: LoginRequest) = session()
        override suspend fun googleLogin(body: IdTokenRequest) = session()
        override suspend fun linkGoogle(bearer: String, body: IdTokenRequest) = response(ConfirmationDto(true))
        override suspend fun refreshToken(body: RefreshTokenRequest) = response(TokensDto("access", "refresh-new", Instant.now().plusSeconds(3600).toString()))
        override suspend fun logout(bearer: String): ApiResponse<ConfirmationDto> {
            kotlinx.coroutines.delay(150)
            logouts++
            return response(ConfirmationDto(true))
        }
        override suspend fun requestPasswordReset(body: EmailRequest) = response(ConfirmationDto(true))
        override suspend fun resetPassword(body: ResetPasswordRequest): ApiResponse<ConfirmationDto> { resets++; return response(ConfirmationDto(true)) }
        override suspend fun getProfile(bearer: String) = response(user.dto())
        // Name and learning preferences both go through PATCH /users/me.
        override suspend fun updateProfile(bearer: String, body: UpdateProfileRequest): ApiResponse<UserDto> {
            val preferences = body.preferredLanguage != null || body.timezone != null || body.uiLocale != null || body.explanationLocale != null
            if (preferences && failPreferences) throw AppException("SERVICE_UNAVAILABLE", "Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau.", status = 503)
            user = user.copy(displayName = body.displayName ?: user.displayName,
                preferredLanguage = body.preferredLanguage ?: user.preferredLanguage, timezone = body.timezone ?: user.timezone,
                uiLocale = body.uiLocale ?: user.uiLocale, explanationLocale = body.explanationLocale ?: user.explanationLocale)
            return response(user.dto())
        }
        @Deprecated("The app no longer calls PATCH /users/me/preferences")
        override suspend fun updatePreferences(bearer: String, body: UpdatePreferencesRequest): ApiResponse<UserDto> =
            throw AssertionError("Preferences must be saved through PATCH /users/me")
    }
    private class TestContainer(context: Context, val api: FakeApi = FakeApi(), storedToken: StoredToken? = null) : AppContainer {
        override val settings = AppSettings(context)
        override val localData = LocalUserData(context)
        override val session = SessionManager(api, api, object : TokenStore {
            var token: StoredToken? = storedToken
            override fun read() = token
            override fun write(token: StoredToken) { this.token = token }
            override fun clear() { token = null }
        }) { id -> localData.clear(id); settings.removeReminder(id) }
        override val auth = DefaultAuthRepository(api, session)
        override val profile = DefaultProfileRepository(api, api, session)
        override val progress = object : com.example.languagelearning.domain.repository.ProgressRepository {

    override suspend fun getCourseProgress(courseId: String): com.example.languagelearning.domain.model.CourseProgress =
        error("Unexpected test call: /api/v2/progress/courses/:courseId")

    override suspend fun startStudySession(command: com.example.languagelearning.domain.model.StartStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        error("Unexpected test call: /api/v2/progress/study-sessions")

    override suspend fun heartbeatStudySession(sessionId: String, command: com.example.languagelearning.domain.model.HeartbeatStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        error("Unexpected test call: /api/v2/progress/study-sessions/:sessionId/heartbeat")

    override suspend fun endStudySession(sessionId: String): com.example.languagelearning.domain.model.StudySession =
        error("Unexpected test call: /api/v2/progress/study-sessions/:sessionId/end")

            override suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats {
                if (api.failStats) throw IOException("offline")
                val start = java.time.LocalDate.parse(from)
                val end = if (monthly) start.plusMonths(1) else start.plusWeeks(1)
                val days = (0L until java.time.temporal.ChronoUnit.DAYS.between(start, end)).map { offset ->
                    com.example.languagelearning.domain.model.DailyStudy(start.plusDays(offset).toString(), if (offset < 2) 240 else 0)
                }
                return PersonalStats(from, end.toString(), timezone, 480, 3, 12, if (monthly) null else 75.5,
                    com.example.languagelearning.domain.model.ProgressBreakdown(days, 0, null))
            }
        }
        override val course = LearningUiCourses()
        override val lesson = LearningUiLessons()
        val exerciseService = ExerciseUiRepositories()
        override val exercise = exerciseService
        override val practice = exerciseService
        override val exerciseDrafts = MemoryExerciseDrafts()
        override val lookupHistory = com.example.languagelearning.data.vocabulary.FileLookupHistoryStore(context)
        override val pendingReviews = object : com.example.languagelearning.domain.repository.PendingReviewStore {
            override suspend fun read(userId: String) = emptyList<SubmitReviewCommand>()
            override suspend fun add(userId: String, command: SubmitReviewCommand) = Unit
            override suspend fun remove(userId: String, requestId: String) = Unit
        }
        // Unreachable address: scaffolds fail before any request, integrated features fail as offline.
        private val offline = com.example.languagelearning.core.network.createRetrofit("http://127.0.0.1:9/api/v2/")
        override val features = com.example.languagelearning.data.features.DefaultFeatureRepository(offline.create(com.example.languagelearning.data.features.FeatureApi::class.java), session)
        override val vocabulary = com.example.languagelearning.data.vocabulary.DefaultVocabularyRepository(offline.create(com.example.languagelearning.data.vocabulary.VocabularyApi::class.java), session)
        override val review = com.example.languagelearning.data.review.DefaultReviewRepository(offline.create(com.example.languagelearning.data.review.ReviewApi::class.java), session)
        override val grammar = com.example.languagelearning.data.grammar.DefaultGrammarRepository(offline.create(com.example.languagelearning.data.grammar.GrammarApi::class.java), session)
        private val offlineHandwriting = com.example.languagelearning.data.handwriting.DefaultHandwritingRepository(
            offline.create(com.example.languagelearning.data.handwriting.HandwritingApi::class.java), session,
        )
        override val handwriting = object : HandwritingRepository by offlineHandwriting {
            override suspend fun getStudyContent(languageCode: String) = hanziStudyFixture()
        }
        override val pronunciation = com.example.languagelearning.data.pronunciation.DefaultPronunciationRepository(offline.create(com.example.languagelearning.data.pronunciation.PronunciationApi::class.java), session)
        override val assessment = com.example.languagelearning.data.assessment.DefaultAssessmentRepository(offline.create(com.example.languagelearning.data.assessment.AssessmentApi::class.java), session)
        override val game = com.example.languagelearning.data.game.DefaultGameRepository(offline.create(com.example.languagelearning.data.game.GameApi::class.java), session)
        override val planner = com.example.languagelearning.data.planner.DefaultPlannerRepository(offline.create(com.example.languagelearning.data.planner.PlannerApi::class.java), session)
        override val notification = com.example.languagelearning.data.notification.DefaultNotificationRepository(offline.create(com.example.languagelearning.data.notification.NotificationApi::class.java), session)
        override val chat = com.example.languagelearning.data.chat.DefaultChatRepository(offline.create(com.example.languagelearning.data.chat.ChatApi::class.java), session)
        override val health = com.example.languagelearning.data.health.DefaultHealthRepository(offline.create(com.example.languagelearning.data.health.HealthApi::class.java))
        override val requestIds = com.example.languagelearning.domain.request.ClientRequestIds()
        // The fake progress repository refuses study sessions, so tracking stays silent in UI tests.
        override val studySessions = com.example.languagelearning.feature.progress.StudySessionTracker(progress, requestIds)
        override val assessmentAttempts = object : com.example.languagelearning.domain.repository.AssessmentAttemptStore {
            override suspend fun read(userId: String, assignmentId: String): com.example.languagelearning.domain.model.StoredAttempt? = null
            override suspend fun write(userId: String, assignmentId: String, attempt: com.example.languagelearning.domain.model.StoredAttempt) = Unit
        }
        // Account screens never record; uploads fail immediately if something tries.
        override val mediaUploads = object : com.example.languagelearning.domain.repository.MediaUploadQueue {
            override fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: com.example.languagelearning.domain.model.MediaPurpose) = "ui-test-upload"
            override fun status(uploadId: String) = kotlinx.coroutines.flow.flowOf<com.example.languagelearning.domain.repository.MediaUploadStatus>(
                com.example.languagelearning.domain.repository.MediaUploadStatus.Failed(com.example.languagelearning.domain.repository.MediaUploadFailure.REFUSED))
            override fun cancel(uploadId: String) = Unit
        }
    }
    /** Repositories answer over an unreachable address, so their failures surface asynchronously. */
    private val offlineServerMessage = "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại."
    private fun awaitText(text: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }
    private fun field(label: String, text: String) = compose.onNodeWithContentDescription(label).performScrollTo().performTextReplacement(text)
    private fun button(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()
        }
        val node = compose.onNode(hasText(text) and hasClickAction())
        if (runCatching { node.assertIsDisplayed() }.isFailure) node.performScrollTo()
        node.performClick()
    }
    private fun captureLearningScreen(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val additionalOutput = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
        val root = additionalOutput?.let { File(it) } ?: requireNotNull(context.getExternalFilesDir(null))
        val folder = File(root, "learning-api-qa").apply { mkdirs() }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun registrationOtpLoginProfileAndLogoutUseRealCallbacks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = TestContainer(context)
        compose.setContent { AccountApp(container, null) {} }
        button("Chưa có tài khoản? Đăng ký")
        button("Gửi mã xác minh")
        compose.onNodeWithText("Nhập tên hiển thị (1–100 ký tự).").assertExists()
        compose.onNodeWithText("Nhập email hợp lệ.").assertExists()
        compose.onNodeWithText("Mật khẩu cần ít nhất 8 ký tự.").assertExists()
        field("Tên hiển thị", "An"); field("Email", "an@example.com"); field("Mật khẩu", "password123")
        button("Gửi mã xác minh")
        compose.onNodeWithText("Xác minh email").assertIsDisplayed()
        field("Mã xác minh", "000000"); button("Xác minh")
        compose.onNodeWithText("Mã sai hoặc hết hạn.").performScrollTo().assertIsDisplayed()
        field("Mã xác minh", "123456"); button("Xác minh")
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        field("Mật khẩu", "password123"); button("Đăng nhập")
        compose.onNodeWithText("Chào An").assertIsDisplayed()
        button("Cá nhân"); button("An")
        field("Tên hiển thị", "Tên mới"); button("Lưu thay đổi")
        try {
            compose.waitUntil(5_000) {
                container.session.state.value.user?.displayName == "Tên mới" &&
                    compose.onAllNodesWithText("Hồ sơ của bạn").fetchSemanticsNodes().isNotEmpty() &&
                    compose.onAllNodesWithText("Tên mới").fetchSemanticsNodes().isNotEmpty()
            }
        } catch (error: ComposeTimeoutException) {
            throw AssertionError("Saved name: ${container.session.state.value.user?.displayName}\n${compose.onRoot().printToString()}", error)
        }
        compose.onNodeWithText("Tên mới").performScrollTo().assertIsDisplayed()
        assertEquals("Tên mới", container.session.state.value.user?.displayName)
        button("Đăng xuất"); button("Đăng xuất")
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithText("Cá nhân").assertDoesNotExist()
        assertNull(container.session.state.value.user)
        compose.waitUntil(5_000) { container.api.logouts == 1 }
    }

    @Test fun guestCanExploreBothCoursesAndTryLessonsWithoutSigningIn() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        compose.setContent { AccountApp(container, null) {} }
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        button("Khám phá với tư cách khách")
        compose.onNodeWithText("Tiếng Trung · Nền tảng theo HSK 3.0").assertIsDisplayed()
        compose.onNodeWithText("IELTS Academic · Nền tảng").assertIsDisplayed()
        compose.onNodeWithText("Cá nhân").assertDoesNotExist()

        button("Tiếng Trung · Nền tảng theo HSK 3.0")
        compose.onNodeWithText("Gia đình và hoạt động hằng ngày").assertIsDisplayed()
        button("Học thử")
        compose.onNodeWithText("Chào hỏi bằng tiếng Trung").assertIsDisplayed()
        button("Nghe hội thoại")
        compose.onNodeWithText("Dừng audio").assertIsDisplayed()
        button("Dừng audio")
        button("Bạn tên gì?")
        compose.onNodeWithText("Chưa đúng.", substring = true).assertExists()
        button("Bạn khỏe không?")
        compose.onNodeWithText("Chính xác!", substring = true).assertExists()
        compose.onNodeWithContentDescription("Quay lại").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Quay lại").performClick()

        button("IELTS Academic · Nền tảng")
        compose.onNodeWithText("Dự án và thuyết trình").assertIsDisplayed()
        button("Học thử")
        compose.onNodeWithText("Nghe: đặt chỗ thư viện").assertIsDisplayed()
        button("Nghe hội thoại")
        compose.onNodeWithText("Dừng audio").assertIsDisplayed()
        button("Dừng audio")
        button("Friday")
        compose.onNodeWithText("Chính xác!", substring = true).assertExists()
        assertNull(container.session.state.value.user)
        button("Đăng nhập")
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithText("Khám phá với tư cách khách").assertIsDisplayed()
    }

    @Test fun unrestorableSessionOpensLoginWithoutRequiringConfirmation() {
        val container = TestContainer(ApplicationProvider.getApplicationContext(),
            storedToken = StoredToken("old-refresh", "ui-test-user", refreshPending = true))
        compose.setContent { AccountApp(container, null) {} }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Chào mừng trở lại").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithText("Đăng nhập lại").assertDoesNotExist()
    }

    @Test fun personalPreferencesValidateSaveAndKeepServerErrorsOnForm() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Cá nhân"); button("Tùy chọn học")
        button(container.api.user.timezone.replace('_', ' '))
        compose.onNodeWithContentDescription("Tìm múi giờ").performTextReplacement("Tokyo")
        button("Asia/Tokyo")
        compose.onAllNodes(hasText("Tiếng Anh") and hasClickAction()).onFirst().performScrollTo().performClick()
        container.api.failPreferences = true
        button("Lưu tùy chọn học")
        // This screen only carries the explanation language and the timezone: the learning
        // language is switched from Home, so saving here never asks to confirm a switch.
        awaitText("Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau.")
        assertEquals("vi", container.session.state.value.user!!.explanationLocale)
        container.api.failPreferences = false
        button("Lưu tùy chọn học")
        compose.waitUntil(5_000) { container.session.state.value.user?.explanationLocale == "en" }
        awaitText("Hồ sơ của bạn")
        assertEquals("Asia/Tokyo", container.session.state.value.user!!.timezone)
        button("Tùy chọn học")
        compose.onNodeWithText("Asia/Tokyo").assertExists()
        captureLearningScreen("personal-preferences")
    }

    @Test fun personalStatsRetryUseServerValuesAndMonthlyNullAccuracy() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.api.failStats = true
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Cá nhân")
        compose.onNodeWithText("Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại.").assertExists()
        compose.onNodeWithText("4 ngày").assertDoesNotExist()
        compose.onNodeWithText("126 từ").assertDoesNotExist()
        container.api.failStats = false
        button("Tải lại")
        compose.onNodeWithText("3 bài").assertExists()
        compose.onNodeWithText("12 từ").assertExists()
        captureLearningScreen("personal-home")
        button("Tiến độ học tập")
        compose.onNodeWithText(String.format(java.util.Locale.getDefault(), "%.1f%%", 75.5)).assertExists()
        compose.onNodeWithContentDescription("T2: 4 phút").assertExists()
        compose.onNodeWithText("2 ngày").assertExists()
        captureLearningScreen("personal-weekly")
        button("Tháng")
        compose.onNodeWithText("Chưa có lượt chấm điểm").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Tuần 1: 8 phút").assertExists()
        captureLearningScreen("personal-monthly")
    }

    @Test fun progressPeriodSwitchesReturnDirectlyToProfile() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Cá nhân"); button("Tiến độ học tập")
        button("Tháng"); button("Tuần"); button("Tháng")
        compose.onNodeWithContentDescription("Quay lại").performScrollTo().performClick()
        compose.onNodeWithText("Tiến độ học tập").assertExists()
        compose.onNodeWithText("An").assertExists()
    }

    @Test fun personalPlanRequiresAnEnrolledCourse() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Cá nhân"); button("Kế hoạch học")
        compose.onNodeWithText("Chọn một khóa học đã ghi danh để lập kế hoạch.").assertIsDisplayed()
        button("Khóa học của bạn")
        compose.onNodeWithText("Bạn chưa ghi danh khóa học nào trong ngôn ngữ này.").assertExists()
    }

    @Test fun courseEnrollmentOpensActualLessonIdsAndContentWithoutSampleScores() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Học tập")
        compose.onNodeWithText("Bạn chưa ghi danh khóa học nào trong ngôn ngữ này.").assertIsDisplayed()
        button("Khám phá khóa học")
        button("Khóa học từ API")
        captureLearningScreen("course-details")
        button("Tham gia khóa học")
        compose.onNodeWithText("Lộ trình của bạn").assertIsDisplayed()
        button("Bài học từ API")
        compose.onNodeWithText("Nội dung thật từ API thử nghiệm.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Điểm cao nhất", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Chào hỏi mỗi ngày").assertDoesNotExist()
        captureLearningScreen("lesson-content")
        compose.runOnIdle {
            assertTrue(container.course.enrolled)
            assertEquals(container.course.course.id, container.lesson.requestedCourse)
            assertEquals(container.lesson.id, container.lesson.requestedLesson)
        }
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.onNodeWithText("Bài học từ API").assertExists()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.onNodeWithText("Xem toàn bộ bài học").assertExists()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        button("Khóa thứ hai từ API")
        button("Tham gia khóa học")
        compose.onNodeWithText("Lộ trình của bạn").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        button("Mô-đun từ API")
        button("Bài học từ API")
        compose.onNodeWithText("Nội dung thật từ API thử nghiệm.").performScrollTo().assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(container.course.another.id, container.lesson.requestedCourse)
            assertEquals(container.lesson.idFor(container.course.another.id), container.lesson.requestedLesson)
        }
    }

    @Test fun studyTabOpensChatAndKeepsUnsentDraftWithoutDemoMessages() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(),
            container.api.user), container.session.version)
        compose.setContent { StudyChineseApp("COURSE-04", container) }

        button("Chatbot học tập")
        button("Chào hỏi bằng tiếng Trung")
        compose.onNodeWithText("Chào An! Bạn hãy thử giới thiệu tên bằng tiếng Trung nhé.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Tin nhắn").performTextInput("Xin chào")
        compose.onNodeWithContentDescription("Gửi tin nhắn").performClick()
        // A ChatViewModel is always wired, so the real interface runs and reports the offline
        // repository's error; the unavailable-service fallback only renders without a view model.
        awaitText(offlineServerMessage)
        compose.onNodeWithContentDescription("Tin nhắn").assertTextContains("Xin chào")
        compose.onNodeWithContentDescription("Quay lại").performClick()

        button("Lịch sử trò chuyện")
        awaitText(offlineServerMessage)
        compose.onNodeWithText("Hôm nay · 09:12").assertDoesNotExist()
    }

    @Test fun chineseStudyTabOpensHanziWithoutPracticeMenu() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.api.user = container.api.user.copy(preferredLanguage = "zh")
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(),
            container.api.user), container.session.version)
        compose.setContent { StudyChineseApp("COURSE-04", container) }

        button("Luyện viết")
        compose.onNodeWithText("Chữ Hán nhập môn").assertIsDisplayed()
        compose.onNodeWithText("Luyện theo cách bạn thích").assertDoesNotExist()
        compose.onNodeWithText("好").assertDoesNotExist()
        compose.onNodeWithText("Tính năng này chưa sẵn sàng.").assertDoesNotExist()

        button("你")
        button("Xem thứ tự nét")
        compose.waitUntil(5_000) {
            compose.onAllNodesWithContentDescription("Thứ tự nét chữ 你").fetchSemanticsNodes().isNotEmpty()
        }
        button("Nét 7")
        compose.onNodeWithText("7 / 7").assertExists()
        compose.onNodeWithText("Nét 7").assertIsSelected()
        compose.onNodeWithText("Nét 8").assertDoesNotExist()
        button("1×")
        compose.onNodeWithText("0.5×").assertExists()
        captureLearningScreen("hanzi-stroke-order")
        compose.mainClock.autoAdvance = false
        try {
            button("Xem lại")
            compose.mainClock.advanceTimeBy(200)
            compose.onNodeWithText("1 / 7").assertExists()
            button("Tạm dừng")
            compose.mainClock.advanceTimeBy(3_000)
            compose.onNodeWithText("1 / 7").assertExists()
            button("Phát tiếp")
            compose.mainClock.advanceTimeBy(1_800)
            compose.onNodeWithText("2 / 7").assertExists()
        } finally {
            compose.mainClock.autoAdvance = true
        }
        button("Tự tô theo mẫu")
        compose.waitUntil(5_000) {
            compose.onAllNodesWithContentDescription("Nét mẫu chữ 你").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Vùng viết chữ Hán").assertExists()
        compose.onNodeWithText("你 · nǐ").assertExists()
        repeat(3) { compose.onNodeWithContentDescription("Quay lại").performClick() }

        button("Các nét cơ bản")
        compose.onNodeWithText("Quy tắc thứ tự nét").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        button("Dấu thanh")
        compose.onNodeWithText("Dấu thanh pinyin").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        button("Bộ thủ")
        compose.onNodeWithText("Bộ thủ thường gặp").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.onNode(hasText("Luyện viết") and hasClickAction()).assertExists()
    }

    @Test fun courseErrorCanRetryToEmptyCatalogWithoutStaticFallback() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.course.error = IOException()
        container.course.empty = true
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { StudyChineseApp("COURSE-01", container) }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại.").fetchSemanticsNodes().isNotEmpty() }
        compose.runOnIdle { container.course.error = null }
        button("Thử lại")
        compose.onNodeWithText("Chưa có khóa học được phát hành.").assertIsDisplayed()
        compose.onNodeWithText("HSK 3.0 Nền tảng cấp 1").assertDoesNotExist()
    }

    @Test fun exercisesUseServerFeedbackReplayLostResponsesAndKeepFirstScoreOnRetry() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        container.course.enrolled = true
        container.exerciseService.loseFirstResponse = true
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        compose.setContent { AccountApp(container, null) {} }
        button("Học tập"); button("Khóa học từ API"); button("Bài học từ API"); button("Bắt đầu bài học")
        compose.onNodeWithTag("option-a").performScrollTo().performClick()
        button("Kiểm tra đáp án")
        compose.onNodeWithText("Đáp án đang chờ xác nhận.", substring = true).performScrollTo().assertExists()
        button("Gửi lại đáp án")
        compose.onNodeWithText("Chưa chính xác").performScrollTo().assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(container.exerciseService.submissions[0], container.exerciseService.submissions[1])
        }
        button("Luyện lại câu này")
        compose.onNodeWithTag("option-b").performScrollTo().performClick()
        button("Kiểm tra đáp án")
        compose.onNodeWithText("Chính xác").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertNotNull(container.exerciseService.submissions.last().retryOfAnswerId) }
        button("Câu tiếp theo")
        compose.onNodeWithTag("option-t1").performScrollTo().performClick()
        compose.onNodeWithTag("option-t2").performScrollTo().performClick()
        captureLearningScreen("exercise-ordering")
        button("Kiểm tra đáp án")
        button("Xem kết quả")
        compose.onNodeWithContentDescription("Quay lại").assertIsDisplayed()
        compose.onNodeWithText("Đúng 1 / 2 câu ở lượt đầu").assertIsDisplayed()
        captureLearningScreen("exercise-result")
        button("Trở về nội dung bài học")
        compose.onNodeWithText("Bài học từ API").assertIsDisplayed()
    }

    @Test fun coldAndWarmResetRequestsOpenNewPasswordWithoutPersistingToken() {
        val container = TestContainer(ApplicationProvider.getApplicationContext())
        var reset by mutableStateOf<ResetRequest?>(ResetRequest("cold-token"))
        compose.setContent { AccountApp(container, reset) { reset = null } }
        compose.onNode(hasText("Đặt mật khẩu mới") and hasClickAction()).assertExists()
        field("Mật khẩu mới", "password123"); field("Xác nhận mật khẩu", "password123")
        button("Đặt mật khẩu mới")
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.onNodeWithText("Bắt đầu").assertIsDisplayed()
        compose.runOnIdle { reset = ResetRequest("warm-token") }
        field("Mật khẩu mới", "password456"); field("Xác nhận mật khẩu", "password456")
        button("Đặt mật khẩu mới")
        compose.runOnIdle { assertEquals(2, container.api.resets) }
    }

    @Test fun themeAndConfirmedDataClearPreserveAuthenticatedSession() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = TestContainer(context)
        val oldTheme = container.settings.theme.value
        container.session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), container.api.user), container.session.version)
        java.io.File(context.filesDir, "users/ui-test-user/exercises/lesson.json").apply {
            parentFile?.mkdirs()
            writeText("{}")
        }
        val restoration = androidx.compose.ui.test.junit4.StateRestorationTester(compose)
        try {
            restoration.setContent { AccountApp(container, null) {} }
            button("Cá nhân")
            button("Giao diện")
            compose.onNodeWithText("Tối").performScrollTo().performClick()
            button("Áp dụng")
            compose.runOnIdle { assertEquals(AppTheme.Dark, AppSettings(context).theme.value) }
            button("Dữ liệu trên máy")
            compose.onNodeWithText("1 lượt").assertIsDisplayed()
            button("Xem xác nhận xóa")
            button("Xóa các dữ liệu đã nêu")
            compose.onNodeWithText("Đã xóa dữ liệu cục bộ").assertIsDisplayed()
            restoration.emulateSavedInstanceStateRestore()
            compose.onNodeWithText("Đã xóa dữ liệu cục bộ").assertIsDisplayed()
            androidx.test.espresso.Espresso.pressBack()
            compose.onNodeWithText("Dữ liệu trên thiết bị").assertExists()
            compose.runOnIdle {
                assertNotNull(container.session.state.value.user)
                assertEquals(0, container.localData.info("ui-test-user").writingSessions)
            }
        } finally { container.settings.setTheme(oldTheme); container.localData.clear("ui-test-user") }
    }
}

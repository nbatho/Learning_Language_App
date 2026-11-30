package com.example.languagelearning.app.di

import android.content.Context
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.core.cache.FileSnapshotCache
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.network.createUploadClient
import com.example.languagelearning.data.pronunciation.MediaUploader
import com.example.languagelearning.data.pronunciation.WorkManagerMediaUploads
import com.example.languagelearning.core.notification.PushNotifications
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.DefaultAuthRepository
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.chat.ChatApi
import com.example.languagelearning.data.chat.DefaultChatRepository
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.exercise.DefaultExerciseRepository
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.exercise.FileExerciseDraftStore
import com.example.languagelearning.data.lesson.DefaultLessonRepository
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.DefaultProgressRepository
import com.example.languagelearning.data.progress.ProgressApi
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.assessment.DefaultAssessmentRepository
import com.example.languagelearning.data.assessment.FileAssessmentAttemptStore
import com.example.languagelearning.data.features.DefaultFeatureRepository
import com.example.languagelearning.data.features.FeatureApi
import com.example.languagelearning.data.game.DefaultGameRepository
import com.example.languagelearning.data.game.GameApi
import com.example.languagelearning.data.grammar.DefaultGrammarRepository
import com.example.languagelearning.data.grammar.GrammarApi
import com.example.languagelearning.data.handwriting.DefaultHandwritingRepository
import com.example.languagelearning.data.handwriting.HandwritingApi
import com.example.languagelearning.data.health.DefaultHealthRepository
import com.example.languagelearning.data.health.HealthApi
import com.example.languagelearning.data.notification.DefaultNotificationRepository
import com.example.languagelearning.data.notification.NotificationApi
import com.example.languagelearning.data.planner.DefaultPlannerRepository
import com.example.languagelearning.data.planner.PlannerApi
import com.example.languagelearning.data.pronunciation.DefaultPronunciationRepository
import com.example.languagelearning.data.pronunciation.PronunciationApi
import com.example.languagelearning.data.review.DefaultReviewRepository
import com.example.languagelearning.data.review.FilePendingReviewStore
import com.example.languagelearning.data.review.QueuedReviewStore
import com.example.languagelearning.data.sync.*
import com.example.languagelearning.data.review.ReviewApi
import com.example.languagelearning.data.vocabulary.DefaultVocabularyRepository
import com.example.languagelearning.data.vocabulary.FileLookupHistoryStore
import com.example.languagelearning.data.vocabulary.VocabularyApi
import com.example.languagelearning.data.vocabulary.VocabularyOcrApi
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.progress.StudySessionTracker

class DefaultAppContainer(context: Context) : AppContainer {
    private val retrofit = createRetrofit(BuildConfig.API_BASE_URL)
    private val authApi = retrofit.create(AuthApi::class.java)
    private val userApi = retrofit.create(UserApi::class.java)
    override val settings = AppSettings(context)
    override val localData = LocalUserData(context)
    override val snapshots = FileSnapshotCache(context)
    override val exerciseDrafts = FileExerciseDraftStore(context)
    override val assessmentAttempts = FileAssessmentAttemptStore(context)
    override val lookupHistory = FileLookupHistoryStore(context)
    private val sessionManager: SessionManager = SessionManager(authApi, userApi, SecureTokenStore(context), snapshots = snapshots) { userId ->
        exerciseDrafts.useAccount(null)
        pushNotifications.clearUser(userId)
        settings.removeReminder(userId)
        writeWork.cancel(userId)
        writes.clear(userId)
        localData.clear(userId)
        // The recordings were just deleted with the account's files.
        mediaUploads.cancelAll(userId)
    }
    override val session: com.example.languagelearning.domain.repository.SessionRepository = sessionManager
    override val auth = DefaultAuthRepository(authApi, sessionManager) { userId -> settings.markPasswordless(userId, false) }
    override val profile = DefaultProfileRepository(userApi, authApi, sessionManager) { delete ->
        pushNotifications.revokeBeforeDeletion(delete)
    }
    override val progress = DefaultProgressRepository(retrofit.create(ProgressApi::class.java), sessionManager)
    override val course = DefaultCourseRepository(retrofit.create(CourseApi::class.java), sessionManager)
    override val lesson = DefaultLessonRepository(retrofit.create(LessonApi::class.java), sessionManager)
    override val exercise = DefaultExerciseRepository(retrofit.create(ExerciseApi::class.java), sessionManager)
    override val features = DefaultFeatureRepository(retrofit.create(FeatureApi::class.java), sessionManager)
    override val vocabulary = DefaultVocabularyRepository(retrofit.create(VocabularyApi::class.java), sessionManager,
        createRetrofit(BuildConfig.API_BASE_URL, readTimeoutSeconds = 70).create(VocabularyOcrApi::class.java))
    override val grammar = DefaultGrammarRepository(retrofit.create(GrammarApi::class.java), sessionManager)
    override val handwriting = DefaultHandwritingRepository(retrofit.create(HandwritingApi::class.java), sessionManager)
    override val pronunciation = DefaultPronunciationRepository(retrofit.create(PronunciationApi::class.java), sessionManager)
    private val writeWork = WriteWork(context.applicationContext)
    private val writes: QueuedWrites = QueuedWrites(WriteJournal(context.filesDir), { sessionManager.currentAccountId }, writeWork::schedule) { write ->
        deliverQueuedWrite(write)
    }
    private val queuedRepositories = QueuedRepositories(writes,
        DefaultReviewRepository(retrofit.create(ReviewApi::class.java), sessionManager),
        DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), sessionManager),
        DefaultGameRepository(retrofit.create(GameApi::class.java), sessionManager),
        DefaultAssessmentRepository(retrofit.create(AssessmentApi::class.java), sessionManager),
        { sessionManager.currentAccountId },
    )
    private suspend fun deliverQueuedWrite(write: PendingWrite): Int? = queuedRepositories.deliver(write)
    override val practice = queuedRepositories.practice
    override val review = queuedRepositories.review
    override val assessment = queuedRepositories.assessment
    override val game = queuedRepositories.game
    private val queuedReviews = QueuedReviewStore(writes, FilePendingReviewStore(context))
    override val pendingReviews: com.example.languagelearning.domain.repository.PendingReviewStore = queuedReviews

    internal fun scheduleWrites(user: String) { writeWork.schedule(user) }

    internal suspend fun flushWrites(user: String): Boolean {
        if (sessionManager.currentAccountId != user) return false
        queuedReviews.migrate(user)
        return writes.flush(user)
    }
    override val planner = DefaultPlannerRepository(retrofit.create(PlannerApi::class.java), sessionManager)
    override val notification = DefaultNotificationRepository(retrofit.create(NotificationApi::class.java), sessionManager)
    override val chat = DefaultChatRepository(
        createRetrofit(BuildConfig.API_BASE_URL, readTimeoutSeconds = 70).create(ChatApi::class.java),
        sessionManager,
    )
    internal val pushNotifications: PushNotifications = PushNotifications(context.applicationContext, notification) { sessionManager.currentAccountId }
    override val health = DefaultHealthRepository(retrofit.create(HealthApi::class.java))
    override val requestIds = ClientRequestIds()
    override val studySessions = StudySessionTracker(progress, requestIds)
    override val mediaUploads: WorkManagerMediaUploads = WorkManagerMediaUploads(context.applicationContext,
        MediaUploader(pronunciation, createUploadClient()), currentUserId = { sessionManager.state.value.user?.id })
}

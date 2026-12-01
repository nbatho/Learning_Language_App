package com.example.languagelearning.app.di

import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.progress.StudySessionTracker

interface AppContainer {
    val auth: AuthRepository
    val profile: ProfileRepository
    val progress: ProgressRepository
    val course: CourseRepository
    val lesson: LessonRepository
    val exercise: ExerciseRepository
    val practice: PracticeRepository
    // Registered so features can depend on them; unintegrated methods still throw API_NOT_INTEGRATED.
    val features: FeatureRepository
    val vocabulary: VocabularyRepository
    val review: ReviewRepository
    val grammar: GrammarRepository
    val handwriting: HandwritingRepository
    val pronunciation: PronunciationRepository
    val assessment: AssessmentRepository
    val game: GameRepository
    val planner: PlannerRepository
    val notification: NotificationRepository
    val chat: ChatRepository
    val health: HealthRepository
    /** One clientRequestId per pending write, shared so a retry after leaving a screen reuses it. */
    val requestIds: ClientRequestIds
    /** Process-wide so a session's closing requests outlive the screen that opened it. */
    val studySessions: StudySessionTracker
    /** Recording uploads that continue in the background (WorkManager). */
    val mediaUploads: MediaUploadQueue
    /** Start request per assignment, kept on the device (the backend allows one attempt and has no lookup). */
    val assessmentAttempts: AssessmentAttemptStore
    val exerciseDrafts: ExerciseDraftStore
    val lookupHistory: LookupHistoryStore
    val pendingReviews: PendingReviewStore
    val session: SessionRepository
    val settings: AppSettings
    val localData: LocalUserData
    /** Last data per account for instant screens on the next launch; null keeps every screen network-only. */
    val snapshots: SnapshotCache? get() = null
}

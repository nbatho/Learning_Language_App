package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface ExerciseRepository {
    suspend fun listLessonExercises(lessonId: String): List<Exercise>
    suspend fun getExercise(exerciseId: String): Exercise
    suspend fun submitAnswer(submission: AnswerSubmission): AnswerResult
    suspend fun submitLessonAttempt(lessonId: String, contentVersion: Int,
        clientRequestId: String, answers: List<ExerciseAnswer>): LessonSubmissionResult
    suspend fun getAttempt(attemptId: String): LessonAttempt
}

interface ExerciseDraftStore {
    fun useAccount(userId: String?)
    suspend fun read(userId: String, lessonId: String): ExerciseDraft?
    suspend fun write(userId: String, draft: ExerciseDraft)
    suspend fun remove(userId: String, lessonId: String)
}

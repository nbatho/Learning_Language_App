package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.ExerciseDraft

interface ExerciseDraftStore {
    fun useAccount(userId: String?)
    suspend fun read(userId: String, lessonId: String): ExerciseDraft?
    suspend fun write(userId: String, draft: ExerciseDraft)
    suspend fun remove(userId: String, lessonId: String)
}

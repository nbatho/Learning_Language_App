package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.PersonalStats

interface ProgressRepository {
    suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats
}

package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.domain.repository.ProgressRepository

class ApiProgressRepository(private val api: ProgressApi, private val session: SessionManager) : ProgressRepository {
    override suspend fun stats(monthly: Boolean, from: String, timezone: String) = apiCall {
        session.authorized { bearer ->
            (if (monthly) api.monthly(bearer, from, timezone) else api.weekly(bearer, from, timezone)).requireData()
        }
    }
}

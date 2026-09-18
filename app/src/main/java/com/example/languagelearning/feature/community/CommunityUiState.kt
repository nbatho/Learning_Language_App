package com.example.languagelearning.feature.community

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class CommunityUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_community,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
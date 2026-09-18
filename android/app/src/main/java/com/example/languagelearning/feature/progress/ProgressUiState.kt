package com.example.languagelearning.feature.progress

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class ProgressUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_progress,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
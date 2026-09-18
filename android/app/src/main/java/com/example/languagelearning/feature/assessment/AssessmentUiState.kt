package com.example.languagelearning.feature.assessment

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class AssessmentUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_assessment,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
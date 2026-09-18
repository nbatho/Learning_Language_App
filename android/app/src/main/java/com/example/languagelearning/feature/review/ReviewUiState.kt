package com.example.languagelearning.feature.review

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class ReviewUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_review,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
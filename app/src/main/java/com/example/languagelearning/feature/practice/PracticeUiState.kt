package com.example.languagelearning.feature.practice

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class PracticeUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_practice,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
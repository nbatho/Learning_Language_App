package com.example.languagelearning.feature.lesson

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class LessonUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_lesson,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
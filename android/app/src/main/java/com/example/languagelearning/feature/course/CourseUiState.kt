package com.example.languagelearning.feature.course

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class CourseUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_course,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
package com.example.languagelearning.feature.planner

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class PlannerUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_planner,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
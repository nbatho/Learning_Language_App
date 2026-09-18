package com.example.languagelearning.feature.home

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class HomeUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_home,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
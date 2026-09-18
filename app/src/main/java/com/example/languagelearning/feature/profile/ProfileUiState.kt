package com.example.languagelearning.feature.profile

import androidx.annotation.StringRes
import com.example.languagelearning.R

/** TODO: Replace this placeholder with feature-specific immutable state. */
data class ProfileUiState(
    @param:StringRes val messageRes: Int = R.string.placeholder_profile,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
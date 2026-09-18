package com.example.languagelearning.feature.course

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** TODO: Inject repositories through a ViewModelProvider.Factory when needed. */
class CourseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CourseUiState())
    val uiState = _uiState.asStateFlow()

    // TODO: Add user actions and load data through repository/use case.
    // Never keep an Activity, Fragment, View or NavController here.
}
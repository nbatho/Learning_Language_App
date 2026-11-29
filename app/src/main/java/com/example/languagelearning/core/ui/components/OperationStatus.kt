package com.example.languagelearning.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import androidx.compose.ui.semantics.*
import com.example.languagelearning.core.ui.theme.StudyColor

@Composable
fun OperationStatus(error: String?, message: String?) {
    val text = error ?: message ?: return
    StudyText(text, color = if (error != null) StudyColor.Error else StudyColor.Primary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

/** Inline request feedback; labels and retry behavior remain owned by the calling feature. */
@Composable
fun RequestStatus(loading: Boolean, error: String?, retryLabel: String, onRetry: () -> Unit,
    loadingMessage: String? = null) {
    if (loading) {
        StudyLoadingIndicator(description = loadingMessage ?: stringResource(R.string.operation_loading))
        loadingMessage?.let { StudyText(it, color = StudyColor.Muted) }
    }
    OperationStatus(error, null)
    if (error != null) StudyButton(retryLabel, onRetry)
}

@Composable
internal fun StudyLoadingIndicator(modifier: Modifier = Modifier, description: String = stringResource(R.string.operation_loading)) {
    CircularProgressIndicator(modifier.semantics { contentDescription = description })
}

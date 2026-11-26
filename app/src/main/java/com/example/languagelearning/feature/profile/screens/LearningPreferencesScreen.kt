package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.LearningPreferences
import com.example.languagelearning.domain.model.learningLanguageCode
import com.example.languagelearning.feature.profile.ProfileUiState

@Composable
fun LearningPreferencesScreen(state: ProfileUiState, actions: ScreenActions,
    onChange: (LearningPreferences) -> Unit, onSave: () -> Unit, onReload: () -> Unit) {
    val value = state.preferences
    StudyScreen(footer = { StudyButton(stringResource(R.string.personal_save_preferences), onSave, enabled = !state.busy) }) {
        V2TopBar(stringResource(R.string.tab_profile), stringResource(R.string.personal_preferences), actions.back)
        OperationStatus(state.error ?: state.preferencesError, state.message)
        if (state.error != null) StudyButton(stringResource(R.string.personal_refresh), onReload, enabled = !state.busy)
        val languages = listOf("vi" to stringResource(R.string.personal_vi), "en" to stringResource(R.string.personal_en), "zh" to stringResource(R.string.personal_zh))
        PreferenceChoices(stringResource(R.string.personal_language), learningLanguageCode(value.preferredLanguage),
            languages.drop(1), !state.busy) { onChange(value.copy(preferredLanguage = it)) }
        StudyText(stringResource(R.string.personal_learning_language_note), size = 13, lineHeight = 18)
        PreferenceChoices(stringResource(R.string.personal_explanation), value.explanationLocale, languages, !state.busy) {
            onChange(value.copy(explanationLocale = requireNotNull(it)))
        }
        PreferenceChoices(stringResource(R.string.personal_ui_locale), value.uiLocale, languages, !state.busy) {
            onChange(value.copy(uiLocale = requireNotNull(it)))
        }
        StudyText(stringResource(R.string.personal_ui_locale_note), size = 13, lineHeight = 18)
        StudyField(stringResource(R.string.personal_timezone), "Asia/Ho_Chi_Minh", stringResource(R.string.personal_timezone_note),
            value.timezone, { onChange(value.copy(timezone = it)) }, enabled = !state.busy)
    }
}

@Composable
private fun PreferenceChoices(title: String, selected: String?, choices: List<Pair<String?, String>>, enabled: Boolean,
    onSelect: (String?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StudyText(title)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { (code, label) ->
                FilterChip(selected = selected == code, onClick = { onSelect(code) }, enabled = enabled,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudyColor.Highlight.resolve(),
                        selectedLabelColor = StudyColor.Heading.resolve(), containerColor = StudyColor.Surface.resolve()),
                    label = { StudyText(label, size = 14) })
            }
        }
    }
}

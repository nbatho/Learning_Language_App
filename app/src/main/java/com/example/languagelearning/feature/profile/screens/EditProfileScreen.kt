package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.auth.components.GoogleSignInButton

/**
 * PROFILE-02 / Thông tin cá nhân / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17807
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun EditProfileScreen(actions: ScreenActions = ScreenActions.Preview,
    user: User = User("preview", "Minh An", "an@example.com"), state: ProfileUiState = ProfileUiState(name = "Minh An"),
    onName: (String) -> Unit = {}, onSave: () -> Unit = { actions.perform("PROFILE-02:CTA") }, onLinkGoogle: () -> Unit = {}) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(if (state.busy) "Đang lưu…" else stringResource(R.string.profile_02_001), onClick = onSave, enabled = !state.busy)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.profile_02_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.profile_02_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.profile_02_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        OperationStatus(state.error, state.message)
        StudyField(stringResource(R.string.profile_02_005), stringResource(R.string.profile_02_006), "Tên hiển thị trong ứng dụng", state.name, onName, error = state.nameError, enabled = !state.busy)
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.profile_02_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(user.email, modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.profile_02_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        GoogleSignInButton("Liên kết Google", onClick = onLinkGoogle, enabled = !state.busy)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EditProfileScreenPreview() {
    StudyChineseTheme { EditProfileScreen() }
}

package com.example.languagelearning.feature.profile.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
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
 * PROFILE-02 / Thông tin cá nhân / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8779
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun EditProfileScreen(actions: ScreenActions = ScreenActions.Preview,
    user: User = User("preview", "Minh An", "an@example.com"), state: ProfileUiState = ProfileUiState(name = "Minh An"),
    onName: (String) -> Unit = {}, onSave: () -> Unit = { actions.perform("PROFILE-02:CTA") }, onLinkGoogle: () -> Unit = {}) {
    V2Screen("PROFILE-02", actions, V2Bindings(
        fields = mapOf("Tên hiển thị" to V2Input(state.name, onName, state.nameError)),
        handlers = mapOf("CTA / Lưu thay đổi" to onSave),
        texts = mapOf("an@example.com" to user.email.orEmpty()),
        slots = mapOf("V2/InfoCard" to {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                V2Part("PROFILE-02", "V2/InfoCard", bindings = V2Bindings(texts = mapOf("an@example.com" to user.email.orEmpty())))
                GoogleSignInButton("Liên kết Google", onClick = onLinkGoogle, enabled = !state.busy)
            }
        }),
        busy = state.busy, error = state.error, message = state.message,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EditProfileScreenPreview() {
    StudyChineseTheme { EditProfileScreen() }
}

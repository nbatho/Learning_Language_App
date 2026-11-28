package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.auth.components.GoogleSignInButton
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/** Thông tin cá nhân */
@Composable
fun EditProfileScreen(actions: ScreenActions = ScreenActions.Preview,
    user: User = User("preview", "Minh An", "an@example.com"), state: ProfileUiState = ProfileUiState(name = "Minh An"),
    onName: (String) -> Unit = {}, onSave: () -> Unit = { actions.perform("PROFILE-02:CTA") }, onLinkGoogle: () -> Unit = {}) {
    V2Screen(ProfileRoutes.EditProfile, actions, V2Bindings(
        fields = mapOf("297:8798" to V2Input(state.name, onName, state.nameError, submit = onSave)),
        handlers = mapOf("CTA / Lưu thay đổi" to onSave),
        texts = mapOf("an@example.com" to user.email.orEmpty()),
        slots = mapOf("V2/InfoCard" to {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                V2Part(ProfileRoutes.EditProfile, "V2/InfoCard", bindings = V2Bindings(texts = mapOf("an@example.com" to user.email.orEmpty())))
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

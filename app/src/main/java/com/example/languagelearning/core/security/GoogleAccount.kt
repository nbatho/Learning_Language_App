package com.example.languagelearning.core.security

import android.content.Context
import androidx.credentials.*
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.GoogleCredential
import com.google.android.libraries.identity.googleid.*

object GoogleAccount {
    suspend fun idToken(context: Context): String? = credential(context)?.idToken

    suspend fun credential(context: Context): GoogleCredential? {
        if (BuildConfig.GOOGLE_SERVER_CLIENT_ID.isBlank()) throw AppException("GOOGLE_CONFIG", "Đăng nhập bằng Google tạm thời chưa khả dụng.")
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_SERVER_CLIENT_ID).build()
        return try {
            val credential = CredentialManager.create(context).getCredential(context,
                GetCredentialRequest.Builder().addCredentialOption(option).build()).credential
            if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                throw AppException("GOOGLE_CREDENTIAL", "Google chưa cung cấp thông tin đăng nhập hợp lệ.")
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            @Suppress("DEPRECATION")
            GoogleCredential(google.id, google.idToken)
        } catch (_: GetCredentialCancellationException) { null }
        catch (_: NoCredentialException) { throw AppException("GOOGLE_ACCOUNT", "Chưa có tài khoản Google khả dụng. Thêm tài khoản Google trên thiết bị rồi thử lại.") }
    }
    suspend fun clear(context: Context) {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}

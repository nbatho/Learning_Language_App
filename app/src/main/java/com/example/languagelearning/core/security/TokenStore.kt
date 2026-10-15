package com.example.languagelearning.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.google.gson.Gson
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class StoredToken(val refreshToken: String, val userId: String, val refreshPending: Boolean = false)

// Small interface lets session tests run without Android Keystore.
interface TokenStore {
    fun read(): StoredToken?
    fun write(token: StoredToken)
    fun clear()
}

class SecureTokenStore(context: Context) : TokenStore {
    private val prefs = context.getSharedPreferences("secure_session", Context.MODE_PRIVATE)
    private val gson = Gson()
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return (store.getKey("learning_session", null) as? SecretKey) ?: KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        ).apply {
            init(KeyGenParameterSpec.Builder("learning_session", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }
    override fun read(): StoredToken? {
        val encoded = prefs.getString("token", null) ?: return null
        return try {
            val bytes = Base64.decode(encoded, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
            gson.fromJson(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8), StoredToken::class.java)
                .takeIf { it.refreshToken.isNotBlank() && it.userId.isNotBlank() }
        } catch (_: Exception) { clear(); null }
    }
    override fun write(token: StoredToken) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val bytes = cipher.iv + cipher.doFinal(gson.toJson(token).toByteArray(Charsets.UTF_8))
        check(prefs.edit().putString("token", Base64.encodeToString(bytes, Base64.NO_WRAP)).commit())
    }
    override fun clear() { check(prefs.edit().clear().commit()) }
}

package com.example.languagelearning.domain.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * What the device has learned about each account's sign-in methods. The profile API does not say
 * whether an account has a password, so a Google-only account is recognised from the backend's 409
 * to a password change, and a successful password sign-in proves the opposite.
 */
interface AccountSecurityStore {
    val passwordlessAccounts: StateFlow<Set<String>>
    fun markPasswordless(userId: String, passwordless: Boolean)
}

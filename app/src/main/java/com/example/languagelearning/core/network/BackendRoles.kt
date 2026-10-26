package com.example.languagelearning.core.network

/** Documents backend authorization; server enforcement remains authoritative. */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class BackendRoles(vararg val value: String)

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Track .env as a configuration input so edits also invalidate Gradle's configuration cache.
val dotenv = providers.fileContents(rootProject.layout.projectDirectory.file(".env"))
    .asText.orElse("").map { contents ->
        contents.lineSequence().mapNotNull { line ->
            val entry = line.trim().removePrefix("\uFEFF").removePrefix("export ").trim()
            if (entry.startsWith("#") || !entry.contains("=")) return@mapNotNull null
            val key = entry.substringBefore("=").trim()
            val rawValue = entry.substringAfter("=").trim()
            val value = when {
                rawValue.startsWith("\"") && rawValue.endsWith("\"") -> rawValue.removeSurrounding("\"")
                rawValue.startsWith("'") && rawValue.endsWith("'") -> rawValue.removeSurrounding("'")
                else -> rawValue.substringBefore(" #").trim()
            }
            key to value
        }.toMap()
    }
fun configValue(name: String, fallback: String) = providers.gradleProperty(name)
    .orElse(providers.environmentVariable(name))
    .orElse(dotenv.map { it[name] ?: fallback }).get()

val legacyApiUrl = configValue("API_BASE_URL", "")
val localApiUrl = configValue("API_BASE_URL_LOCAL", legacyApiUrl.ifBlank { "http://10.0.2.2:3000/api/v2/" })
val stagingApiUrl = configValue("API_BASE_URL_STAGING", "")
val productionApiUrl = configValue("API_BASE_URL_PRODUCTION", legacyApiUrl)
val googleClientId = configValue("GOOGLE_SERVER_CLIENT_ID", "")
fun quoted(value: String) = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "com.example.languagelearning"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.languagelearning"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", quoted(googleClientId))
        listOf("FIREBASE_APP_ID", "FIREBASE_PROJECT_ID", "FIREBASE_API_KEY", "FIREBASE_SENDER_ID").forEach { name ->
            buildConfigField("String", name, quoted(configValue(name, "")))
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    // UI strings come from values/ and from the backend; library locales are dead weight.
    androidResources { localeFilters += listOf("en", "vi") }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", quoted(localApiUrl))
        }
        create("staging") {
            initWith(getByName("debug"))
            matchingFallbacks += listOf("debug")
            buildConfigField("String", "API_BASE_URL", quoted(stagingApiUrl))
        }
        release {
            buildConfigField("String", "API_BASE_URL", quoted(productionApiUrl))
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

mapOf(
    "preStagingBuild" to ("API_BASE_URL_STAGING" to stagingApiUrl),
    "preReleaseBuild" to ("API_BASE_URL_PRODUCTION" to productionApiUrl),
).forEach { (taskName, setting) ->
    val (key, url) = setting
    tasks.matching { it.name == taskName }.configureEach {
        doFirst {
            require(url.startsWith("https://") && url.endsWith("/api/v2/")) {
                "$taskName requires $key=https://your-host/api/v2/"
            }
        }
    }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    implementation(libs.androidsvg)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.preview)
    implementation(libs.androidx.navigation.compose)
    debugImplementation(libs.androidx.compose.tooling)
    debugImplementation(libs.androidx.compose.test.manifest)
    androidTestImplementation(libs.androidx.compose.test)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso)
    implementation(libs.androidx.core)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("com.google.firebase:firebase-messaging:24.1.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}

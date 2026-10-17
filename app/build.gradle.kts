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

val apiBaseUrl = configValue("API_BASE_URL", "http://10.0.2.2:3000/api/v2/")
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
        buildConfigField("String", "API_BASE_URL", quoted(apiBaseUrl))
        buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", quoted(googleClientId))
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    doFirst { require(apiBaseUrl.startsWith("https://") && apiBaseUrl.endsWith("/")) {
        "Release requires API_BASE_URL=https://your-host/api/v2/"
    } }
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
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}

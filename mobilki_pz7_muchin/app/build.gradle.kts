plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val apiUrl = providers.gradleProperty("playtimeApiUrl").orElse("http://10.0.2.2:8767").get()
require(apiUrl.matches(Regex("https?://[A-Za-z0-9.:/_-]+"))) { "Set a valid playtimeApiUrl" }

android {
    namespace = "ru.muchin.mobilki_pz7_muchin"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ru.muchin.mobilki_pz7_muchin"
        minSdk = 34
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "API_URL", "\"$apiUrl\"")
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}


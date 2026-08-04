import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

// Signing credentials for the release build. Read from keystore.properties (gitignored)
// with an environment-variable fallback for CI, so `assembleRelease` needs no manual edits.
// See keystore.properties.example.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun signingProp(key: String, env: String): String? =
    keystoreProperties.getProperty(key) ?: System.getenv(env)

// API token: local.properties first, then the API_TOKEN env var (CI). Empty ⇒ runtime 401, not a build failure.
val apiToken: String =
    localProperties.getProperty("API_TOKEN") ?: System.getenv("API_TOKEN") ?: ""

// A release keystore is available only when its store file actually exists on this machine.
// Otherwise the release build falls back to debug signing so it still yields an installable APK.
val releaseStoreFile: String? = signingProp("storeFile", "RELEASE_STORE_FILE")
val hasReleaseSigning: Boolean = releaseStoreFile != null && rootProject.file(releaseStoreFile).exists()

android {
    namespace = "ru.labinmaxim.financeapp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "ru.labinmaxim.financeapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Токен задаётся в local.properties (API_TOKEN=<токен>) или в переменной окружения API_TOKEN.
        buildConfigField("String", "API_TOKEN", "\"$apiToken\"")
    }

    signingConfigs {
        // Created only when a real release keystore is configured; otherwise the release
        // build reuses the default debug signing config below.
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile!!)
                storePassword = signingProp("storePassword", "RELEASE_STORE_PASSWORD")
                keyAlias = signingProp("keyAlias", "RELEASE_KEY_ALIAS")
                keyPassword = signingProp("keyPassword", "RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Real release key when configured, debug key otherwise — so a fresh checkout
            // (no keystore.properties) still produces a signed, installable release APK.
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
        // Adopt the future Kotlin default (KT-73255): annotations on constructor
        // `val` params (e.g. Hilt qualifiers like @IoDispatcher, @Immutable) apply
        // to both the parameter and the property. Silences the migration warning.
        freeCompilerArgs += "-Xannotation-default-target=param-property"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    lint {
        // Прогоняем lint на релизной сборке и валим билд на критичных проблемах.
        abortOnError = true
        checkReleaseBuilds = true
        // Известные, но пока не исправленные предупреждения зафиксированы в baseline,
        // чтобы новые проблемы ловились, а старые не блокировали сборку.
        baseline = file("lint-baseline.xml")
        warningsAsErrors = false
        htmlReport = true
        xmlReport = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.androidx.security.crypto)

    // DivKit — Server/Backend-Driven UI framework (used for the "About" screen).
    implementation(libs.divkit)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
// Top-level build file where you can add configuration options common to all sub-projects/modules.

// AGP transitively pulls an old `com.squareup:javapoet` (1.10.0) onto the shared
// plugin classpath, which shadows the newer version (1.13.0) the Hilt Gradle
// plugin needs (parent-first classloading), causing
// `NoSuchMethodError: ClassName.canonicalName()` in `hiltAggregateDepsDebug`.
// Forcing the version here on the root classpath resolves the conflict.
buildscript {
    dependencies {
        classpath(libs.javapoet)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
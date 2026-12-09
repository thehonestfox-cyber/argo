// Top-level build file for didUP Famiglia — Material 3 Expressive rebuild.
// AGP 9 ha il supporto Kotlin integrato: si applica solo il plugin del
// Compose compiler (come nei progetti Android recenti, es. photo-widget).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

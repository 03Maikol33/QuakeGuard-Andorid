// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    //aggiungo il plugin ksp importato in libs.versions.toml
    alias(libs.plugins.ksp) apply false

    //hilt
    alias(libs.plugins.hilt) apply false


    //aggiunto il pligin serialization
    alias(libs.plugins.serialization) apply false

    //secrets
    alias(libs.plugins.secrets) apply false
}
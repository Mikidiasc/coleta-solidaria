plugins {
    // id("com.android.application") version "9.3.3" apply false
    //   id("org.jetbrains.kotlin.android") version "2.2.10" apply false
    //  id("com.google.gms.google-services") version "4.4.0" apply false

    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.gms.google.services) apply false

    alias(libs.plugins.kotlin.android) apply false
}
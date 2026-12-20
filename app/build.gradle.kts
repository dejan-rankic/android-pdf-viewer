plugins {
    id("com.android.application") version "9.4.1"
}

android {
    namespace = "si.dejanrankic.pdf"
    compileSdk = 37
    defaultConfig {
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
}

dependencies {
    implementation("com.github.mhiew:android-pdf-viewer:3.2.0-beta.3")
    implementation("androidx.activity:activity-ktx:1.10.1")
}

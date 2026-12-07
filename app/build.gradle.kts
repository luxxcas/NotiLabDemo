plugins {
    alias(libs.plugins.android.application)
    // AGP 9.x has built-in Kotlin support; org.jetbrains.kotlin.android is not compatible.
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.luxxcas.notilabdemo"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.luxxcas.notilabdemo"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
        androidResources.localeFilters += listOf("en", "zh-rCN")
    }

    buildTypes {
        getByName("debug") { isMinifyEnabled = false }
        getByName("release") { isMinifyEnabled = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)

    // Same Miuix baseline as NotiLab: no Material3, no hand-written animations.
    implementation(libs.miuix.ui)
    implementation(libs.miuix.icons.symbol)

    debugImplementation(libs.androidx.compose.ui.tooling)
}

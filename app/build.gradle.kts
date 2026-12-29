plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.swiftfile.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.swiftfile.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "7.1.0"
    }

    androidResources {
        // Minimal APK size: only package English resources by default
        localeFilters += listOf("en")
    }

    signingConfigs {
        create("release") {
            storeFile = file("swiftfile-release.keystore")
            storePassword = System.getenv("SWIFTFILE_KEYSTORE_PASS") ?: "swiftfile123"
            keyAlias = "swiftfile"
            keyPassword = System.getenv("SWIFTFILE_KEY_PASS") ?: "swiftfile123"
        }
    }

    buildTypes {
        release {
            // R8 minification & resource shrinking for minimal APK and RAM footprint
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = false
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/*.kotlin_module",
                "DebugProbesKt.bin"
            )
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.03.00")
    implementation(composeBom)

    // Minimal, zero-bloat Compose + Material 3 stack
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    debugImplementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1")
}

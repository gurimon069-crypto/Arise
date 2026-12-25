plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val ciBuildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 2
val devKeystore = file("arise-dev.keystore")

android {
    namespace = "com.arise.focus"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.arise.focus"
        minSdk = 26
        targetSdk = 34
        versionCode = ciBuildNumber
        versionName = "1.1.$ciBuildNumber"
    }

    signingConfigs {
        if (devKeystore.exists()) {
            getByName("debug") {
                storeFile = devKeystore
                storePassword = System.getenv("ARISE_STORE_PASS") ?: "arisefocusdev"
                keyAlias = System.getenv("ARISE_KEY_ALIAS") ?: "arisedev"
                keyPassword = System.getenv("ARISE_KEY_PASS") ?: "arisefocusdev"
            }
        }
    }

    buildTypes {
        debug {
            if (devKeystore.exists()) {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
        release {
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
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
}

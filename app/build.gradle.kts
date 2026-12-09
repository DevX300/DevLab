plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.devlab"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.devlab"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    // Navigation between screens
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    // Room
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    // Gson
    implementation(libs.gson)
    // OkHttp
    implementation(libs.okhttp)
    // Browser
    implementation(libs.webkit)
}
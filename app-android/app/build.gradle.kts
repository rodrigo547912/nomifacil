plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "co.edu.sena.nomifacil"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "co.edu.sena.nomifacil"
        minSdk = 24
        targetSdk = 36 // Android 17 (API 37) bloquea las conexiones a la red local sin un permiso especial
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
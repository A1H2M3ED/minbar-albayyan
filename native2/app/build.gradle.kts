plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.a1h2m3ed.minbar.v2"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.a1h2m3ed.minbar.v2"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1-splash"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../../native/keystore/minbar-release.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS") ?: "minbar"
            keyPassword = System.getenv("KEYSTORE_PASSWORD")
        }
    }

    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    androidResources {
        // الصوت لازم يتخزّن غير مضغوط عشان MediaPlayer يقراه من assets بـopenFd
        noCompress += listOf("m4a", "mp3", "mp4")
    }
    buildFeatures { viewBinding = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.cardview:cardview:1.0.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.12.2")
    testImplementation("androidx.test:core:1.6.1")
}

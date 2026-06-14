plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    id("kotlin-parcelize")
}

android {

    namespace = "com.example.myapplication"

    compileSdk = 35

    defaultConfig {

        applicationId = "com.example.myapplication"

        minSdk = 24
        targetSdk = 35

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17
    }

    kotlinOptions {

        jvmTarget = "17"
    }

    buildFeatures {

        viewBinding = true
    }
}

dependencies {

    // =========================================
    // ANDROID CORE
    // =========================================

    implementation(
        "androidx.core:core-ktx:1.16.0"
    )

    implementation(
        "androidx.appcompat:appcompat:1.7.1"
    )

    implementation(
        "androidx.activity:activity-ktx:1.10.1"
    )

    // =========================================
    // MATERIAL DESIGN
    // =========================================

    implementation(
        "com.google.android.material:material:1.12.0"
    )

    // =========================================
    // RECYCLERVIEW
    // =========================================

    implementation(
        "androidx.recyclerview:recyclerview:1.4.0"
    )

    // =========================================
    // ROOM DATABASE
    // =========================================

    implementation(
        "androidx.room:room-runtime:2.7.2"
    )

    implementation(
        "androidx.room:room-ktx:2.7.2"
    )

    kapt(
        "androidx.room:room-compiler:2.7.2"
    )

    // =========================================
    // LIFECYCLE
    // =========================================

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.9.1"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.1"
    )

    // =========================================
    // COROUTINES
    // =========================================

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2"
    )

    // =========================================
    // GLIDE
    // =========================================

    implementation(
        "com.github.bumptech.glide:glide:4.16.0"
    )

    kapt(
        "com.github.bumptech.glide:compiler:4.16.0"
    )

    // =========================================
    // JSOUP
    // =========================================

    implementation(
        "org.jsoup:jsoup:1.18.3"
    )

    // =========================================
    // UNIT TESTS
    // =========================================

    testImplementation(
        "junit:junit:4.13.2"
    )

    // =========================================
    // ANDROID TESTS
    // =========================================

    androidTestImplementation(
        "androidx.test.ext:junit:1.3.0"
    )

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:3.7.0"
    )
}
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sir.racing.stunttruckracingsimulator"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sir.racing.stunttruckracingsimulator"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        multiDexEnabled = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")

    // Appodeal Core SDK + Built-in Ad Adapters
    implementation("com.appodeal.ads.sdk:core:4.4.1")
    implementation("com.appodeal.ads.sdk.networks:bidmachine:4.4.1.0")
    implementation("com.appodeal.ads.sdk.networks:applovin:4.4.1.0")
    implementation("com.appodeal.ads.sdk.networks:admob:4.4.1.0")
}


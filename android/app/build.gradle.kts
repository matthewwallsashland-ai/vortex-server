plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vortex.mmorpg"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.vortex.mmorpg"
        minSdk = 26
        targetSdk = 36
        versionCode = 234
        versionName = "8.63"
    }

    buildTypes {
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
}

dependencies {
    // v2.0: no dependencies. The 3D libGDX build (v1.0–1.0.3)
    // kept crashing on launch with no visible cause, so Vortex
    // is rebuilt on plain Android Canvas — the same route as
    // Stella and Shard Hunter.
    //
    // v7.49: OkHttp for the online mode's WebSocket. A plain
    // Maven library (no Firebase, no google-services plugin).
    // okio-jvm is listed too so tools that skip Gradle
    // metadata still find it.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okio:okio-jvm:3.6.0")
}

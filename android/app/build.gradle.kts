plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// v8.65: decode the stable signing keystore before the android block.
val vortexKsFile = layout.buildDirectory.file("vortex-signing.p12").get().asFile
rootProject.file("vortex-signing.p12.b64").let { b64 ->
    if (b64.exists()) {
        vortexKsFile.parentFile.mkdirs()
        vortexKsFile.writeBytes(java.util.Base64.getDecoder().decode(b64.readText().trim()))
    }
}

android {
    namespace = "com.vortex.mmorpg"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.vortex.mmorpg"
        minSdk = 26
        targetSdk = 36
        versionCode = 236
        versionName = "8.65"
    }

    // v8.65: one stable signing key for every GitHub build, so updates
    // install over the old version instead of conflicting. The keystore
    // ships base64-encoded (vortex-signing.p12.b64) and is decoded here.
    signingConfigs {
        create("vortex") {
            storeFile = vortexKsFile
            storePassword = "vortex123"
            keyAlias = "vortex"
            keyPassword = "vortex123"
            storeType = "PKCS12"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("vortex")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("vortex")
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

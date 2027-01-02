import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Google Play build variant of Vortex (based on v10.37).
// Differences from the GitHub build:
//  - No in-game patcher / update check, no REQUEST_INSTALL_PACKAGES
//    permission (Play policy: updates must come through Play).
//  - Release builds are signed with Matthew's Play UPLOAD key, read
//    from keystore.properties in the project root (never committed).
//    See PLAY-README.md for how to create the keystore.
//  - Built as an Android App Bundle (.aab) for Play Console upload.

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}
val hasUploadKey = keystorePropsFile.exists()

android {
    namespace = "com.vortex.mmorpg"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.vortex.mmorpg"
        minSdk = 26
        targetSdk = 36
        // NOTE: every Play upload needs a HIGHER versionCode than the
        // last one uploaded, even for closed testing. Bump before
        // each new bundle.
        versionCode = 408
        versionName = "10.37"
    }

    signingConfigs {
        if (hasUploadKey) {
            create("playUpload") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Minify/shrink left OFF for the first Play release: the
            // GitHub build ships unminified and untested under R8.
            // Can be enabled later after a closed-test pass.
            isMinifyEnabled = false
            isShrinkResources = false
            if (hasUploadKey) {
                signingConfig = signingConfigs.getByName("playUpload")
            }
            // Without keystore.properties the release bundle is
            // unsigned and Play Console will reject it — by design,
            // so a debug-signed bundle can never be uploaded by
            // accident.
        }
    }

    bundle {
        language {
            // Keep all languages in the base bundle (game is
            // English-only; avoids split-install surprises).
            enableSplit = false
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
    // OkHttp for the online mode's WebSocket. No ads, no analytics,
    // no billing, no Firebase.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okio:okio-jvm:3.6.0")
}

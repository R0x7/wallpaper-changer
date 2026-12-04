plugins {
    id("com.android.application")
}

android {
    namespace = "app.wallpaperchanger"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.wallpaperchanger"
        minSdk = 29
        targetSdk = 36
        // GitHub Actions passes its run number so every release installs over the last one.
        val build = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionCode = build
        versionName = "1.0.$build"
    }

    // Release signing comes from the CI workflow (the key is decrypted there; see signing/README.md).
    // Without these variables a local release build is simply unsigned.
    val keystore = System.getenv("WALLPAPER_KEYSTORE")
    signingConfigs {
        create("release") {
            if (keystore != null) {
                storeFile = file(keystore)
                storePassword = System.getenv("WALLPAPER_KEY_PASSPHRASE")
                keyAlias = "wallpaperchanger"
                keyPassword = System.getenv("WALLPAPER_KEY_PASSPHRASE")
            }
        }
    }

    buildTypes {
        release {
            if (keystore != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

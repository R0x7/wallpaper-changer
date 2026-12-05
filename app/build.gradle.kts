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
    // Without them the release is signed with the debug key so it still installs.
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
            // shortcut: debug-key builds can't be updated in place by release-key builds; users must uninstall once.
            signingConfig = signingConfigs.getByName(if (keystore != null) "release" else "debug")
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

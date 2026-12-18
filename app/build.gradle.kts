plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

val releaseStore = System.getenv("ANDROID_KEYSTORE_PATH")
val releasePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val releaseAlias = System.getenv("ANDROID_KEY_ALIAS")
val releaseKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
val appVersionCode = providers.gradleProperty("versionCode").getOrElse("1").toInt()
val appVersionName = providers.gradleProperty("versionName").getOrElse("1.0.0")

android {
    namespace = "com.jamiashariyyahfeni.parentapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jamiashariyyahfeni.parentapp"
        minSdk = 24
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        create("release") {
            if (releaseStore != null) {
                storeFile = file(releaseStore)
                storePassword = releasePassword
                keyAlias = releaseAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseStore != null) signingConfig = signingConfigs.getByName("release")
        }
    }
}


dependencies {
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-messaging")
}



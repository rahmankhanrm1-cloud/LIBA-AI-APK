plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Launcher icon: the new LIBA AI logo is stored as base64 text
// (app/icon/ic_launcher.png.b64) and decoded into mipmap resources
// at configuration time, before resources are merged.
run {
    val encoded = file("icon/ic_launcher.png.b64")
    if (encoded.exists()) {
        val png = java.util.Base64.getMimeDecoder()
            .decode(encoded.readText())
        val dir = file("src/main/res/mipmap-xxxhdpi")
        dir.mkdirs()
        listOf("ic_launcher.png", "ic_launcher_round.png").forEach { name ->
            val out = java.io.File(dir, name)
            if (!out.exists() || !out.readBytes().contentEquals(png)) {
                out.writeBytes(png)
            }
        }
    }
}

android {
    namespace = "com.libaai.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.libaai.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "1.1"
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
    implementation("androidx.activity:activity-ktx:1.9.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
}

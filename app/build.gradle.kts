import java.io.File
import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Launcher icon: the new LIBA AI logo is stored as base64 text
// (app/icon/ic_launcher.png.b64, a clean PNG with no ICC profile
// chunk) and decoded by a task into a generated res directory
// that is added to the main source set below.
val iconResDir = layout.buildDirectory.dir("generated/iconRes")
val decodeLauncherIcon by tasks.registering {
    val encoded = layout.projectDirectory.file("icon/ic_launcher.png.b64")
    inputs.file(encoded)
    outputs.dir(iconResDir)
    doLast {
        val text = encoded.asFile.readText()
            .replace(Regex("[^A-Za-z0-9+/=]"), "")
        val png = Base64.getDecoder().decode(text)
        val dir = iconResDir.get().dir("mipmap-xxxhdpi").asFile
        dir.mkdirs()
        listOf("ic_launcher.png", "ic_launcher_round.png").forEach { name ->
            File(dir, name).writeBytes(png)
        }
    }
}
// The generated res dir is a main source-set input, so every AGP
// task that reads source-set paths or resources must run after the
// decode task. Without this, Gradle fails validation with an
// implicit-dependency error: first mapDebugSourceSetPaths, then
// generateDebugResources used the output of decodeLauncherIcon
// without declaring a dependency. Cover ALL resource tasks
// (generate/parse/merge/process/package/compile...Resources and
// any other *Resource* task, debug and release) instead of naming
// them one by one.
tasks.matching {
    it.name != "decodeLauncherIcon" && (
        it.name.contains("Resource") ||
            it.name.contains("SourceSetPaths")
        )
}.configureEach { dependsOn(decodeLauncherIcon) }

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

    sourceSets {
        getByName("main") {
            res.srcDir(iconResDir)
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

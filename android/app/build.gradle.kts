import java.util.Properties

plugins {
    id("com.android.application")
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
    id("com.google.gms.google-services")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        load(file.inputStream())
    }
}

val keystoreProperties = Properties().apply {
    val file = rootProject.file("key.properties")
    if (file.exists()) {
        load(file.inputStream())
    }
}

val flutterVersionCode = localProperties["flutter.versionCode"]?.toString()?.toIntOrNull() ?: 1
val flutterVersionName = localProperties["flutter.versionName"]?.toString() ?: "1.0"

android {
    namespace = "com.sheetalshairandbeauty.customer"
    compileSdk = 35 // ✅ Use 34 for now — 36 isn’t officially stable yet

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    defaultConfig {
        applicationId = "com.sheetalshairandbeauty.customer"
        minSdk = 23 // ✅ Fixed (was correct)
        targetSdk = 34 // ✅ Stable target version
        versionCode = flutterVersionCode
        versionName = flutterVersionName
        multiDexEnabled = true // ✅ Keep this for large Firebase builds
    }

    signingConfigs {
        create("release") {
            val storeFilePath = keystoreProperties["storeFile"]?.toString()
            if (storeFilePath != null) {
                storeFile = file(storeFilePath)
            }
            keyAlias = keystoreProperties["keyAlias"]?.toString() ?: ""
            keyPassword = keystoreProperties["keyPassword"]?.toString() ?: ""
            storePassword = keystoreProperties["storePassword"]?.toString() ?: ""
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            // Optional: you can add debug signing config if needed
        }
    }
}

flutter {
    source = "../.."
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("com.google.firebase:firebase-messaging:24.0.3") // ✅ Use stable version for FlutterFire
    implementation("androidx.browser:browser:1.8.0")
}

import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("dev.flutter.flutter-gradle-plugin")
    id("com.google.gms.google-services")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")

if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "com.example.camera_parent"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // ✅ إصلاح AGP 9: تفعيل resValues (كانت مفعّلة تلقائياً في AGP 8)
    // بدونها يرفض AGP 9 النكهات التي تحتوي resValue()
    buildFeatures {
        resValues = true
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
            }
        }
    }

    defaultConfig {
        applicationId = "com.example.camera_parent"
        minSdk = flutter.minSdkVersion
        // targetSdk=33 للإبقاء على عمل الكاميرا في الخلفية على Android 14+
        targetSdk = 33
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    flavorDimensions += "role"

    productFlavors {
        create("parent") {
            dimension = "role"
            applicationIdSuffix = ".parent"
            resValue("string", "app_name", "Camera Parent")
        }

        create("child") {
            dimension = "role"
            applicationIdSuffix = ".child"
            resValue("string", "app_name", "Camera")
        }
    }

    buildTypes {
        release {
            signingConfig = if (keystorePropertiesFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }

            // ✅ تم تعطيل R8 مؤقتاً لضمان استقرار WebRTC والكاميرا.
            // إذا أردت تفعيله لاحقاً، غيّر القيم إلى true
            // وتأكد من وجود ملف proguard-rules.pro
            isMinifyEnabled = false
            isShrinkResources = false
            // proguardFiles(
            //     getDefaultProguardFile("proguard-android-optimize.txt"),
            //     "proguard-rules.pro"
            // )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.5.0"))
    implementation("com.google.firebase:firebase-messaging")
}

flutter {
    source = "../.."
}
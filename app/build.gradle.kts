import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Personal settings stay out of the repository: local.properties is ignored by Git.
val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

fun localSetting(key: String) = "\"${local.getProperty(key, "").trim()}\""

android {
    namespace = "dev.claralivia.projector"
    compileSdk = 34

    defaultConfig {
        applicationId = "dev.claralivia.projector"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "OWNER_NAME", localSetting("owner.name"))
        buildConfigField("String", "ADB_ALLOWED_MAC", localSetting("adb.allowedMac"))
    }

    buildTypes {
        release {
            // R8 keeps the app small, which matters on projectors with little memory and storage.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Sideloaded over adb or USB; it is never distributed through a store.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // ADB client used by the launcher to reach the root shell of the projector itself
    implementation("dev.mobile:dadb:1.2.9") {
        exclude(group = "org.junit.jupiter")
        exclude(group = "org.junit.platform")
        exclude(group = "org.opentest4j")
        exclude(group = "org.apiguardian")
    }
    testImplementation("junit:junit:4.13.2")
}

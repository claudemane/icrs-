import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

android {
    namespace = "com.example.icrs"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.icrs"
        minSdk        = 26
        targetSdk     = 35
        versionCode   = 1
        versionName   = "1.0"
        
        // Safety: default to empty string if GROQ_KEY is missing
        buildConfigField("String", "GROQ_KEY", "\"${localProps["GROQ_KEY"] ?: ""}\"")
    }

    // ── Product Flavors ────────────────────────────────────────────────────────
    flavorDimensions += "environment"

    productFlavors {
        create("dev") {
            dimension            = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix   = "-dev"
            buildConfigField("String",  "BASE_URL",        "\"https://api.dev.icrs.example.com/v1/\"")
            buildConfigField("Boolean", "ENABLE_LOGGING",  "true")
            buildConfigField("Boolean", "CRASH_REPORTING", "false")
            resValue("string", "app_display_name", "ICRS Dev")
        }
        create("prod") {
            dimension            = "environment"
            buildConfigField("String",  "BASE_URL",        "\"https://api.icrs.example.com/v1/\"")
            buildConfigField("Boolean", "ENABLE_LOGGING",  "false")
            buildConfigField("Boolean", "CRASH_REPORTING", "true")
            resValue("string", "app_display_name", "ICRS")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose      = true
        buildConfig  = true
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
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":feature:recommendations"))

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)
}

import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "maro.notes"
    compileSdk = 35

    defaultConfig {
        applicationId = "maro.notes"
        minSdk = 26
        targetSdk = 35
        versionCode = 20
        versionName = "2.0.4"
        vectorDrawables { useSupportLibrary = true }
    }
    signingConfigs {
        create("release") {
            val propsFile = rootProject.file("keystore.properties")
            val props = Properties().apply {
                if (propsFile.exists()) propsFile.inputStream().use { load(it) }
            }
            fun secret(key: String, env: String): String? =
                props.getProperty(key) ?: System.getenv(env)
            val storePath = secret("storeFile", "MARO_KEYSTORE")
            if (storePath != null) {
                storeFile = file(storePath)
                storePassword = secret("storePassword", "MARO_STORE_PASS")
                keyAlias = secret("keyAlias", "MARO_KEY_ALIAS")
                keyPassword = secret("keyPassword", "MARO_KEY_PASS")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (System.getenv("MARO_KEYSTORE") != null || rootProject.file("keystore.properties").exists())
                signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
        debug { applicationIdSuffix = ".debug" }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    lint { checkReleaseBuilds = false; abortOnError = false }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:design"))
    implementation(project(":core:common"))
    implementation(project(":feature:folders"))
    implementation(project(":feature:editor"))
    implementation(project(":feature:notes"))
    implementation(project(":feature:search"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:trash"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    // 1.3.0+ is required for registerForActivityResult on a FragmentActivity;
    // older Fragment versions hand Android a request code with bits above 16.
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.biometric)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.activity.compose)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}

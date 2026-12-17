// AGP 9 Kotlin desteğini kendi içinde getirir: ayrıca "org.jetbrains.kotlin.android" eklenmez.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.evdespor"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.evdespor"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    // AndroidX çekirdek + yaşam döngüsü
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose (BOM ile sürüm uyumu)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navigasyon
    implementation(libs.androidx.navigation.compose)

    // Room (KSP ile kod üretimi)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Fotoğraftan yemek tanıma (cihaz üzerinde, çevrimdışı)
    implementation(libs.mlkit.image.labeling)

    // Birim testleri (JVM üzerinde, emülatör gerektirmez)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

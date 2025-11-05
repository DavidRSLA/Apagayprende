// app/build.gradle.kts (Nivel de Módulo)
plugins {
    // Aplica los plugins al módulo usando los alias.
    // NO se especifica 'version' ni 'apply false' aquí.
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp) // <-- Aplica KSP.
}

android {
    namespace = "com.example.apagayprende"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.apagayprende"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Dependencias estándar (Asegúrate de tenerlas definidas en tu toml)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    // ... otras dependencias ...

    // --- DEPENDENCIAS DE ROOM ---
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    ksp("androidx.room:room-compiler:$room_version") // KSP para el procesador de anotaciones
    implementation("androidx.room:room-ktx:$room_version")
    // --- FIN DEPENDENCIAS DE ROOM ---

    // --- DEPENDENCIAS PARA COROUTINES Y LIFECYCLESCOPE ---
    val lifecycle_version = "2.8.3"
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle_version")

    // --- AÑADE ESTA LÍNEA ---
    // Esta dependencia es para el núcleo de las coroutines (launch, Dispatchers, etc.)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
}


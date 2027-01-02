import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
}

// Token público de Mapbox (tiles, geocoding y direcciones). Vive en
// local.properties, que está en .gitignore: si el archivo o la clave no
// existen, la app compila igualmente con un token vacío.
val tokenMapbox: String = run {
    val archivo = rootProject.file("local.properties")
    if (!archivo.exists()) {
        ""
    } else {
        val propiedades = Properties()
        archivo.inputStream().use { propiedades.load(it) }
        propiedades.getProperty("MAPBOX_TOKEN", "")
    }
}

android {
    namespace = "com.example.paradigmasdesoftware"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.paradigmasdesoftware"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Expone el token de Mapbox a la app vía BuildConfig.MAPBOX_TOKEN.
        buildConfigField("String", "MAPBOX_TOKEN", "\"$tokenMapbox\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
    // Mapa real (MapLibre) cargando los tiles de Mapbox con el token pk.
    implementation(libs.maplibre.android)
    // Ubicación real del dispositivo para el botón «Centrar en mi ubicación».
    implementation("com.google.android.gms:play-services-location:21.3.0")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
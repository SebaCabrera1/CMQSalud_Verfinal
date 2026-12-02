plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android) // necesario porque KSP no funciona con el Kotlin integrado de AGP 9
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // procesador de anotaciones de Room
}

android {
    namespace = "cl.cmqsalud.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "cl.cmqsalud.app"
        minSdk = 26 // java.time (LocalDate) requiere API 26+
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Navegación entre pantallas
    implementation(libs.androidx.navigation.compose)
    // collectAsStateWithLifecycle() y viewModel() dentro de Compose
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Íconos del menú (Checklist, People, History, etc.)
    implementation(libs.androidx.compose.material.icons.extended)
    // Room: persistencia local (SQLite). ksp genera el código del DAO en compilación.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // Retrofit + Gson: llamadas HTTP a la API REST y conversión JSON -> data class
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    // Pruebas unitarias de corrutinas (runTest)
    testImplementation(libs.kotlinx.coroutines.test)
    // Mockito: simula dependencias (repositorio, API) en las pruebas unitarias
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
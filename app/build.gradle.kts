plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.dm3.decasportapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.dm3.decasportapp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    // Versión de Room definida como constante en Kotlin DSL
    val roomVersion = "2.8.5"

    // Librería principal de Room en tiempo de ejecución para gestionar SQLite
    implementation("androidx.room:room-runtime:$roomVersion")

    // Procesador de anotaciones para Java: genera el código de @Entity, @Dao y @Database al compilar
    annotationProcessor("androidx.room:room-compiler:$roomVersion")
}
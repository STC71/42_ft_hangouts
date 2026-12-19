// Configuración del módulo Android que genera la aplicación instalable.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    // Namespace de clases y recursos; applicationId identifica la app instalada.
    namespace = "com.ft_hangouts"
    compileSdk = 36

    defaultConfig {
        // Compatibilidad mínima, nivel objetivo y versión visible del paquete.
        applicationId = "com.ft_hangouts"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        // Mantiene el código Java y el bytecode de Kotlin en Java 17.
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

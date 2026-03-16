
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // Hilt
    id("com.google.dagger.hilt.android") version "2.51.1" apply false

    // KSP (Certifique-se que esta versão bate com sua versão do Kotlin no libs.versions.toml)
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false

    // Google Services (Se estiver usando Firebase/Maps)
    id("com.google.gms.google-services") version "4.4.0" apply false
}

buildscript {
    dependencies {
        // Safe Args para navegação entre fragments
        classpath("androidx.navigation:navigation-safe-args-gradle-plugin:2.8.3")
    }

    repositories {
        google()
        mavenCentral()
    }
}
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "io.github.filipe00x.rpg.app"
    compileSdk = 36

    defaultConfig {
        // O mesmo pacote no relógio e no celular: na loja, os dois viram um app só, com um APK para cada.
        applicationId = "io.github.filipe00x.rpg"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    flavorDimensions += "aparelho"
    productFlavors {
        // O Galaxy Watch8 e os outros relógios com Wear OS 3 ou mais novo.
        create("relogio") {
            dimension = "aparelho"
            minSdk = 30
            // Na loja, o APK do relógio precisa de um número de versão diferente do celular.
            versionCode = 1_000_000 + (defaultConfig.versionCode ?: 1)
        }
        // Celulares com Android 8 ou mais novo.
        create("celular") {
            dimension = "aparelho"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Ainda sem a chave da loja: o APK de release sai assinado com a chave de depuração desta
            // máquina, para instalar direto (adb install). A assinatura de verdade vem com a publicação.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            // O Robolectric lê os textos e o tema do app.
            isIncludeAndroidResources = true
        }
    }

    lint {
        // O jogo é um app de tela cheia desenhado à mão: os avisos de layout do Android não se aplicam.
        abortOnError = false
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":core"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric) {
        // O motor nativo do Robolectric (164 MB) só serve para o SQLite e para o desenho nativo, e os
        // testes não usam nenhum dos dois: o Robolectric 4.18 desenha no modo LEGACY por padrão.
        exclude(group = "org.robolectric", module = "nativeruntime-dist-compat")
    }
}

// Os dois APKs de release com nomes fáceis, em rpg/build/apks: rpg-relogio.apk e rpg-celular.apk.
val apks = tasks.register<Copy>("apks") {
    group = "build"
    description = "Gera os APKs do relógio e do celular em build/apks."
    dependsOn("assembleRelogioRelease", "assembleCelularRelease")
    from(layout.buildDirectory.dir("outputs/apk/relogio/release")) {
        include("*.apk")
        rename { "rpg-relogio.apk" }
    }
    from(layout.buildDirectory.dir("outputs/apk/celular/release")) {
        include("*.apk")
        rename { "rpg-celular.apk" }
    }
    into(rootProject.layout.buildDirectory.dir("apks"))
}

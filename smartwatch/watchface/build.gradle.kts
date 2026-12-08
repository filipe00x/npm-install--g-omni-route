plugins {
    alias(libs.plugins.android.application)
}

// Assinatura de release: se as variaveis abaixo existirem (por exemplo, nos
// secrets do GitHub Actions), o APK sai assinado com a sua chave. Sem elas,
// o APK de release e assinado com a chave de debug, o que basta para instalar
// por ADB no proprio relogio.
val arquivoChave: String? = providers.environmentVariable("MERIDIANO_KEYSTORE").orNull

android {
    namespace = "io.github.filipe00x.meridiano"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.filipe00x.meridiano"
        // Watch Face Format versao 2 = Wear OS 5 (API 34) ou mais novo
        minSdk = 34
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        if (arquivoChave != null) {
            create("release") {
                storeFile = file(arquivoChave)
                storePassword = providers.environmentVariable("MERIDIANO_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("MERIDIANO_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("MERIDIANO_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            // Os recursos so sao referenciados pelo watchface.xml (e nao por
            // codigo), entao o encolhimento de recursos os apagaria.
            isShrinkResources = false
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }
}

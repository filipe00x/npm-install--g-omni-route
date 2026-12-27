pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rpg"

// core: o jogo inteiro (regras, conteúdo e desenho), comum a todas as plataformas.
// ferramentas: utilitários de desenvolvimento, como o gerador de prints.
include(":core", ":ferramentas")

// app: os apps Android do relógio e do celular. Só entra quando há um Android SDK (o caminho em
// local.properties, como sdk.dir, ou na variável ANDROID_HOME); sem ele, o núcleo e os testes
// continuam rodando.
val temSdkDoAndroid = file("local.properties").takeIf { it.exists() }?.readText()?.contains("sdk.dir") == true ||
    !System.getenv("ANDROID_HOME").isNullOrBlank() || !System.getenv("ANDROID_SDK_ROOT").isNullOrBlank()
if (temSdkDoAndroid) include(":app")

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

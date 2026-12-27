import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(project(":core"))
}

application {
    mainClass.set("io.github.filipe00x.rpg.ferramentas.GerarPrintsKt")
}

tasks.named<JavaExec>("run") {
    // Os prints vão para rpg/docs/prova-visual, a partir da raiz do projeto.
    workingDir = rootProject.projectDir
    // Os quadros do GIF da luta ficam na memória até a paleta sair: uns 200 MB.
    jvmArgs("-Dstdout.encoding=UTF-8", "-Djava.awt.headless=true", "-Xmx1g")
}

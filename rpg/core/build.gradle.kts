import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    // Por enquanto só a JVM, usada pelos testes e pelo gerador de prints.
    // Android (relógio e celular) e navegador entram na v0.1.
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// As classes de teste não dividem nada: três de cada vez, cada uma no seu processo.
tasks.withType<Test>().configureEach { maxParallelForks = 3 }

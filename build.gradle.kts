import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.1.21"
    kotlin("plugin.serialization") version "2.1.21"
    id("org.jetbrains.compose") version "1.8.2"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.21"
}

group = "com.roxma.obssessions"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
    implementation("io.obs-websocket.community:client:2.0.0")
    implementation("com.github.kwhat:jnativehook:2.2.2")
    implementation("net.harawata:appdirs:1.5.0")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
    testImplementation("app.cash.turbine:turbine:1.2.0")
}

kotlin {
    jvmToolchain(21)
}

compose.desktop {
    application {
        mainClass = "com.roxma.obssessions.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "OBSSessions"
            packageVersion = "1.0.0"
            windows {
                menuGroup = "OBS Sessions"
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

plugins {
    kotlin("jvm") version "1.9.25"
    id("org.jetbrains.compose") version "1.7.0"
}

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    implementation(compose.desktop.currentOs)
    // Add serial library if needed
    implementation("com.fazecast:jSerialComm:2.10.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0") // use same version as coroutines-core
}

compose.desktop {
    application {
        mainClass = "MainKt"
    }
}
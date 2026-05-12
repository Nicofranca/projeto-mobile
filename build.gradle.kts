plugins {
    kotlin("jvm") version "2.1.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.mongodb:mongodb-driver-sync:4.11.1")
}

kotlin {
    jvmToolchain(21)   // ← adiciona esta linha
}

application {
    mainClass.set("MainKt")
}
plugins {
    kotlin("jvm") version "2.4.20"
    alias(libs.plugins.koin.compiler)
}

group = "me.salmonmoses"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    gradlePluginPortal()
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
}

dependencies {
    testImplementation(kotlin("test"))

    // Koin
    implementation(libs.koin.core)
    // Koin Annotations
    implementation(libs.koin.annotations)
    // define a BOM and its version
    implementation(project.dependencies.platform("com.squareup.okhttp3:okhttp-bom:4.12.0"))

    implementation(kotlin("reflect"))
    // define any required OkHttp artifacts without version
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    implementation("tools.aqua:z3-turnkey:4.14.1")
}

tasks.test {
    useJUnitPlatform()
}

koinCompiler {
    compileSafety = false
    strictSafety = false
    strictSafetyForceOff = true
}
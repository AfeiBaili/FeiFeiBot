import net.mamoe.mirai.console.gradle.BuildMiraiPluginV2

plugins {
    val kotlinVersion = "1.9.0"
    kotlin("jvm") version kotlinVersion
    kotlin("plugin.serialization") version kotlinVersion
    id("net.mamoe.mirai-console") version "2.16.0"
}

mirai {
    jvmTarget = JavaVersion.VERSION_17
}

dependencies {
    implementation("org.jsoup:jsoup:1.19.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.6")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.18.6")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("org.jetbrains.kotlin:kotlin-test:1.8.10")
    implementation("com.github.oshi:oshi-core:6.8.2")
    implementation("io.github.kasukusakura:silk-codec:+")

    //本地库
    implementation(fileTree("lib"))
}

group = "online.afeibaili"
version = rootProject.properties["version"] as String

repositories {
    maven("https://maven.aliyun.com/repository/public")
    mavenCentral()
}

afterEvaluate {
    tasks.named<BuildMiraiPluginV2>("buildPlugin") {
        from(fileTree("lib").map { zipTree(it) })
    }
}
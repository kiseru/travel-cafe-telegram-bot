plugins {
    kotlin("jvm") version "2.4.0"
    application
}

repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("io.github.kotlin-telegram-bot.kotlin-telegram-bot:telegram:10.0.0")
}

application {
    mainClass.set("ru.kiseru.MainKt")
}
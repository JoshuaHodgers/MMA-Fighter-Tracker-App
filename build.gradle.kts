plugins {
    kotlin("jvm") version "2.4.10"
    application
}

group = "ie.setu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}
tasks.test{
    useJUnitPlatform()
}
application{
    mainClass.set("MainKt")
}
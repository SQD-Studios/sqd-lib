plugins {
    id("java-library")
}

group = "com.sqdstudios.sqdlib"
version = "4.1.1"

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
    maven("https://jitpack.io")
    maven("https://hub.spigotmc.org/nexus/content/groups/public/")
    maven("https://maven.chamosmp.net/releases")
    maven ("https://eldonexus.de/repository/maven-public/")
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25

    withSourcesJar()
}
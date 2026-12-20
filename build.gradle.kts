plugins {
    id("net.minecraftforge.gradle") version "7.0.42"
    id("java")
}

group = "com.example.psychoactives"
version = "1.0.0"

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:26.3-66.1.13"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

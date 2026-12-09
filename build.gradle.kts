plugins {
    id("java-library")
    id("com.gradleup.shadow") version ("9.3.1")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://gamingto12.me/maven")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    annotationProcessor("org.projectlombok:lombok:1.18.46")
    implementation("org.projectlombok:lombok:1.18.46")
    compileOnly("com.google.code.gson:gson:2.11.0")
    implementation("org.xerial:sqlite-jdbc:3.47.1.0")
    implementation("me.gamingto12:hexalon-minecraft-api:1.4.5")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    jar {
        enabled = false
    }

    assemble {
        dependsOn(shadowJar)
    }

    processResources {
        val props = mapOf("version" to version)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }

    shadowJar {
        archiveFileName.set("LinguaRelay.jar")
        relocate("me.gamingto12.api.minecraft", "com.aurora.libs.hexalon")
        exclude(
            "org/sqlite/native/FreeBSD/**",
            "org/sqlite/native/Linux-Android/**",
            "org/sqlite/native/Linux-Musl/**",
            "org/sqlite/native/Mac/**",
            "org/sqlite/native/Windows/aarch64/**",
            "org/sqlite/native/Windows/armv7/**",
            "org/sqlite/native/Windows/x86/**",
            "org/sqlite/native/Linux/arm/**",
            "org/sqlite/native/Linux/armv6/**",
            "org/sqlite/native/Linux/armv7/**",
            "org/sqlite/native/Linux/ppc64/**",
            "org/sqlite/native/Linux/riscv64/**",
            "org/sqlite/native/Linux/x86/**"
        )
    }
}

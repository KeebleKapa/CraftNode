import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.compile.JavaCompile

plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "net.keeblekapa"
version = "0.1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

javafx {
    version = "21.0.13.1"
    modules("javafx.controls")
}

application {
    mainClass = "net.keeblekapa.craftnode.app.CraftNodeLauncher"
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 21
}

tasks.test {
    useJUnitPlatform()
}

// Keep the launcher as a plain Java class (rather than a JavaFX Application
// subclass) so the resulting fat JAR can be started with `java -jar`.
tasks.jar {
    manifest {
        attributes(
            "Main-Class" to application.mainClass.get(),
            "Implementation-Title" to "CraftNode",
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to "Keeble Kommunity",
            "License" to "GPL-3.0-only",
        )
    }

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from({
        configurations.runtimeClasspath.get().map { dependency ->
            if (dependency.isDirectory) dependency else zipTree(dependency)
        }
    })

    // Dependency signatures and module descriptors are not valid after their
    // contents have been merged into a single executable JAR.
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    exclude("**/module-info.class")

    from("LICENSE") {
        into("META-INF")
        rename { "LICENSE-CraftNode.txt" }
    }
    from("TRADEMARKS.md") {
        into("META-INF")
    }
    from("THIRD_PARTY_NOTICES.md") {
        into("META-INF")
    }
    from("licenses/openjfx") {
        into("META-INF/licenses/openjfx")
    }
}

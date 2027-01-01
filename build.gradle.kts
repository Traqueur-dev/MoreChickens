plugins {
    id("java-library")
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
    alias(libs.plugins.maven.publish) apply false
}

val targetFolder: File = rootProject.file("target")

allprojects {
    group = "dev.traqueur.morechickens"
    version = rootProject.property("version") as String

    apply(plugin = "java-library")

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    dependencies {
        compileOnly(rootProject.libs.paper.api)

        // Tests run without a server: they need the Bukkit types and Structura to read the bundled files.
        testImplementation(rootProject.libs.paper.api)
        testImplementation(rootProject.libs.structura)
        testImplementation(platform(rootProject.libs.junit.bom))
        testImplementation(rootProject.libs.junit.jupiter)
        // Gradle 9 no longer provides the JUnit Platform launcher, it has to be declared.
        testRuntimeOnly(rootProject.libs.junit.launcher)
    }

    java {
        toolchain.languageVersion = JavaLanguageVersion.of(21)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        testLogging {
            events("failed", "skipped")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}

repositories {
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.oraxen.com/releases")
    maven("https://repo.nexomc.com/releases")
    maven("https://repo.momirealms.net/releases/")
    maven("https://jitpack.io")
}

dependencies {
    implementation(project(":api"))

    // Shaded into the jar and relocated: two plugins can use two versions
    implementation(libs.bundles.libraries)
    implementation(libs.ingenia)

    // Provided by the server, used to turn debug messages on.
    compileOnly(libs.log4j.core)

    // Optional plugin integrations, present only if the plugin is installed.
    compileOnly(libs.modelengine)
    compileOnly(libs.itemsadder)
    compileOnly(libs.oraxen)
    // Its own dependencies clash with the ones of Paper
    compileOnly(libs.nexo) {
        isTransitive = false
    }
    compileOnly(libs.bundles.craftengine) {
        isTransitive = false
    }
    compileOnly(libs.bundles.bettermodel) {
        isTransitive = false
    }
}

// The example packs, zipped for the GitHub release: name of the zip to folder in examples/
val packs = mapOf(
    "Nexo" to "item-plugins/nexo",
    "Oraxen" to "item-plugins/oraxen",
    "ItemsAdder" to "item-plugins/itemsadder",
    "CraftEngine" to "item-plugins/craftengine",
    "Resource" to "resource-pack",
    "BetterModel" to "bettermodel",
).map { (name, folder) ->
    tasks.register<Zip>("zip${name}Pack") {
        from("examples/$folder") {
            exclude("preview.png", "menus.png")
        }
        archiveFileName.set("MoreChickens-$name-pack-${project.version}.zip")
        destinationDirectory.set(targetFolder.resolve("packs"))
    }
}

tasks {
    build {
        dependsOn(shadowJar, packs)
    }

    shadowJar {
        archiveClassifier.set("")
        destinationDirectory.set(targetFolder)
        // The server downloads it, see plugin.yml
        dependencies {
            exclude(dependency("org.yaml:snakeyaml"))
        }
        for (library in listOf("commands", "ingenia", "recipes", "structura")) {
            relocate("fr.traqueur.$library", "fr.traqueur.morechickens.libs.$library")
        }
        manifest {
            // Skips a useless conversion by Paper
            attributes["paperweight-mappings-namespace"] = "mojang"
        }
    }

    runServer {
        minecraftVersion(libs.versions.minecraft.get())
    }

    processResources {
        filteringCharset = "UTF-8"
        val pluginProperties = mapOf(
            "version" to project.version,
            "minecraft" to libs.versions.minecraft.get(),
            "snakeyaml" to libs.versions.snakeyaml.get()
        )
        // Without this, a new version alone would not write plugin.yml again
        inputs.properties(pluginProperties)
        filesMatching("plugin.yml") {
            expand(pluginProperties)
        }
    }

    register<Delete>("cleanTarget") {
        delete(targetFolder)
    }

    named("clean") {
        dependsOn("cleanTarget")
    }
}

plugins {
    id("java-library")
}

val buildNumber = commitsSinceLastTag()

subprojects {
    plugins.apply("java-library")

    group = "${project.property("group")}"
    version = "${project.property("version")}.$buildNumber"

    repositories {
        mavenCentral()
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }

    tasks {
        withType<JavaCompile> {
            options.encoding = "UTF-8"
            options.release.set(17)
        }
        processResources {
            val properties = mapOf(
                "id" to rootProject.name,
                "name" to project.property("artifactName")!!,
                "version" to project.version,
                "group" to project.group,
                "author" to project.property("author")!!,
                "description" to project.property("description")!!,
                "github" to project.property("github")!!
            )
            inputs.properties(properties)
            filesMatching(listOf("version.properties", "META-INF/mods.toml")) {
                expand(properties)
            }
        }
    }
}

fun commitsSinceLastTag(): String {
    return try {
        // Skip this fork's own release tags (e.g. 1.5.122-forge-1.19.2), so the count continues from the upstream tag
        val process = ProcessBuilder("git", "describe", "--tags", "--exclude", "*-*")
            .directory(rootDir)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText().trim()
        if (process.waitFor() != 0) "0" else output.split('-').getOrElse(1) { "0" }
    } catch (e: Exception) {
        "0"
    }
}

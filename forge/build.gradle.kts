plugins {
    alias(libs.plugins.forgegradle)
    alias(libs.plugins.mixingradle)
}

base {
    archivesName.set("${project.property("artifactName")}-Forge")
}

minecraft {
    mappings("official", libs.versions.minecraft.get())
    runs {
        create("server") {
            workingDirectory(project.file("run"))
            property("forge.logging.console.level", "info")
            property("mixin.env.remapRefMap", "true")
            property("mixin.env.refMapRemappingFile", "${projectDir}/build/createSrgToMcp/output.srg")
            mods {
                create("chunky") {
                    source(sourceSets.main.get())
                }
            }
        }
        create("client") {
            workingDirectory(project.file("run"))
            property("forge.logging.console.level", "info")
            property("mixin.env.remapRefMap", "true")
            property("mixin.env.refMapRemappingFile", "${projectDir}/build/createSrgToMcp/output.srg")
            mods {
                create("chunky") {
                    source(sourceSets.main.get())
                }
            }
        }
    }
}

mixin {
    add(sourceSets.main.get(), "chunky.refmap.json")
    config("chunky.mixins.json")
}

dependencies {
    minecraft(libs.forge)
    annotationProcessor("${libs.mixin.get()}:processor")
    implementation(project(":chunky-common"))
    implementation(project(":chunky-nbt"))
}

val bundled = listOf(project(":chunky-common"), project(":chunky-nbt"))

tasks {
    jar {
        bundled.forEach { from(it.extensions.getByType<SourceSetContainer>()["main"].output) }
        archiveFileName.set("${project.property("artifactName")}-Forge-${project.version}.jar")
        manifest {
            attributes(
                mapOf(
                    "Specification-Title" to rootProject.name,
                    "Specification-Vendor" to project.property("author")!!,
                    "Specification-Version" to "1",
                    "Implementation-Title" to rootProject.name,
                    "Implementation-Version" to project.version,
                    "Implementation-Vendor" to project.property("author")!!,
                    "MixinConfigs" to "chunky.mixins.json"
                )
            )
        }
        finalizedBy("reobfJar")
    }
}

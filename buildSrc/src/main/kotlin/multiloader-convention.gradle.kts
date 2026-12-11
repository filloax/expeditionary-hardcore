package com.filloax.gradle

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    `maven-publish`
    idea

    kotlin("jvm")
    kotlin("plugin.serialization")

    // kotlin-compatible javadoc, cannot use base as it errors with kotlin
    id("org.jetbrains.dokka-javadoc")
}

val javaVersion: Int = (property("javaVersion")!! as String).toInt()

base {
    archivesName = property("archives_base_name") as String
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
//    withJavadocJar() // uses dokka for kotlin compat
}

repositories {
    mavenCentral()
    mavenLocal()

    exclusiveContent {
        forRepository {
            maven {
                name = "Sponge"
                url = uri("https://repo.spongepowered.org/repository/maven-public")
            }
        }
        filter { includeGroupAndSubgroups("org.spongepowered") }
    }

    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter { includeGroup("maven.modrinth") }
    }

    maven {
        name = "Kotlin for Forge"
        setUrl("https://thedarkcolour.github.io/KotlinForForge/")
    }

    // tends to error, use modrinth
//    maven("https://maven.terraformersmc.com/releases")

    exclusiveContent {
        forRepository {
            maven {
                name = "Jitpack"
                url = uri("https://jitpack.io")
                metadataSources {
                    mavenPom()
                    artifact()
                    // explicitly do NOT call gradleMetadata()
                }
            }
        }
        filter { includeGroupByRegex("com\\.github\\.(stuhlmeier|filloax).*") }
    }

    exclusiveContent {
        forRepository {
            maven {
                name = "Xander Maven"
                url = uri("https://maven.isxander.dev/releases")
            }
        }
        filter { includeGroup("dev.isxander") }
    }

    // for YACL
    exclusiveContent {
        forRepository {
            maven {
                name = "Quilt"
                url = uri("https://maven.quiltmc.org/repository/release")
            }
        }
        filter { includeGroup("org.quiltmc.parsers") }
    }
}

//region Libs and props
val libs = project.versionCatalogs.find("libs").get()

// Project settings
val modid = property("modid") as String
val modName = property("modName") as String
val modIcon = property("modIcon") as String
val author = property("author") as String
val license = property("license") as String
val displayUrl = property("displayUrl") as String
val modVersion = property("modVersion") as String
val versionType = findProperty("versionType") as String?

val versionSuffix = if (versionType?.isBlank() == true) "" else "-$versionType"

val cydoniaMode = (property("cydoniaMode") as String).toBoolean()
if (cydoniaMode) println("Cydonia mode enabled")

// Main versions
val minecraftVersion = libs.findVersion("minecraft").get()
val minecraftVersionRange = libs.findVersion("minecraft.range").get()
val fabricMinecraftVersionRange = libs.findVersion("minecraft.range.fabric").get()
val fapiVersion = libs.findVersion("fabric.api").get()
val fabricVersion = libs.findVersion("fabric").get()
val fabricKotlinVersion = libs.findVersion("fabric.language.kotlin").get()
val neoforgeVersion = libs.findVersion("neoforge").get()
val neoforgeVersionRange = libs.findVersion("neoforge.range").get()
val kotlinforgeVersion = libs.findVersion("kotlinforge").get()
val kotlinforgeVersionRange = libs.findVersion("kotlinforge.range").get()

// Libraries
val yaclVersion = libs.findVersion("yacl").get().toString()
val filloaxlibVersion = libs.findVersion("filloaxlib").get().toString()
val apibalegoVersion = libs.findVersion("apibalego").get().toString()

//endregion

//region Artifacts
// Declare capabilities on the outgoing configurations.
// Read more about capabilities here: https://docs.gradle.org/current/userguide/component_capabilities.html#sec:declaring-additional-capabilities-for-a-local-component
listOf("apiElements", "runtimeElements", "sourcesElements"/*, "javadocElements"*/).forEach { variant ->
    configurations.getByName(variant).outgoing {
        capability("$group:${base.archivesName.get()}:$version")
        capability("$group:$modid-${project.name}-${minecraftVersion}:$version")
        capability("$group:$modid:$version")
    }
    publishing.publications.withType<MavenPublication>().configureEach {
        suppressPomMetadataWarningsFor(variant)
    }
}
//endregion

//region Task configuration
tasks.jar {
    manifest {
        attributes(mapOf(
                "Specification-Title"     to modName,
                "Specification-Vendor"    to author,
                "Specification-Version"   to modVersion + versionSuffix,
                "Implementation-Title"    to modName,
                "Implementation-Version"  to modVersion + versionSuffix,
                "Implementation-Vendor"   to author,
                "Built-On-Minecraft"      to minecraftVersion
        ))
    }
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JvmTarget.valueOf("JVM_$javaVersion"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    this.options.encoding = "UTF-8"
    this.options.release.set(javaVersion)
    options.compilerArgs.addAll(listOf("-Xlint:all,-classfile,-processing,-deprecation,-serial", "-Xdoclint:none"))
}

tasks.withType<ProcessResources>().configureEach {
    exclude(".cache")

    val metaProps = mapOf(
        "version_prefix" to "$modVersion-$minecraftVersion$versionSuffix",
        "group" to project.group, // Else we target the task's group.
        "display_url" to displayUrl, // Else we target the task's group.
        "minecraft_version" to minecraftVersion,
        "minecraft_version_range" to minecraftVersionRange,
        "fabric_minecraft_version_range" to fabricMinecraftVersionRange,
        "fabric_kotlin_version" to fabricKotlinVersion,
        "fabric_loader_version" to fabricVersion,
        "fapi_version" to fapiVersion,

        "neoforge_version" to neoforgeVersion,
        "neoforge_version_range" to neoforgeVersionRange,
        "kotlinforge_version" to kotlinforgeVersion,
        "kotlinforge_version_range" to kotlinforgeVersionRange,

        "yacl_version" to yaclVersion,
        "filloaxlib_version" to filloaxlibVersion,
        "apibalego_version" to apibalegoVersion,

        "mod_name" to modName,
        "author" to author,
        "mod_id" to modid,
        "mod_icon" to modIcon,
        "license" to license,
    )

    filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "META-INF/neoforge.mods.toml")) {
        expand(metaProps + project.utils(versionCatalogs, ext).extraResourceProps)
    }

    val cydoniaProps = mapOf(
        // non-meta, functional config, read at runtime
        "cydoniaMode" to cydoniaMode,
    )

    filesMatching(listOf("cydonia.properties")) {
        expand(cydoniaProps)
    }

    inputs.properties(metaProps)
    inputs.properties(cydoniaProps)
}
//endregion

// Publishing
publishing {
    repositories {
        mavenLocal()
    }
}

// IDEA no longer automatically downloads sources/javadoc jars for dependencies, so we need to explicitly enable the behavior.
idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

import com.filloax.gradle.*

plugins {
	id("com.filloax.gradle.multiloader-convention")
	id("com.filloax.gradle.multiloader-gametest-base")

	alias(libs.plugins.moddevgradle)
}
val utils = project.utils(versionCatalogs, ext)

val modid = property("modid") as String
val modVersion = property("modVersion") as String
val versionType = findProperty("versionType") as String?
val minecraftVersion = libs.versions.minecraft.asProvider().get()
val cydoniaMode = (property("cydoniaMode") as String).toBoolean()

val versionSuffix = if (versionType?.isBlank() == true) "" else "-$versionType"

version = "$modVersion-$minecraftVersion$versionSuffix-base"

base {
	archivesName = property("archives_base_name") as String
}

neoForge {
	// vanilla mode, see moddevgradle docs
	neoFormVersion = libs.versions.neoform.get()

	accessTransformers.files.from(file("src/main/resources/META-INF/accesstransformer.cfg"))
}

dependencies {
	compileOnly( libs.jsr305 )
	compileOnly( libs.log4j )
	compileOnly( libs.ow.asm )

	compileOnly( libs.mixin )
	compileOnly( libs.mixinextras.common )

	compileOnly( libs.kotlin.stdlib )
	compileOnly( libs.kotlin.reflect )
	compileOnly( libs.kotlin.serialization )

	compileOnly(utils.getFilloaxlib())
	compileOnly(utils.getApibalego())
	compileOnly(utils.getYacl())
	compileOnly(libs.distanthorizons.api)
	compileOnly(libs.iris.fabric)

    //#region Test deps

	// MC classes: reuse the deobfuscated jar from the moddevgradle vanilla-mode task
	testImplementation(files(tasks.named("createMinecraftArtifacts").map { it.outputs.files }))
	// MC runtime deps (brigadier, log4j, authlib, …): same BOM neoform pulls in
	testImplementation("net.neoforged:minecraft-dependencies:$minecraftVersion")

	testImplementation(utils.getFilloaxlib()) { exclude(module = "kotlin-stdlib") }
	testImplementation(libs.kotlin.serialization) { exclude(module = "kotlin-stdlib") }
	testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testImplementation("org.mockito:mockito-core:5.14.2")
	testImplementation("org.mockito.kotlin:mockito-kotlin:5.4.0")

    //#endregion
}

tasks.test {
	useJUnitPlatform()
	jvmArgs("-Dnet.bytebuddy.experimental=true")
}

// Datagen resources
sourceSets.main.get().resources.srcDir(project(":base").file("src/generated/resources"))

// Extra resources only packaged in Cydonia mode
if (cydoniaMode) {
	sourceSets.main.get().resources.srcDir(project(":base").file("src/cydonia/resources"))
} else {
	sourceSets.main.get().resources.srcDir(project(":base").file("src/standard/resources"))
}

configurations {
	create(COMMON_JAVA) {
		isCanBeResolved = false
		isCanBeConsumed = true
	}
	create(COMMON_RESOURCES) {
		isCanBeResolved = false
		isCanBeConsumed = true
	}
	create(COMMON_GAMETEST_JAVA) {
		isCanBeResolved = false
		isCanBeConsumed = true
	}
}

artifacts {
	sourceSets.main.get().java.sourceDirectories.forEach { add(COMMON_JAVA, it) }
	sourceSets.main.get().kotlin.sourceDirectories.forEach { add(COMMON_JAVA, it) }
	sourceSets.main.get().resources.sourceDirectories.forEach { add(COMMON_RESOURCES, it) }
	sourceSets["gametest"].java.sourceDirectories.forEach { add(COMMON_GAMETEST_JAVA, it) }
	sourceSets["gametest"].kotlin.sourceDirectories.forEach { add(COMMON_GAMETEST_JAVA, it) }
}

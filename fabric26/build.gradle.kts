plugins {
	id("net.fabricmc.fabric-loom") version "1.20.2"
	kotlin("jvm") version "2.5.0"
}

fun prop(name: String) = providers.gradleProperty(name).get()

version = prop("mod_version")
group = prop("mod_group")
base.archivesName = "loot_journal-fabric-${prop("minecraft_version")}"

repositories {
	maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/") {
		content { includeGroup("fuzs.forgeconfigapiport") }
	}
	maven("https://api.modrinth.com/maven") {
		content { includeGroup("maven.modrinth") }
	}
	maven("https://maven.neoforged.net/releases") {
		content { includeGroup("com.electronwill.night-config") }
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
	implementation("net.fabricmc:fabric-loader:${prop("loader_version")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${prop("kotlin_version")}")
	implementation("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:${prop("config_api_version")}")
	include("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:${prop("config_api_version")}")
	implementation("maven.modrinth:yacl:${prop("yacl_version")}")
	include("maven.modrinth:yacl:${prop("yacl_version")}")
	compileOnly("maven.modrinth:modmenu:${prop("modmenu_version")}")
	compileOnly("org.jetbrains:annotations:26.0.2")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

val replacements = listOf(
	"dev.obscuria.fragmentum" to "dev.obscuria.loot_journal.fragmentum",
	"ResourceLocation" to "Identifier",
	"key().location()" to "key().identifier()",
	"<T> key(" to "<T : Any> key(",
	"ITEM.get(it)" to "ITEM.getValue(it)",
	"ITEM.tagNames.map { it.location()" to "ITEM.tags.map { it.key().location()",
	"getInstance().setScreen" to "getInstance().gui.setScreen",
	"inventory.items" to "inventory.nonEquipmentItems"
)

val generateSources = tasks.register<Sync>("generateSources") {
	val overrides = fileTree("src/main/kotlin").matching { include("**/*.kt") }.files
		.map { it.relativeTo(file("src/main/kotlin")).invariantSeparatorsPath }
	inputs.property("replacements", replacements.toString())
	from("../src/main/kotlin")
	into(layout.buildDirectory.dir("generated/sources/shared"))
	exclude(overrides)
	exclude("**/platform/**", "**/ItemCounter-*.kt")
	filteringCharset = "UTF-8"
	filter { line -> replacements.fold(line) { text, (from, to) -> text.replace(from, to) } }
}

kotlin.sourceSets.main {
	kotlin.srcDir(generateSources)
}

sourceSets.main {
	resources.srcDirs("../src/main/resources", "src/main/resources")
}

tasks.processResources {
	val modVersion = prop("mod_version")
	val minecraftVersion = prop("minecraft_version")
	inputs.property("version", modVersion)
	inputs.property("minecraft", minecraftVersion)
	exclude("transformers/**", "pack.mcmeta", "**/*.json5")
	duplicatesStrategy = DuplicatesStrategy.INCLUDE
	filesMatching("fabric.mod.json") {
		expand("mod_version" to modVersion, "minecraft_version" to minecraftVersion)
	}
}

tasks.jar {
	from("../LICENSE.md")
}

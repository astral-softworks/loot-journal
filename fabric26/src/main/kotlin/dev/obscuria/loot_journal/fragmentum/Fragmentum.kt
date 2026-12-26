package dev.obscuria.loot_journal.fragmentum

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import java.nio.file.Path

object Fragmentum {

	val PLATFORM = Platform

	fun id(namespace: String, path: String): Identifier = Identifier.fromNamespaceAndPath(namespace, path)

	object Platform {

		fun configDir(): Path = FabricLoader.getInstance().configDir
	}
}

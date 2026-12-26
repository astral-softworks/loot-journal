package dev.obscuria.loot_journal.fragmentum.api.registry

import com.mojang.serialization.Codec
import net.fabricmc.fabric.api.resource.v1.ResourceLoader
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller

class AssetRegistry<T : Any> private constructor() {

	private val elements = mutableMapOf<Identifier, T>()

	val entries: Set<Map.Entry<Identifier, T>>
		get() = elements.entries

	private inner class Listener(path: String, codec: Codec<T>) :
		SimpleJsonResourceReloadListener<T>(codec, FileToIdConverter.json(path)) {

		override fun apply(loaded: Map<Identifier, T>, manager: ResourceManager, profiler: ProfilerFiller) {
			elements.clear()
			elements.putAll(loaded)
			ON_RELOAD_END.listeners.forEach { it() }
		}
	}

	class ReloadEvent {

		internal val listeners = mutableListOf<() -> Unit>()

		fun register(listener: () -> Unit) {
			listeners.add(listener)
		}
	}

	companion object {

		val ON_RELOAD_END = ReloadEvent()

		fun <T : Any> create(id: Identifier, path: String, codec: Codec<T>): AssetRegistry<T> {
			val registry = AssetRegistry<T>()
			ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id, registry.Listener(path, codec))
			return registry
		}
	}
}

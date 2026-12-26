package dev.obscuria.loot_journal.fragmentum.api.registry

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey

object FragmentumRegistry {

	fun registrar(modId: String) = Registrar()

	class Registrar {

		private val registries = mutableMapOf<ResourceKey<*>, Registry<*>>()

		fun <T : Any> createRegistry(key: ResourceKey<Registry<T>>): Registry<T> {
			return FabricRegistryBuilder.create(key).buildAndRegister().also { registries[key] = it }
		}

		@Suppress("UNCHECKED_CAST")
		fun <T : Any> registry(key: ResourceKey<Registry<T>>): Registry<T> = registries.getValue(key) as Registry<T>
	}
}

class BootstrapContext<T : Any> private constructor(
	private val registry: Registry<T>,
	private val id: (String) -> Identifier
) {

	fun register(name: String, value: () -> T) {
		Registry.register(registry, id(name), value())
	}

	companion object {

		fun <T : Any> create(
			registrar: FragmentumRegistry.Registrar,
			key: ResourceKey<Registry<T>>,
			id: (String) -> Identifier
		) = BootstrapContext(registrar.registry(key), id)
	}
}

package dev.obscuria.loot_journal.fragmentum.api.config

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.common.ModConfigSpec

class ConfigBuilder private constructor(private val file: String) {

	private val builder = ModConfigSpec.Builder()
	private val values = linkedSetOf<Configurable<*>>()

	fun comment(vararg lines: String) {
		builder.comment(*lines)
	}

	fun pushCategory(name: String) {
		builder.push(name)
	}

	fun popCategory() {
		builder.pop()
	}

	fun defineBool(name: String, default: Boolean): Configurable<Boolean> {
		return add(name, default, builder.define(name, default))
	}

	fun defineInt(name: String, default: Int, min: Int, max: Int): Configurable<Int> {
		return add(name, default, builder.defineInRange(name, default, min, max))
	}

	fun defineDouble(name: String, default: Double, min: Double, max: Double): Configurable<Double> {
		return add(name, default, builder.defineInRange(name, default, min, max))
	}

	fun defineString(name: String, default: String): Configurable<String> {
		return add(name, default, builder.define(name, default))
	}

	fun <T : Enum<T>> defineEnum(name: String, default: T): Configurable<T> {
		return add(name, default, builder.defineEnum(name, default))
	}

	fun defineList(name: String, default: List<String>): Configurable<List<String>> {
		@Suppress("UNCHECKED_CAST")
		val value = builder.defineListAllowEmpty(name, default, { "" }) { it is String } as ModConfigSpec.ConfigValue<List<String>>
		return add(name, default, value)
	}

	fun buildClient(modId: String) = build(modId, ModConfig.Type.CLIENT)

	fun buildServer(modId: String) = build(modId, ModConfig.Type.SERVER)

	private fun build(modId: String, type: ModConfig.Type): Set<Configurable<*>> {
		ConfigRegistry.INSTANCE.register(modId, type, builder.build(), file)
		return values
	}

	private fun <T : Any> add(name: String, default: T, value: ModConfigSpec.ConfigValue<T>): Configurable<T> {
		return Value(name, default, value).also(values::add)
	}

	private class Value<T : Any>(
		override val name: String,
		override val default: T,
		private val value: ModConfigSpec.ConfigValue<T>
	) : Configurable<T> {

		override fun get(): T = value.get()

		override fun set(value: T) = this.value.set(value)

		override fun save() = value.save()
	}

	companion object {

		fun create(file: String) = ConfigBuilder(file)
	}
}

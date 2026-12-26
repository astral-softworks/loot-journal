package dev.obscuria.loot_journal.fragmentum.api.config.dsl

import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.YetAnotherConfigLib
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

@DslMarker
annotation class ConfigDsl

object ConfigKeys {

	fun category(modId: String, key: String) = "config.$modId.category.$key"

	fun option(modId: String, key: String) = "config.$modId.option.$key"

	fun label(modId: String, key: String) = "config.$modId.label.$key"
}

fun interface OptionEntry {

	fun build(modId: String): Option<*>
}

fun interface GroupEntry {

	fun buildGroup(modId: String): OptionGroup
}

@ConfigDsl
interface OptionContainer {

	fun add(option: OptionEntry)

	operator fun OptionEntry.unaryPlus() = add(this)
}

@ConfigDsl
abstract class DescribedNode(private val key: String) {

	var name: Component? = null
	var description: Component? = null

	protected fun resolveName(modId: String): Component {
		return name ?: Component.translatable(ConfigKeys.option(modId, key))
	}

	protected fun resolveDescription(modId: String): OptionDescription {
		return OptionDescription.of(description ?: Component.translatable("${ConfigKeys.option(modId, key)}.desc"))
	}
}

class GroupScope(private val title: Component) : OptionContainer, GroupEntry {

	var collapsed = false
	var description: Component? = null

	private val options = mutableListOf<OptionEntry>()

	override fun add(option: OptionEntry) {
		options.add(option)
	}

	override fun buildGroup(modId: String): OptionGroup {
		val builder = OptionGroup.createBuilder().name(title).collapsed(collapsed)
		description?.let { builder.description(OptionDescription.of(it)) }
		options.forEach { builder.option(it.build(modId)) }
		return builder.build()
	}
}

class CategoryScope(private val modId: String, title: Component) : OptionContainer {

	private val builder = ConfigCategory.createBuilder().name(title)

	override fun add(option: OptionEntry) {
		builder.option(option.build(modId))
	}

	fun add(group: GroupEntry) {
		builder.group(group.buildGroup(modId))
	}

	operator fun GroupEntry.unaryPlus() = add(this)

	internal fun build(): ConfigCategory = builder.build()
}

@ConfigDsl
class ConfigScreenScope(private val modId: String) {

	var title: Component? = null
	var onSave: () -> Unit = {}

	private val categories = mutableListOf<ConfigCategory>()

	fun category(key: String, block: CategoryScope.() -> Unit) {
		category(Component.translatable(ConfigKeys.category(modId, key)), block)
	}

	fun category(title: Component, block: CategoryScope.() -> Unit) {
		categories.add(CategoryScope(modId, title).apply(block).build())
	}

	internal fun build(parent: Screen): Screen {
		return YetAnotherConfigLib.createBuilder()
			.title(title ?: Component.literal(modId))
			.categories(categories)
			.save { onSave() }
			.build()
			.generateScreen(parent)
	}
}

fun buildConfigScreen(parent: Screen, modId: String, block: ConfigScreenScope.() -> Unit): Screen {
	return ConfigScreenScope(modId).apply(block).build(parent)
}

fun CategoryScope.group(title: Component, block: GroupScope.() -> Unit) {
	add(GroupScope(title).apply(block) as GroupEntry)
}

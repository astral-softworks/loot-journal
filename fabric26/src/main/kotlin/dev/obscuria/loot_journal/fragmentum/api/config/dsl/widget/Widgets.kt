package dev.obscuria.loot_journal.fragmentum.api.config.dsl.widget

import dev.isxander.yacl3.api.ButtonOption
import dev.isxander.yacl3.api.LabelOption
import dev.isxander.yacl3.api.ListOption
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.controller.ColorControllerBuilder
import dev.isxander.yacl3.api.controller.ControllerBuilder
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder
import dev.isxander.yacl3.api.controller.DropdownStringControllerBuilder
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.StringControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import dev.obscuria.loot_journal.fragmentum.api.common.color.ARGB
import dev.obscuria.loot_journal.fragmentum.api.common.color.argbOf
import dev.obscuria.loot_journal.fragmentum.api.config.Configurable
import dev.obscuria.loot_journal.fragmentum.api.config.dsl.DescribedNode
import dev.obscuria.loot_journal.fragmentum.api.config.dsl.GroupEntry
import dev.obscuria.loot_journal.fragmentum.api.config.dsl.OptionContainer
import dev.obscuria.loot_journal.fragmentum.api.config.dsl.OptionEntry
import dev.obscuria.loot_journal.fragmentum.api.config.format.DoubleFormatter
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.awt.Color

class OptionWidget<T : Any>(
	private val config: Configurable<T>,
	private val controller: (Option<T>) -> ControllerBuilder<T>
) : DescribedNode(config.name), OptionEntry {

	override fun build(modId: String): Option<*> = Option.createBuilder<T>()
		.name(resolveName(modId))
		.description(resolveDescription(modId))
		.binding(config.default, config::get, config::set)
		.controller(controller)
		.build()
}

class ButtonWidget(key: String) : DescribedNode(key), OptionEntry {

	var text: Component = Component.empty()

	private var action: (Screen) -> Unit = {}

	fun action(action: (Screen) -> Unit) {
		this.action = action
	}

	override fun build(modId: String): Option<*> = ButtonOption.createBuilder()
		.name(resolveName(modId))
		.text(text)
		.description(resolveDescription(modId))
		.action { screen, _ -> action(screen) }
		.build()
}

class DropdownStringListWidget(
	private val config: Configurable<List<String>>,
	var valuesProvider: () -> List<String>
) : DescribedNode(config.name), GroupEntry {

	var allowAnyValue = false

	override fun buildGroup(modId: String): OptionGroup {
		val values = valuesProvider()
		return ListOption.createBuilder<String>()
			.name(resolveName(modId))
			.description(resolveDescription(modId))
			.binding(config.default, config::get, config::set)
			.controller { DropdownStringControllerBuilder.create(it).values(values).allowAnyValue(allowAnyValue).allowEmptyValue(true) }
			.initial("")
			.build()
	}
}

fun OptionContainer.label(text: Component) = add { LabelOption.create(text) }

fun buttonOption(key: String, block: ButtonWidget.() -> Unit) = ButtonWidget(key).apply(block)

fun checkBoxOption(config: Configurable<Boolean>, block: OptionWidget<Boolean>.() -> Unit = {}): OptionEntry {
	return OptionWidget(config, TickBoxControllerBuilder::create).apply(block)
}

fun stringFieldOption(config: Configurable<String>): OptionEntry {
	return OptionWidget(config, StringControllerBuilder::create)
}

fun <E : Enum<E>> enumCycleOption(config: Configurable<E>): OptionEntry {
	return OptionWidget(config) { EnumControllerBuilder.create(it).enumClass(config.default.declaringJavaClass) }
}

fun intSliderOption(
	config: Configurable<Int>,
	step: Int, min: Int, max: Int,
	formatter: DoubleFormatter,
	block: OptionWidget<Int>.() -> Unit = {}
): OptionEntry = OptionWidget(config) { option ->
	IntegerSliderControllerBuilder.create(option).range(min, max).step(step).formatValue { formatter.format(it.toDouble()) }
}.apply(block)

fun doubleSliderOption(
	config: Configurable<Double>,
	step: Double, min: Double, max: Double,
	formatter: DoubleFormatter,
	block: OptionWidget<Double>.() -> Unit = {}
): OptionEntry = OptionWidget(config) { option ->
	DoubleSliderControllerBuilder.create(option).range(min, max).step(step).formatValue { formatter.format(it) }
}.apply(block)

fun dropdownStringOption(config: Configurable<String>, values: () -> List<String>): OptionEntry {
	return OptionWidget(config) { DropdownStringControllerBuilder.create(it).values(values()) }
}

fun dropdownStringListOption(
	config: Configurable<List<String>>,
	values: () -> List<String> = { emptyList() },
	block: DropdownStringListWidget.() -> Unit = {}
): GroupEntry = DropdownStringListWidget(config, values).apply(block)

fun colorArgbOption(config: Configurable<ARGB>, block: OptionWidget<Color>.() -> Unit = {}): OptionEntry {
	return OptionWidget(object : Configurable<Color> {
		override val name get() = config.name
		override val default get() = Color(config.default.decimal(), true)
		override fun get() = Color(config.get().decimal(), true)
		override fun set(value: Color) = config.set(argbOf(value.rgb))
		override fun save() = config.save()
	}) { ColorControllerBuilder.create(it).allowAlpha(true) }.apply(block)
}

package dev.obscuria.loot_journal.fragmentum.api.config.format

import net.minecraft.network.chat.Component
import java.math.BigDecimal
import java.math.RoundingMode

fun interface DoubleFormatter {

	fun format(value: Double): Component
}

object DoubleFormatters {

	val RAW = DoubleFormatter { Component.literal(trim(it)) }
	val PERCENTAGE = DoubleFormatter { Component.translatable("config.loot_journal.format.percent", trim(it * 100)) }
	val SECONDS = DoubleFormatter { Component.translatable("config.loot_journal.format.seconds", trim(it)) }

	private fun trim(value: Double): String {
		val text = BigDecimal(value).setScale(3, RoundingMode.HALF_UP).toPlainString()
		return text.trimEnd('0').trimEnd('.')
	}
}

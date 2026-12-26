package dev.obscuria.loot_journal.client.renderer

import dev.obscuria.loot_journal.config.ClientConfig
import kotlin.math.abs

object PickupRenderUtil {

	const val PICKUP_HEIGHT: Int = 14

	fun render(context: PickupContext) {
		context.pushModulate(context.progress)

		context.renderer.pose.pushMatrix()
		context.renderer.pose.translate(context.originOffset.toFloat(), 0f)
		context.style.panel.render(context)
		context.renderer.pose.translate(context.paddingEdge.toFloat(), context.paddingTop.toFloat())
		val iconPosition = context.layout.findFirst("ICON")
		if (iconPosition != null) {
			context.renderer.pose.pushMatrix()
			context.renderer.pose.translate(iconPosition.centerX.toFloat(), PICKUP_HEIGHT * 0.5f)
			context.style.banner.render(context)
			context.renderer.pose.popMatrix()
		}
		ClientConfig.Cache.LAYOUT.render(context)
		context.renderer.pose.popMatrix()

		context.popModulate()
	}

	fun abbreviate(value: Int): String {
		return abbreviate(value.toDouble())
	}

	fun abbreviate(value: Double): String {
		if (!ClientConfig.ABBREVIATE_NUMBERS.get()) return value.toInt().toString()
		return when {
			abs(value) >= 1_000_000_000 -> abbreviate(value / 1_000_000_000, "B")
			abs(value) >= 1_000_000 -> abbreviate(value / 1_000_000, "M")
			abs(value) >= 1_000 -> abbreviate(value / 1_000, "K")
			else -> value.toInt().toString()
		}
	}

	private fun abbreviate(value: Double, suffix: String): String {
		return if (value >= 100) "%.0f%s".format(value, suffix) else "%.1f%s".format(value, suffix)
	}
}

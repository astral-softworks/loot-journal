package dev.obscuria.loot_journal.fragmentum.api.common.color

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import kotlin.math.roundToInt

data class ARGB(
	val alpha: Float,
	val red: Float,
	val green: Float,
	val blue: Float
) {

	fun decimal(): Int = channel(alpha) shl 24 or toRGB().decimal()

	fun hex(): String = "#%08X".format(decimal())

	fun toRGB() = RGB(red, green, blue)

	fun lerp(other: ARGB, delta: Float) = ARGB(
		alpha + (other.alpha - alpha) * delta,
		red + (other.red - red) * delta,
		green + (other.green - green) * delta,
		blue + (other.blue - blue) * delta
	)

	companion object {

		val CODEC: Codec<ARGB> = Codec.STRING.comapFlatMap({ text ->
			runCatching { argbOf(text) }.fold({ DataResult.success(it) }, { DataResult.error { "Invalid color '$text'" } })
		}, ARGB::hex)
	}
}

data class RGB(
	val red: Float,
	val green: Float,
	val blue: Float
) {

	fun decimal(): Int = channel(red) shl 16 or (channel(green) shl 8) or channel(blue)
}

fun argbOf(alpha: Float, red: Float, green: Float, blue: Float) = ARGB(alpha, red, green, blue)

fun argbOf(decimal: Int) = ARGB(
	(decimal ushr 24) / 255f,
	(decimal shr 16 and 255) / 255f,
	(decimal shr 8 and 255) / 255f,
	(decimal and 255) / 255f
)

fun argbOf(hex: String): ARGB {
	val digits = hex.removePrefix("#")
	require(digits.length == 6 || digits.length == 8) { "Expected #RRGGBB or #AARRGGBB, got '$hex'" }
	return argbOf(digits.padStart(8, 'F').toLong(16).toInt())
}

private fun channel(value: Float): Int = (value.coerceIn(0f, 1f) * 255f).roundToInt()

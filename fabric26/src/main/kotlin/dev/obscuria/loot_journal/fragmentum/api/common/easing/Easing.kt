package dev.obscuria.loot_journal.fragmentum.api.common.easing

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

fun interface EasingFunction {

	fun apply(t: Float): Float

	fun mergeOut(out: EasingFunction, split: Float) = EasingFunction { t ->
		if (t < split) apply((t / split).coerceIn(0f, 1f))
		else 1f - out.apply(((t - split) / (1f - split)).coerceIn(0f, 1f))
	}
}

enum class Easing(private val function: (Double) -> Double) : EasingFunction {
	LINEAR({ it }),
	CEIL({ 1.0 }),
	FLOOR({ 0.0 }),
	EASE_IN_SINE({ 1 - cos(it * PI / 2) }),
	EASE_OUT_SINE({ sin(it * PI / 2) }),
	EASE_IN_OUT_SINE({ -(cos(PI * it) - 1) / 2 }),
	EASE_IN_QUAD({ it.pow(2) }),
	EASE_OUT_QUAD({ 1 - (1 - it).pow(2) }),
	EASE_IN_OUT_QUAD({ inOut(it, 2) }),
	EASE_IN_CUBIC({ it.pow(3) }),
	EASE_OUT_CUBIC({ 1 - (1 - it).pow(3) }),
	EASE_IN_OUT_CUBIC({ inOut(it, 3) }),
	EASE_IN_QUART({ it.pow(4) }),
	EASE_OUT_QUART({ 1 - (1 - it).pow(4) }),
	EASE_IN_OUT_QUART({ inOut(it, 4) }),
	EASE_IN_QUINT({ it.pow(5) }),
	EASE_OUT_QUINT({ 1 - (1 - it).pow(5) }),
	EASE_IN_OUT_QUINT({ inOut(it, 5) }),
	EASE_IN_EXPO({ if (it <= 0) 0.0 else 2.0.pow(10 * it - 10) }),
	EASE_OUT_EXPO({ if (it >= 1) 1.0 else 1 - 2.0.pow(-10 * it) }),
	EASE_IN_OUT_EXPO({
		when {
			it <= 0 -> 0.0
			it >= 1 -> 1.0
			it < 0.5 -> 2.0.pow(20 * it - 10) / 2
			else -> (2 - 2.0.pow(-20 * it + 10)) / 2
		}
	}),
	EASE_IN_CIRCLE({ 1 - root(1 - it.pow(2)) }),
	EASE_OUT_CIRCLE({ root(1 - (it - 1).pow(2)) }),
	EASE_IN_OUT_CIRCLE({
		if (it < 0.5) (1 - root(1 - (2 * it).pow(2))) / 2
		else (root(1 - (2 - 2 * it).pow(2)) + 1) / 2
	}),
	EASE_IN_BACK({ 2.70158 * it.pow(3) - 1.70158 * it.pow(2) }),
	EASE_OUT_BACK({ 1 + 2.70158 * (it - 1).pow(3) + 1.70158 * (it - 1).pow(2) }),
	EASE_IN_OUT_BACK({
		if (it < 0.5) (2 * it).pow(2) * (3.5949095 * 2 * it - 2.5949095) / 2
		else ((2 * it - 2).pow(2) * (3.5949095 * (it * 2 - 2) + 2.5949095) + 2) / 2
	}),
	EASE_IN_ELASTIC({
		if (it <= 0) 0.0 else if (it >= 1) 1.0
		else -2.0.pow(10 * it - 10) * sin((it * 10 - 10.75) * (2 * PI / 3))
	}),
	EASE_OUT_ELASTIC({
		if (it <= 0) 0.0 else if (it >= 1) 1.0
		else 2.0.pow(-10 * it) * sin((it * 10 - 0.75) * (2 * PI / 3)) + 1
	}),
	EASE_IN_OUT_ELASTIC({
		when {
			it <= 0 -> 0.0
			it >= 1 -> 1.0
			it < 0.5 -> -(2.0.pow(20 * it - 10) * sin((20 * it - 11.125) * (2 * PI / 4.5))) / 2
			else -> 2.0.pow(-20 * it + 10) * sin((20 * it - 11.125) * (2 * PI / 4.5)) / 2 + 1
		}
	}),
	EASE_IN_BOUNCE({ 1 - bounce(1 - it) }),
	EASE_OUT_BOUNCE({ bounce(it) }),
	EASE_IN_OUT_BOUNCE({ if (it < 0.5) (1 - bounce(1 - 2 * it)) / 2 else (1 + bounce(2 * it - 1)) / 2 }),
	EASE_OUT_IN_SINE({ outIn(it, EASE_OUT_SINE, EASE_IN_SINE) }),
	EASE_OUT_IN_CIRCLE({ outIn(it, EASE_OUT_CIRCLE, EASE_IN_CIRCLE) }),
	EASE_OUT_IN_QUAD({ outIn(it, EASE_OUT_QUAD, EASE_IN_QUAD) }),
	EASE_OUT_IN_CUBIC({ outIn(it, EASE_OUT_CUBIC, EASE_IN_CUBIC) }),
	EASE_OUT_IN_QUART({ outIn(it, EASE_OUT_QUART, EASE_IN_QUART) }),
	EASE_OUT_IN_QUINT({ outIn(it, EASE_OUT_QUINT, EASE_IN_QUINT) }),
	EASE_OUT_IN_EXPO({ outIn(it, EASE_OUT_EXPO, EASE_IN_EXPO) }),
	EASE_OUT_IN_BACK({ outIn(it, EASE_OUT_BACK, EASE_IN_BACK) }),
	EASE_OUT_IN_ELASTIC({ outIn(it, EASE_OUT_ELASTIC, EASE_IN_ELASTIC) }),
	EASE_OUT_IN_BOUNCE({ outIn(it, EASE_OUT_BOUNCE, EASE_IN_BOUNCE) });

	val serializedName: String get() = name

	override fun apply(t: Float): Float = function(t.toDouble()).toFloat()
}

private fun outIn(t: Double, out: Easing, into: Easing): Double {
	return if (t < 0.5) out.apply((2 * t).toFloat()) / 2.0 else 0.5 + into.apply((2 * t - 1).toFloat()) / 2.0
}

private fun inOut(t: Double, power: Int): Double {
	return if (t < 0.5) 2.0.pow(power - 1) * t.pow(power) else 1 - (-2 * t + 2).pow(power) / 2
}

private fun root(value: Double): Double = sqrt(value.coerceAtLeast(0.0))

private fun bounce(t: Double): Double = when {
	t < 1 / 2.75 -> 7.5625 * t * t
	t < 2 / 2.75 -> 7.5625 * (t - 1.5 / 2.75).pow(2) + 0.75
	t < 2.5 / 2.75 -> 7.5625 * (t - 2.25 / 2.75).pow(2) + 0.9375
	else -> 7.5625 * (t - 2.625 / 2.75).pow(2) + 0.984375
}

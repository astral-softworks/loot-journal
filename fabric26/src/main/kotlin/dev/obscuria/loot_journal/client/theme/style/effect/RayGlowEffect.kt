package dev.obscuria.loot_journal.client.theme.style.effect

import com.mojang.renderpearl.api.pipeline.BlendFactor
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dev.obscuria.loot_journal.fragmentum.api.common.color.ARGB
import dev.obscuria.loot_journal.fragmentum.api.common.color.argbOf
import dev.obscuria.loot_journal.fragmentum.api.common.easing.Easing
import dev.obscuria.loot_journal.LootJournal
import dev.obscuria.loot_journal.client.renderer.PickupContext
import dev.obscuria.loot_journal.client.theme.style.vars.Var
import dev.obscuria.loot_journal.config.ClientConfig
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth

data class RayGlowEffect(
	val primaryColor: Var<ARGB>,
	val secondaryColor: Var<ARGB>,
	val scale: Var<Float>
) : IconEffect {

	override fun render(context: PickupContext) {
		if (!ClientConfig.RAY_GLOW_ENABLED.get()) return

		val primary = primaryColor.get()
		val secondary = secondaryColor.get()

		val time = context.timeInSeconds
		val baseScale = Mth.clamp(Easing.EASE_OUT_CUBIC.apply(time / 0.5f), 0f, 1f) * 2.0f
		val animatedScale = baseScale + maxOf(0f, Easing.EASE_IN_CUBIC.mergeOut(Easing.EASE_OUT_CUBIC, 0.35f).apply(time))

		context.renderer.pose.pushMatrix()
		val baseGlowScale = scale.get()
		context.renderer.pose.scale(baseGlowScale, baseGlowScale)

		context.pushModulate(primary)
		renderSegment(context, animatedScale, 0.5f, time)
		context.popModulate()

		context.pushModulate(primary.lerp(secondary, 0.5f))
		renderSegment(context, animatedScale * 0.75f, -0.33f, time)
		context.popModulate()

		context.pushModulate(secondary)
		renderSegment(context, animatedScale * 0.5f, 0.25f, time)
		context.popModulate()

		context.renderer.pose.popMatrix()
	}

	override fun codec() = CODEC

	private fun renderSegment(context: PickupContext, scale: Float, rotDelta: Float, timer: Float) {
		context.renderer.pose.pushMatrix()
		context.renderer.pose.scale(scale, scale)
		context.renderer.pose.rotate(rotDelta * 3f + rotDelta * timer)
		context.renderer.blit(TEXTURE, -32, -32, 0f, 0f, 64, 64, 64, 64, PIPELINE)
		context.renderer.pose.popMatrix()
	}

	companion object {

		private val EPIC_PRIMARY: Var<ARGB> = Var.DirectVar(argbOf("#FFF00FFF"))
		private val EPIC_SECONDARY: Var<ARGB> = Var.DirectVar(argbOf("#FFFF5E0F"))
		private val FULL_SCALE: Var<Float> = Var.DirectVar(1f)

		val TEXTURE: Identifier = LootJournal.id("textures/gui/effect_ray_glow.png")
		val PIPELINE: RenderPipeline = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
			.withLocation(LootJournal.id("gui/ray_glow"))
			.withColorTargetState(ColorTargetState(BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA)))
			.build()
		val EPIC = RayGlowEffect(EPIC_PRIMARY, EPIC_SECONDARY, FULL_SCALE)
		val XP = RayGlowEffect(
			Var.DirectVar(argbOf("#FF0FA000")),
			Var.DirectVar(argbOf("#FFA69F01")),
			Var.DirectVar(0.5f)
		)

		val CODEC: MapCodec<RayGlowEffect> = RecordCodecBuilder.mapCodec { builder ->
			builder.group(
				Var.COLOR.optionalFieldOf("primary_color", EPIC_PRIMARY).forGetter(RayGlowEffect::primaryColor),
				Var.COLOR.optionalFieldOf("secondary_color", EPIC_SECONDARY).forGetter(RayGlowEffect::secondaryColor),
				Var.FLOAT.optionalFieldOf("scale", FULL_SCALE).forGetter(RayGlowEffect::scale)
			).apply(builder, ::RayGlowEffect)
		}
	}
}

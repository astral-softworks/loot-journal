package dev.obscuria.loot_journal.versioned

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import dev.obscuria.loot_journal.client.renderer.PickupRenderer
import dev.obscuria.loot_journal.fragmentum.api.common.color.ARGB
import dev.obscuria.loot_journal.fragmentum.api.common.color.argbOf
import dev.obscuria.loot_journal.client.renderer.GuiItemTint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.PlayerFaceExtractor
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import org.jetbrains.annotations.ApiStatus
import org.joml.Matrix3x2fStack

@ApiStatus.Internal
internal class GuiRenderer(
	val graphics: GuiGraphicsExtractor
) : PickupRenderer {

	override val pose: Matrix3x2fStack
		get() = graphics.pose()

	override var modulate: ARGB = argbOf(1f, 1f, 1f, 1f)

	override fun fill(x: Int, y: Int, w: Int, h: Int, color: ARGB) {
		graphics.fill(x, y, x + w, y + h, tinted(color))
	}

	override fun blit(tex: Identifier, x: Int, y: Int, u: Float, v: Float, w: Int, h: Int, wTex: Int, hTex: Int, pipeline: RenderPipeline) {
		graphics.blit(pipeline, tex, x, y, u, v, w, h, wTex, hTex, modulate.decimal())
	}

	override fun blit(tex: Identifier, x: Int, y: Int, w: Int, h: Int, u: Float, v: Float, wReg: Int, hReg: Int, wTex: Int, hTex: Int, pipeline: RenderPipeline) {
		graphics.blit(pipeline, tex, x, y, u, v, w, h, wReg, hReg, wTex, hTex, modulate.decimal())
	}

	override fun renderString(text: Component, x: Int, y: Int, color: Int, dropShadow: Boolean) {
		graphics.text(Minecraft.getInstance().font, text, x, y, tinted(argbOf(color or OPAQUE)), dropShadow)
	}

	override fun renderPlayerFace(player: AbstractClientPlayer, x: Int, y: Int, size: Int) {
		PlayerFaceExtractor.extractRenderState(graphics, player.skin, x, y, size, modulate.decimal())
	}

	override fun renderItem(stack: ItemStack, x: Int, y: Int) {
		val tint = modulate
		GuiItemTint.CURRENT[0] = argbOf(tint.alpha, tint.red * tint.alpha, tint.green * tint.alpha, tint.blue * tint.alpha).decimal()
		graphics.fakeItem(stack, x, y)
		GuiItemTint.CURRENT[0] = -1
	}

	private fun tinted(color: ARGB): Int = argbOf(
		color.alpha * modulate.alpha,
		color.red * modulate.red,
		color.green * modulate.green,
		color.blue * modulate.blue
	).decimal()

	private companion object {

		const val OPAQUE = 0xFF000000.toInt()
	}
}

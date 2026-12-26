package dev.obscuria.loot_journal.client.renderer

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import dev.obscuria.loot_journal.fragmentum.api.common.color.ARGB
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import org.joml.Matrix3x2fStack

interface PickupRenderer {

	val pose: Matrix3x2fStack
	var modulate: ARGB

	fun fill(x: Int, y: Int, w: Int, h: Int, color: ARGB)

	fun blit(tex: Identifier, x: Int, y: Int, u: Float, v: Float, w: Int, h: Int, wTex: Int, hTex: Int, pipeline: RenderPipeline = RenderPipelines.GUI_TEXTURED)

	fun blit(tex: Identifier, x: Int, y: Int, w: Int, h: Int, u: Float, v: Float, wReg: Int, hReg: Int, wTex: Int, hTex: Int, pipeline: RenderPipeline = RenderPipelines.GUI_TEXTURED)

	fun renderString(text: Component, x: Int, y: Int, color: Int = 0xFFFFFF, dropShadow: Boolean = false)

	fun renderPlayerFace(player: AbstractClientPlayer, x: Int, y: Int, size: Int)

	fun renderItem(stack: ItemStack, x: Int, y: Int)
}

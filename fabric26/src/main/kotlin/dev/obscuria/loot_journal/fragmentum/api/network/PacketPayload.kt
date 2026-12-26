package dev.obscuria.loot_journal.fragmentum.api.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.player.Player

interface PacketPayload : CustomPacketPayload {

	fun info(): Info<*>

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = info().type

	class Info<T : PacketPayload>(
		val payloadClass: Class<T>,
		val type: CustomPacketPayload.Type<T>,
		val codec: StreamCodec<in RegistryFriendlyByteBuf, T>,
		val handler: (Player, T) -> Unit
	)
}

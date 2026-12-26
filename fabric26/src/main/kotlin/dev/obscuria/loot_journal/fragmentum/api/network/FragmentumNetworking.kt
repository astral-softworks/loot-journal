package dev.obscuria.loot_journal.fragmentum.api.network

import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.level.ServerPlayer

object FragmentumNetworking {

	fun registrar(modId: String) = Registrar

	fun sendTo(player: ServerPlayer, payload: PacketPayload) {
		if (!ServerPlayNetworking.canSend(player, payload.type())) return
		ServerPlayNetworking.send(player, payload)
	}

	object Registrar {

		fun <T : PacketPayload> registerClientbound(info: PacketPayload.Info<T>) {
			PayloadTypeRegistry.clientboundPlay().register(info.type, info.codec)
			if (FabricLoader.getInstance().environmentType != EnvType.CLIENT) return
			ClientReceiver.register(info)
		}
	}

	private object ClientReceiver {

		fun <T : PacketPayload> register(info: PacketPayload.Info<T>) {
			ClientPlayNetworking.registerGlobalReceiver(info.type) { payload, context ->
				info.handler(context.player(), payload)
			}
		}
	}
}

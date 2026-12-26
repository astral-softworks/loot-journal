package dev.obscuria.loot_journal.platform.fabric;

import dev.obscuria.loot_journal.LootJournal;
import dev.obscuria.loot_journal.LootJournalClient;
import dev.obscuria.loot_journal.client.renderer.PickupOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

public final class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		LootJournalClient.INSTANCE.onInitializeClient();
		HudElementRegistry.addLast(LootJournal.INSTANCE.id("pickups"), (graphics, delta) -> PickupOverlay.INSTANCE.render(graphics));
	}
}

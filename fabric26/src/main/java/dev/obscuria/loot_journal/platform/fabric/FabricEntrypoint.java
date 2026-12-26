package dev.obscuria.loot_journal.platform.fabric;

import dev.obscuria.loot_journal.LootJournal;
import net.fabricmc.api.ModInitializer;

public final class FabricEntrypoint implements ModInitializer {

	@Override
	public void onInitialize() {
		LootJournal.INSTANCE.onInitialize();
	}
}

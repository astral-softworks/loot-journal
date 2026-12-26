package dev.obscuria.loot_journal.platform.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.obscuria.loot_journal.client.gui.ConfigScreen;

public final class FabricModMenuEntrypoint implements ModMenuApi {

	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return ConfigScreen.INSTANCE::create;
	}
}

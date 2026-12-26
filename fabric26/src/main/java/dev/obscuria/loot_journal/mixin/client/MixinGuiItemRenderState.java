package dev.obscuria.loot_journal.mixin.client;

import dev.obscuria.loot_journal.client.renderer.GuiItemTint;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiItemRenderState.class)
public abstract class MixinGuiItemRenderState implements GuiItemTint {

	private final @Unique int loot_journal$tint = CURRENT[0];

	@Override
	public int loot_journal$getTint() {
		return loot_journal$tint;
	}
}

package dev.obscuria.loot_journal.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.obscuria.loot_journal.client.renderer.GuiItemTint;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public abstract class MixinGuiRenderer {

	@ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "CONSTANT", args = "intValue=-1"))
	private int submitBlitFromItemAtlas$applyTint(int color, @Local(argsOnly = true) GuiItemRenderState item) {
		return ((GuiItemTint) (Object) item).loot_journal$getTint();
	}
}

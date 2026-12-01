package xpncvr.fov360.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xpncvr.fov360.Fov360Renderer;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
	@ModifyArg(
		method = "applyScissor",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"),
		index = 0)
	private int panini$scissorRightShift(int x) {
		if (Fov360Renderer.splitGuiOnRight()) {
			return x + Minecraft.getInstance().getWindow().getWidth() / 2;
		}
		return x;
	}
}

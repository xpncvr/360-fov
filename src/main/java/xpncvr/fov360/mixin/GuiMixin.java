package xpncvr.fov360.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xpncvr.fov360.Fov360Renderer;

@Mixin(Gui.class)
public abstract class GuiMixin {
	@Redirect(
		method = "renderChat",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MouseHandler;xpos()D"))
	private double panini$splitChatMouseX(MouseHandler mouseHandler) {
		return Fov360Renderer.splitMouseX(mouseHandler.xpos());
	}
}

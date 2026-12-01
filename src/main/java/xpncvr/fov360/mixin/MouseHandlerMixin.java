package xpncvr.fov360.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.MouseHandler;
import org.lwjgl.glfw.GLFW;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xpncvr.fov360.Fov360Renderer;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	private double xpos;

	@Redirect(
		method = {"onPress", "onScroll", "handleAccumulatedMovement"},
		at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/MouseHandler;xpos:D"))
	private double panini$splitScaledX(MouseHandler self) {
		return Fov360Renderer.splitMouseX(this.xpos);
	}

	@Redirect(
		method = "releaseMouse",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/platform/InputConstants;grabOrReleaseMouse(JIDD)V"))
	private void panini$centerCursorOnForwardHalf(long window, int mode, double x, double y) {
		if (Fov360Renderer.splitGuiActive()) {
			double forwardCenterX = Fov360Renderer.splitForwardCenterX();
			this.xpos = forwardCenterX;
			InputConstants.grabOrReleaseMouse(window, mode, forwardCenterX, y);
			GLFW.glfwSetCursorPos(window, forwardCenterX, y);
		} else {
			InputConstants.grabOrReleaseMouse(window, mode, x, y);
		}
	}
}

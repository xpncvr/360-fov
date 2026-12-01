package xpncvr.fov360.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererInvoker {
	@Invoker("getFov")
	double panini$getFov(Camera camera, float partialTicks, boolean useFovSetting);

	@Invoker("renderItemInHand")
	void panini$renderItemInHand(Camera camera, float partialTicks, Matrix4f view);

	@Accessor("renderHand")
	boolean panini$getRenderHand();
}

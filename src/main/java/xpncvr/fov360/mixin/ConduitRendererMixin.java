package xpncvr.fov360.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xpncvr.fov360.Fov360Renderer;

@Mixin(ConduitRenderer.class)
public abstract class ConduitRendererMixin {
	@Redirect(
		method = "render(Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getYRot()F"))
	private float panini$eyeYawTowardEye(Camera camera, ConduitBlockEntity conduit, float partialTicks,
			PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
		return Fov360Renderer.billboardYaw(poseStack, camera.getYRot());
	}

	@Redirect(
		method = "render(Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getXRot()F"))
	private float panini$eyePitchTowardEye(Camera camera, ConduitBlockEntity conduit, float partialTicks,
			PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
		return Fov360Renderer.billboardPitch(poseStack, camera.getXRot());
	}
}

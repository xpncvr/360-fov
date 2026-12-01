package xpncvr.fov360.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xpncvr.fov360.Fov360Renderer;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	@Unique
	private static final float PANINI_MAX_VANILLA_FOV = 150.0F;

	@Shadow
	private Frustum cullingFrustum;

	@Unique
	private final Matrix4f panini$cloudViewRotation = new Matrix4f();

	@Inject(method = "prepareCullFrustum", at = @At("HEAD"), cancellable = true)
	private void panini$cullFrustum(Vec3 position, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		Matrix4f cull;
		if (Fov360Renderer.capturing) {
			cull = Fov360Renderer.captureCullProjection(client.gameRenderer.getDepthFar());
		} else if (client.options.fov().get() > PANINI_MAX_VANILLA_FOV) {
			cull = new Matrix4f().perspective(
				PANINI_MAX_VANILLA_FOV * (float) (Math.PI / 180.0),
				(float) client.getWindow().getWidth() / client.getWindow().getHeight(),
				0.05F,
				client.gameRenderer.getDepthFar());
		} else {
			return;
		}
		this.cullingFrustum = new Frustum(view, cull);
		this.cullingFrustum.prepare(position.x(), position.y(), position.z());
		ci.cancel();
	}

	@Redirect(
		method = "renderClouds",
		at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Matrix4f;)V"))
	private void panini$worldAlignedCloudFog(PoseStack poseStack, Matrix4f viewRotation) {
		if (Fov360Renderer.capturing) {
			this.panini$cloudViewRotation.set(viewRotation);
		} else {
			poseStack.mulPose(viewRotation);
		}
	}

	@ModifyArg(
		method = "renderClouds",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"),
		index = 1)
	private Matrix4f panini$cloudProjectionWithView(Matrix4f projection) {
		if (Fov360Renderer.capturing) {
			return new Matrix4f(projection).mul(this.panini$cloudViewRotation);
		}
		return projection;
	}
}

package xpncvr.fov360.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xpncvr.fov360.Fov360Renderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Shadow
	public abstract float getDepthFar();

	@Shadow
	public abstract boolean isPanoramicMode();

	@Inject(method = "renderLevel", at = @At("HEAD"), cancellable = true)
	private void panini$driveLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
		if (Fov360Renderer.capturing || this.isPanoramicMode()) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		if (!Fov360Renderer.willCapture(client)) {
			return;
		}
		if (Fov360Renderer.INSTANCE.runFrame((GameRenderer) (Object) this, deltaTracker)) {
			ci.cancel();
		}
	}

	@Inject(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V",
			shift = At.Shift.AFTER))
	private void panini$rearOverlay(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
		if (!Fov360Renderer.capturing && !this.isPanoramicMode()) {
			Fov360Renderer.INSTANCE.renderRearOverlayAfterOutlines((GameRenderer) (Object) this, deltaTracker);
		}
	}

	@ModifyExpressionValue(
		method = "renderLevel",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
	private float panini$noNauseaWarpDuringCapture(float intensity) {
		return Fov360Renderer.capturing ? 0.0F : intensity;
	}

	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void panini$cancelHandDuringCapture(Camera camera, float partialTicks, Matrix4f view, CallbackInfo ci) {
		if (Fov360Renderer.capturing) {
			ci.cancel();
		}
	}

	@WrapWithCondition(
		method = "renderItemInHand",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V"))
	private boolean panini$suppressHandInSplit(ItemInHandRenderer renderer, float partialTicks, PoseStack poseStack,
			MultiBufferSource.BufferSource buffers, LocalPlayer player, int light) {
		return !Fov360Renderer.suppressHand;
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void panini$cancelBob(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
		if (Fov360Renderer.capturing) {
			ci.cancel();
		}
	}

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void panini$cancelTilt(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
		if (Fov360Renderer.capturing) {
			ci.cancel();
		}
	}

	@Inject(method = "getProjectionMatrix", at = @At("HEAD"), cancellable = true)
	private void panini$captureProjection(double fov, CallbackInfoReturnable<Matrix4f> cir) {
		if (Fov360Renderer.capturing) {
			cir.setReturnValue(Fov360Renderer.captureProjection(this.getDepthFar()));
		}
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void panini$matchRectilinearFov(Camera camera, float partialTicks, boolean useFovSetting,
			CallbackInfoReturnable<Double> cir) {
		if (!useFovSetting || this.isPanoramicMode() || Fov360Renderer.capturing) {
			return;
		}
		float scale = Fov360Renderer.vanillaFovScale(Minecraft.getInstance());
		if (scale != 1.0F) {
			cir.setReturnValue(cir.getReturnValueD() * scale);
		}
	}

	@ModifyArg(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexSorting;)V"),
		index = 0)
	private Matrix4f panini$rightHalfProjection(Matrix4f original) {
		if (Fov360Renderer.splitGuiOnRight()) {
			Matrix4f shifted = Fov360Renderer.rightHalfGuiProjection(Minecraft.getInstance().getWindow());
			if (shifted != null) {
				return shifted;
			}
		}
		return original;
	}

	@Redirect(
		method = "render",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MouseHandler;xpos()D", ordinal = 0))
	private double panini$splitMouseX(MouseHandler mouseHandler) {
		return Fov360Renderer.splitMouseX(mouseHandler.xpos());
	}
}

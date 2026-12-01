package xpncvr.fov360;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.PostChain;
import xpncvr.fov360.mixin.LevelRendererAccessor;

final class Fov360Capture {
	private final LevelRendererAccessor levelRenderer;
	private final PostChain transparencyChain;
	private final RenderTarget translucentTarget;
	private final RenderTarget itemEntityTarget;
	private final RenderTarget particlesTarget;
	private final RenderTarget weatherTarget;
	private final RenderTarget cloudsTarget;

	private Fov360Capture(LevelRendererAccessor levelRenderer) {
		this.levelRenderer = levelRenderer;
		this.transparencyChain = levelRenderer.panini$getTransparencyChain();
		this.translucentTarget = levelRenderer.panini$getTranslucentTarget();
		this.itemEntityTarget = levelRenderer.panini$getItemEntityTarget();
		this.particlesTarget = levelRenderer.panini$getParticlesTarget();
		this.weatherTarget = levelRenderer.panini$getWeatherTarget();
		this.cloudsTarget = levelRenderer.panini$getCloudsTarget();
	}

	static Fov360Capture begin(LevelRendererAccessor levelRenderer) {
		Fov360Capture capture = new Fov360Capture(levelRenderer);
		levelRenderer.panini$setTransparencyChain(null);
		levelRenderer.panini$setTranslucentTarget(null);
		levelRenderer.panini$setItemEntityTarget(null);
		levelRenderer.panini$setParticlesTarget(null);
		levelRenderer.panini$setWeatherTarget(null);
		levelRenderer.panini$setCloudsTarget(null);
		return capture;
	}

	void end() {
		levelRenderer.panini$setTransparencyChain(transparencyChain);
		levelRenderer.panini$setTranslucentTarget(translucentTarget);
		levelRenderer.panini$setItemEntityTarget(itemEntityTarget);
		levelRenderer.panini$setParticlesTarget(particlesTarget);
		levelRenderer.panini$setWeatherTarget(weatherTarget);
		levelRenderer.panini$setCloudsTarget(cloudsTarget);
		levelRenderer.panini$setPrevCamRotX(Double.NaN);
	}
}

package xpncvr.fov360.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
	@Accessor("entityTarget")
	RenderTarget panini$getEntityTarget();

	@Accessor("entityTarget")
	void panini$setEntityTarget(RenderTarget target);

	@Accessor("entityEffect")
	PostChain panini$getEntityEffect();

	@Accessor("entityEffect")
	void panini$setEntityEffect(PostChain chain);

	@Accessor("transparencyChain")
	PostChain panini$getTransparencyChain();

	@Accessor("transparencyChain")
	void panini$setTransparencyChain(PostChain chain);

	@Accessor("translucentTarget")
	RenderTarget panini$getTranslucentTarget();

	@Accessor("translucentTarget")
	void panini$setTranslucentTarget(RenderTarget target);

	@Accessor("itemEntityTarget")
	RenderTarget panini$getItemEntityTarget();

	@Accessor("itemEntityTarget")
	void panini$setItemEntityTarget(RenderTarget target);

	@Accessor("particlesTarget")
	RenderTarget panini$getParticlesTarget();

	@Accessor("particlesTarget")
	void panini$setParticlesTarget(RenderTarget target);

	@Accessor("weatherTarget")
	RenderTarget panini$getWeatherTarget();

	@Accessor("weatherTarget")
	void panini$setWeatherTarget(RenderTarget target);

	@Accessor("cloudsTarget")
	RenderTarget panini$getCloudsTarget();

	@Accessor("cloudsTarget")
	void panini$setCloudsTarget(RenderTarget target);

	@Accessor("prevCamRotX")
	void panini$setPrevCamRotX(double value);
}

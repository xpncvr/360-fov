package xpncvr.fov360.mixin;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ScreenEffectRenderer.class)
public interface ScreenEffectRendererInvoker {
	@Invoker("getViewBlockingState")
	static BlockState panini$getViewBlockingState(Player player) {
		throw new AssertionError();
	}
}

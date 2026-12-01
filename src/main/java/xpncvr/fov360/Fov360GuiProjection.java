package xpncvr.fov360;

import com.mojang.blaze3d.platform.Window;
import org.joml.Matrix4f;

public final class Fov360GuiProjection {
	private final Matrix4f matrix = new Matrix4f();
	private float width = Float.NaN;
	private float height = Float.NaN;

	Matrix4f matrix(Window window) {
		float w = (float) (window.getWidth() / window.getGuiScale());
		float h = (float) (window.getHeight() / window.getGuiScale());
		if (w != width || h != height) {
			matrix.setOrtho(0.0F, w, h, 0.0F, 1000.0F, 21000.0F)
				.translate(w / 2.0F, 0.0F, 0.0F);
			width = w;
			height = h;
		}
		return new Matrix4f(matrix);
	}
}

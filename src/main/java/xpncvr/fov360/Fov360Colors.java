package xpncvr.fov360;

final class Fov360Colors {
	private Fov360Colors() {
	}

	static int srgbLerp(float t, int from, int to) {
		int a = Math.round(lerp(t, from >>> 24, to >>> 24));
		int r = channel(t, from >> 16, to >> 16);
		int g = channel(t, from >> 8, to >> 8);
		int b = channel(t, from, to);
		return a << 24 | r << 16 | g << 8 | b;
	}

	private static int channel(float t, int from, int to) {
		double linear = lerp(t, (float) toLinear(from & 0xFF), (float) toLinear(to & 0xFF));
		return (int) Math.round(Math.max(0.0, Math.min(1.0, toSrgb(linear))) * 255.0);
	}

	private static float lerp(float t, float a, float b) {
		return a + (b - a) * t;
	}

	private static double toLinear(int value) {
		double c = value / 255.0;
		return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
	}

	private static double toSrgb(double linear) {
		return linear <= 0.0031308 ? linear * 12.92 : 1.055 * Math.pow(linear, 1.0 / 2.4) - 0.055;
	}
}

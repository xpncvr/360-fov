#version 150

uniform sampler2D RearSampler;

layout(std140) uniform RearOverlayConfig {
    vec4 Rect;
    vec4 Params;
    vec4 BorderColor;
};

in vec2 localPixel;
out vec4 fragColor;

void main(void) {
  vec2 size = Rect.zw - Rect.xy;
  float border = Params.y;
  if (border > 0.0 && (any(lessThan(localPixel, vec2(border))) || any(greaterThanEqual(localPixel, size - border)))) {
    fragColor = BorderColor;
    return;
  }
  vec2 uv = localPixel / size;
  if (Params.x > 0.5) {
    uv.x = 1.0 - uv.x;
  }
  fragColor = vec4(texture(RearSampler, uv).rgb, 1.0);
}

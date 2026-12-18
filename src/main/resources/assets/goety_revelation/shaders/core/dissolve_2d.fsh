#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform vec4 ColorModulator;
uniform vec2 ScreenSize;
uniform float Dissolve;

in vec2 texCoord0;
in vec3 pos;

out vec4 fragColor;

float smokeNoise(vec2 uv, float progress) {
    float phase = progress * 1.75;
    vec2 drift = vec2(
        sin((uv.y + progress) * 9.0 + phase * 1.7),
        cos((uv.x - progress) * 7.0 + phase * 1.3)
    ) * (0.004 + progress * 0.014);

    vec2 risingUV = uv + drift;
    risingUV.y -= progress * (0.08 + progress * 0.18);
    risingUV.x += sin(risingUV.y * 14.0 + phase) * (0.003 + progress * 0.009);

    float baseNoise = texture(Sampler1, risingUV).r;
    float detailNoise = texture(Sampler1, risingUV * 1.85 + vec2(phase * 0.07, -phase * 0.11)).r;
    return mix(baseNoise, detailNoise, 0.35 + progress * 0.25);
}

void main() {
    float progress = clamp(Dissolve, 0.0, 1.0);
    float noise = smokeNoise(texCoord0, progress);
    float edgeBreakup = sin((texCoord0.y + progress * 0.08) * 35.0 + noise * 8.0) * 0.007 * progress;

    if (progress > 0.001 && noise + edgeBreakup < progress) {
        discard;
    }

    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1)
        discard;
    fragColor = color * ColorModulator;
}

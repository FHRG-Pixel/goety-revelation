#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float Dissolve;
uniform float _ProgramTime;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

const float EDGE_WARP_WIDTH = 0.075;
const float EDGE_WARP_STRENGTH = 0.0025;
const float EDGE_WARP_GRADIENT_RADIUS = 0.006;
const float NOISE_TIME_PHASE_SPEED = 2.35;
const float NOISE_TIME_SCROLL_SPEED = -0.62;
const float NOISE_TIME_WAVE_SPEED = 9.4;
const float NOISE_FINE_DETAIL_SCALE = 3.2;

float smokeNoise(vec2 uv, float progress, float time) {
    float phase = progress * 1.75 + time * NOISE_TIME_PHASE_SPEED;
    vec2 drift = vec2(
        sin((uv.y + progress) * 9.0 + phase * 1.7),
        cos((uv.x - progress) * 7.0 + phase * 1.3)
    ) * (0.008 + progress * 0.022);

    vec2 animatedUV = uv + drift;
    animatedUV.x += sin(animatedUV.y * 28.0 + time * NOISE_TIME_WAVE_SPEED) * (0.018 + progress * 0.026);
    animatedUV.y += time * NOISE_TIME_SCROLL_SPEED + progress * (0.08 + progress * 0.18);

    float baseNoise = texture(Sampler1, animatedUV).r;
    float detailNoise = texture(Sampler1, animatedUV * 1.85 + vec2(phase * 0.12, -phase * 0.18)).r;
    float fineNoise = texture(Sampler1, animatedUV * NOISE_FINE_DETAIL_SCALE + vec2(-phase * 0.20, phase * 0.15)).r;
    float refinedNoise = mix(detailNoise, fineNoise, 0.28 + progress * 0.15);
    return mix(baseNoise, refinedNoise, 0.42 + progress * 0.28);
}

float dissolveEdgeBreakup(vec2 uv, float progress, float noise, float time) {
    return sin((uv.y + progress * 0.08 + time * 0.05) * 35.0 + noise * 8.0) * 0.007 * progress;
}

float dissolveField(vec2 uv, float progress, float time) {
    float noise = smokeNoise(uv, progress, time);
    return noise + dissolveEdgeBreakup(uv, progress, noise, time);
}

vec2 dissolveFieldGradient(vec2 uv, float progress, float time) {
    vec2 sampleOffset = vec2(EDGE_WARP_GRADIENT_RADIUS, 0.0);
    return vec2(
        dissolveField(uv + sampleOffset.xy, progress, time) - dissolveField(uv - sampleOffset.xy, progress, time),
        dissolveField(uv + sampleOffset.yx, progress, time) - dissolveField(uv - sampleOffset.yx, progress, time)
    );
}

vec2 edgeWarpUV(vec2 uv, float progress, float field, float time) {
    if (progress <= 0.001) {
        return uv;
    }

    float edgeMask = 1.0 - smoothstep(0.0, EDGE_WARP_WIDTH, abs(field - progress));
    if (edgeMask <= 0.0) {
        return uv;
    }

    vec2 gradient = dissolveFieldGradient(uv, progress, time);
    float gradientLength = length(gradient);
    if (gradientLength <= 0.00001) {
        return uv;
    }

    float progressMask = smoothstep(0.001, 0.08, progress);
    vec2 edgeOffset = gradient / gradientLength * edgeMask * EDGE_WARP_STRENGTH * progressMask;
    return uv - edgeOffset;
}

void main() {
    float progress = clamp(Dissolve, 0.0, 1.0);
    float field = dissolveField(texCoord0, progress, _ProgramTime);

    if (progress > 0.001 && field < progress) {
        discard;
    }

    vec2 warpedUV = edgeWarpUV(texCoord0, progress, field, _ProgramTime);
    vec4 color = texture(Sampler0, warpedUV) * vertexColor * ColorModulator;
    if (color.a < 0.1) {
        discard;
    }

    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}

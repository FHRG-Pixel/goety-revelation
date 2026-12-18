#version 150

uniform float Progress;
uniform float Seed;

in vec4 vertexColor;
in vec3 eyePosition;
in vec3 eyeNormal;
in vec3 localNoisePosition;
in float capFace;

out vec4 fragColor;

float hash3(vec3 position) {
    position = fract(position * 0.1031);
    position += dot(position, position.yzx + 33.33);
    return fract((position.x + position.y) * position.z);
}

float valueNoise(vec3 position) {
    vec3 cell = floor(position);
    vec3 fraction = fract(position);
    vec3 weight = fraction * fraction * (3.0 - 2.0 * fraction);

    float lower = mix(
        mix(hash3(cell), hash3(cell + vec3(1.0, 0.0, 0.0)), weight.x),
        mix(hash3(cell + vec3(0.0, 1.0, 0.0)), hash3(cell + vec3(1.0, 1.0, 0.0)), weight.x),
        weight.y
    );
    float upper = mix(
        mix(hash3(cell + vec3(0.0, 0.0, 1.0)), hash3(cell + vec3(1.0, 0.0, 1.0)), weight.x),
        mix(hash3(cell + vec3(0.0, 1.0, 1.0)), hash3(cell + vec3(1.0, 1.0, 1.0)), weight.x),
        weight.y
    );
    return mix(lower, upper, weight.z);
}

void main() {
    float progress = clamp(Progress, 0.0, 1.0);
    float decay = smoothstep(0.2, 1.0, progress);
    vec3 seedOffset = fract(vec3(Seed) * vec3(0.1031, 0.11369, 0.13787)) * 127.0;
    vec3 noisePosition = localNoisePosition * vec3(2.3, 1.7, 2.3) + seedOffset;
    noisePosition.y -= progress * 3.0;
    float noise = (2.0 * valueNoise(noisePosition) + valueNoise(noisePosition * 2.0 + vec3(19.1, 7.7, 31.3))) / 3.0;

    vec3 normal = eyeNormal * inversesqrt(max(dot(eyeNormal, eyeNormal), 0.000001));
    vec3 viewDirection = -eyePosition * inversesqrt(max(dot(eyePosition, eyePosition), 0.000001));
    float facing = abs(dot(normal, viewDirection));
    float sideWidth = mix(0.26, 0.44, noise);
    float sideAA = max(fwidth(facing), 0.001);
    float sideRim = 1.0 - smoothstep(sideWidth - sideAA, sideWidth + sideAA, facing);
    float capDistance = 1.0 - length(localNoisePosition.xz);
    float capWidth = mix(0.045, 0.10, noise);
    float capAA = max(fwidth(capDistance), 0.001);
    float capRim = 1.0 - smoothstep(capWidth - capAA, capWidth + capAA, capDistance);
    float rim = mix(sideRim, capRim, clamp(capFace, 0.0, 1.0));

    float field = noise - mix(-0.12, 1.12, decay) - 0.08 * rim;
    float erosionAA = max(fwidth(noise), 0.012);
    float breakup = smoothstep(0.0, 0.16, decay);
    float coverage = mix(1.0, smoothstep(-erosionAA, erosionAA, field), breakup);
    float erosionRim = (1.0 - smoothstep(erosionAA, erosionAA + 0.065, field)) * breakup;
    float edge = max(rim * mix(0.55, 1.0, smoothstep(0.18, 0.7, noise)), erosionRim * 0.9);
    vec3 coreColor = vec3(0.006, 0.0008, 0.0012);
    vec3 rimColor = mix(vec3(0.68, 0.008, 0.025), vec3(1.0, 0.04, 0.09), noise);
    vec3 beamColor = mix(coreColor, rimColor, edge);
    float alpha = coverage * (1.0 - decay) * vertexColor.a;

    fragColor = vec4(beamColor * vertexColor.rgb, alpha);
}

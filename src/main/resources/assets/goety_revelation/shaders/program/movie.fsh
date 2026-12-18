#version 150
#define FROSTYNESS 0.5
#define RANDNERF 2.5
#define SPHERE_EXIT_FADE_START 0.25
#define SPHERE_EXIT_FADE_END -0.5
#define EXIT_MELT_STRENGTH 0.35

uniform sampler2D LichenSampler;
uniform sampler2D FadeSampler;
uniform sampler2D DiffuseSampler;
uniform float Percent;
uniform float SeriousTotalTime;
uniform vec3 SphereCenterView;
uniform vec2 RayScale;
uniform vec3 SphereMetrics;
uniform vec2 OutSize;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

float rand(vec2 uv) {
    #ifdef RANDNERF
    uv = floor(uv*pow(10.0, RANDNERF))/pow(10.0, RANDNERF);
    #endif

    float a = dot(uv, vec2(92., 80.));
    float b = dot(uv, vec2(41., 62.));

    float x = sin(a) + cos(b) * 51.;
    return fract(x);
}

float sphereCoverage(float radius, out float forwardExitFade) {
    forwardExitFade = 1.0;
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 ray = normalize(vec3(ndc.x / RayScale.x, ndc.y / RayScale.y, -1.0));
    float projection = dot(ray, SphereCenterView);
    float discriminant = projection * projection - (SphereMetrics.x - radius * radius);
    if (discriminant < 0.0) {
        if (projection <= 0.0) {
            forwardExitFade = 0.0;
            return SPHERE_EXIT_FADE_END;
        }
        return clamp(-sqrt(-discriminant) / radius, SPHERE_EXIT_FADE_END, 0.0);
    }
    float root = sqrt(discriminant);
    float exitDistance = projection + root;
    if (exitDistance <= 0.0) {
        forwardExitFade = 0.0;
        return SPHERE_EXIT_FADE_END;
    }
    forwardExitFade = smoothstep(0.0, SPHERE_EXIT_FADE_START, exitDistance / radius);
    return clamp(min(root / radius, exitDistance / radius), SPHERE_EXIT_FADE_END, 1.0);
}

vec4 theEndSphere() {
    vec2 uv = texCoord;
    float radius = SphereMetrics.y;
    vec4 regular = texture(DiffuseSampler, uv);
    if (radius <= 0.00001 || RayScale.x == 0.0 || RayScale.y == 0.0) {
        return regular;
    }

    if (SphereCenterView.z - radius >= 0.0) {
        return regular;
    }

    float forwardExitFade;
    float coverage = sphereCoverage(radius, forwardExitFade);
    if (coverage <= SPHERE_EXIT_FADE_END || forwardExitFade <= 0.0) {
        return regular;
    }
    float innerCoverage = max(coverage, 0.0);
    float exitFade = smoothstep(SPHERE_EXIT_FADE_END, SPHERE_EXIT_FADE_START, coverage) * forwardExitFade;
    float meltStrength = SphereMetrics.z;
    float exitMeltLayer = EXIT_MELT_STRENGTH * smoothstep(SPHERE_EXIT_FADE_END, 0.0, coverage) * (1.0 - smoothstep(0.0, SPHERE_EXIT_FADE_START, coverage)) * forwardExitFade;
    float frozenWeight = (1.0 - meltStrength) * exitFade;
    float meltLayer = 0.0;
    if (innerCoverage > 0.0 && meltStrength > 0.0) {
        float icespread = texture(FadeSampler, uv + vec2(SeriousTotalTime * 0.3 + cos((uv.x+SeriousTotalTime) * 3.) * 0.01)).r;
        float edgeRamp = smoothstep(0.0, 0.12, innerCoverage);
        float freezeProgress = 1.0 - smoothstep(icespread * 0.8, 1.0, 1.0 - innerCoverage * 0.6);
        frozenWeight = mix(edgeRamp * freezeProgress, 1.0, 1.0 - meltStrength) * exitFade;
        float meltProfile = 4.0 * freezeProgress * (1.0 - freezeProgress);
        meltLayer = edgeRamp * (meltProfile * meltProfile * meltProfile) * meltStrength * exitFade;
    }

    vec4 frozen = regular * vec4(0.8, 0.8, 1.1, 1.0);
    vec4 baseEffect = mix(regular, frozen, frozenWeight);
    if (meltLayer <= 0.0 && exitMeltLayer <= 0.0) {
        return baseEffect;
    }

    vec4 frost = texture(LichenSampler, uv + vec2(sin(SeriousTotalTime * 3.) * 0.01, SeriousTotalTime * 0.5));
    vec2 rnd = vec2(rand(uv+frost.r*0.05), rand(uv+frost.b*0.05));
    rnd *= frost.rg * max(meltLayer, exitMeltLayer) * FROSTYNESS;

    vec4 distorted = texture(DiffuseSampler, uv + rnd);
    vec4 iceMelt = distorted * vec4(0.8, 0.8, 1.1, 1.0);
    vec4 sphereEffect = mix(baseEffect, iceMelt, meltLayer);
    return mix(sphereEffect, distorted, exitMeltLayer);
}

void main()
{
    if (Percent > 0.001) {
        if (texCoord.y > 1.0-0.15*Percent || texCoord.y < 0.15*Percent) {
            fragColor = vec4(0.0);
            return;
        }
    }
    fragColor = theEndSphere();
}

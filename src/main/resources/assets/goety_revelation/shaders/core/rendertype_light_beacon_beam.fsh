#version 150

uniform sampler2D Sampler0;

uniform float _ProgramTime;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor;

    float edge = clamp(1.0 - abs(texCoord0.x - 0.5) * 2.0, 0.0, 1.0);
    float softHalo = smoothstep(0.0, 0.78, edge);
    float innerCore = smoothstep(0.34, 1.0, edge);
    float rimGlow = smoothstep(0.02, 0.42, edge) * (1.0 - smoothstep(0.48, 0.96, edge));
    float verticalFade = 1.0 - smoothstep(0.88, 1.18, texCoord0.y);

    float shimmerWave = sin(texCoord0.y * 42.0 - _ProgramTime * 5.6);
    shimmerWave *= sin(texCoord0.y * 17.0 + texCoord0.x * 9.0 + _ProgramTime * 2.2);
    float shimmer = pow(max(shimmerWave, 0.0), 4.0);

    float glintBand = sin((texCoord0.y + texCoord0.x * 0.45) * 84.0 - _ProgramTime * 8.5);
    float glint = pow(max(glintBand, 0.0), 18.0) * innerCore;

    float intensity = (0.24 + softHalo * 0.92 + innerCore * 1.68 + rimGlow * 0.55 + shimmer * 0.42 + glint * 0.65) * verticalFade;
    // 拖尾按顶点色金色着色：强度封顶 1.0，避免叠加后整条光带被裁剪成纯白，丢失金色调
    intensity = min(intensity, 1.0);
    float alpha = clamp((softHalo * 0.48 + innerCore * 0.78 + rimGlow * 0.32 + shimmer * 0.18 + glint * 0.34) * verticalFade, 0.0, 1.0);

    vec4 beamColor = color;
    beamColor.rgb *= intensity;
    beamColor.a *= alpha;

    fragColor = beamColor;
}

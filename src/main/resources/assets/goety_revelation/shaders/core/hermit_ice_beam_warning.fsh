#version 150
uniform vec4 ColorModulator;
in vec4 vertexColor;
in vec2 beamUV;
out vec4 fragColor;
void main() {
    vec4 color = vertexColor * ColorModulator;
    float u = clamp(beamUV.x, 0.0, 1.0);
    if (beamUV.y > 1.5) {
        color.a *= 1.0 - smoothstep(0.0, 1.0, u);
    } else if (beamUV.y > 0.5) {
        color.a *= mix(0.20, 0.85, smoothstep(0.0, 0.40, u))
                * (1.0 - smoothstep(0.65, 1.0, u));
    }
    fragColor = color;
    if (fragColor.a <= 0.001) discard;
}

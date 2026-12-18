#version 150
uniform vec4 ColorModulator;
uniform sampler2D Sampler0;
in vec4 vertexColor;
in vec2 beamUV;
out vec4 fragColor;
void main() {
    fragColor = texture(Sampler0, beamUV) * vertexColor * ColorModulator;
    if (fragColor.a <= 0.001) discard;
}

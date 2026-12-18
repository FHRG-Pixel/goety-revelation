#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float HitProgress;
uniform float FillPixels;
in vec2 barPixel;
out vec4 fragColor;

float hash(float p) {
    return fract(sin(p * 127.1 + 311.7) * 43758.5453);
}

// Premultiplied alpha composition, converted back only after sorting.
vec4 over(vec4 front, vec4 back) {
    return vec4(front.rgb * front.a, front.a) + back * (1.0 - front.a);
}

vec4 atlas(vec2 pixel) {
    // Port: the ice hermit atlas is 210x96, not 256x256 (see IceHermitHud).
    return texture(Sampler0, (floor(pixel) + 0.5) / vec2(210.0, 96.0));
}

vec4 sampleBar(vec2 pixel) {
    vec2 p = floor(pixel);
    if (p.x < 0.0 || p.x >= 190.0 || p.y < 0.0 || p.y >= 9.0) return vec4(0.0);
    vec4 result = over(atlas(p + vec2(15.0, 62.0)), vec4(0.0));
    if (p.x < FillPixels)
        result = over(atlas(p + vec2(15.0, 49.0)), result);
    return result;
}

void main() {
    float t = clamp(HitProgress, 0.0, 1.0);
    float envelope = 1.0 - sin(t * 1.57079632679);
    if (envelope <= 0.001) discard;
    float row = floor(barPixel.y / 2.0);
    float phase = floor(t * 4.0);
    float seed = row * 19.0 + phase * 43.0;
    if (hash(seed) < 0.28) discard;
    float direction = hash(row + 7.0) < 0.5 ? -1.0 : 1.0;
    float shift = floor((5.0 + hash(seed + 1.0) * 18.0) * envelope) * direction;
    float movedX = floor(barPixel.x - shift);
    if (movedX < 0.0 || movedX >= 190.0) discard;
    float span = floor(mix(8.0, 32.0, envelope));
    float start = floor(movedX / span) * span;
    // Sort a fixed eight-sample horizontal window by visible luminance. Stretch
    // those ranked pixels over a larger span, producing short pixel-sorting streaks.
    vec4 samples[8];
    float luminance[8];
    for (int i = 0; i < 8; ++i) {
        samples[i] = sampleBar(vec2(start + float(i), barPixel.y));
        luminance[i] = dot(samples[i].rgb, vec3(0.2126, 0.7152, 0.0722));
    }
    for (int i = 1; i < 8; ++i) {
        for (int j = 0; j < 7; ++j) {
            int index = 7 - j;
            if (index >= i && luminance[index - 1] > luminance[index]) {
                float rank = luminance[index - 1];
                luminance[index - 1] = luminance[index];
                luminance[index] = rank;
                vec4 value = samples[index - 1];
                samples[index - 1] = samples[index];
                samples[index] = value;
            }
        }
    }
    int rank = int(clamp(floor((movedX - start) / span * 8.0), 0.0, 7.0));
    if (direction < 0.0) rank = 7 - rank;
    vec4 sorted = samples[rank];
    if (sorted.a <= 0.001) discard;
    vec3 rgb = sorted.rgb / sorted.a;
    rgb = mix(rgb, vec3(0.72, 0.95, 1.0), 0.18 * envelope);
    fragColor = vec4(rgb, sorted.a * envelope * 0.8) * ColorModulator;
}

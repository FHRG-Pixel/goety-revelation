#version 150

in vec3 Position;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
// 光束自身的世界变换（平移 + 把本地 +Y 旋到朝向）；位置在着色器里按本地坐标缩放，
// 因此顶点属性必须保持本地坐标，不能再让 PoseStack 把变换烘焙进去。
uniform mat4 BeamMat;
uniform float BeamLength;
uniform float Progress;

out vec4 vertexColor;
out vec3 eyePosition;
out vec3 eyeNormal;
out vec3 localNoisePosition;
out float capFace;

void main() {
    float progress = clamp(Progress, 0.0, 1.0);
    float radius = 0.15 * (1.0 - smoothstep(0.2, 1.0, progress));
    float beamLength = max(BeamLength, 0.0);
    vec3 scaledPosition = vec3(Position.x * radius, Position.y * beamLength, Position.z * radius);
    vec4 eye = ModelViewMat * (BeamMat * vec4(scaledPosition, 1.0));

    gl_Position = ProjMat * eye;
    vertexColor = Color;
    eyePosition = eye.xyz;
    eyeNormal = mat3(ModelViewMat * BeamMat) * Normal;
    localNoisePosition = vec3(Position.x, Position.y * beamLength, Position.z);
    capFace = abs(Normal.y);
}

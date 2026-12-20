# cosmic 着色器按原作补全：实现方案（未改动任何文件）

- 编制日期：2026-12-20
- 状态：**方案已确认并执行完毕（2026-12-20）**，执行记录见第 9 节；未构建、未启动游戏。
- 目标：用仓库内已有但当前未引用的 `textures/item/stars/cosmic_0…9.png`，把 `cosmic` 从「程序化圆点近似」恢复成原作的「11 个 sampler + 10 组 `cosmicuvs`」。`cosmic` 只服务阿波利昂血条填充层。
- 基线：原作 `GoetyRevelation-2.3.6.jar`（主 jar，`cosmic` 只在主 jar，Fix 无）。

---

## 0. 结论摘要

| 项 | 结论 |
|---|---|
| 原作 json 的 sampler 数 | **12**（`Sampler0`、`Sampler2`、`CosmicSampler0…9`） |
| 本方案落地 sampler 数 | **11**（去掉 lightmap `Sampler2`，即 `Sampler0` + 10 个 `CosmicSampler`），与你给的「11 个 sampler」一致 |
| 原作 `cosmicuvs` | 10 个独立 `vec4` uniform：`cosmicuvs`、`cosmicuvs1…9`，`count=4`，默认 `[0.0]` |
| 原作 fsh | **可逐字节使用**（只用 `linear_fog`，1.21.1 签名未变） |
| 原作 vsh | **必须改**：`fog_distance` 签名变了（`(mat4,vec3,int)` → `(vec3,int)`），且建议去掉 lightmap |
| 原作 json | 可直接用，但建议把 `ColorModulator` 类型由 `vec4` 保持（移植端现状写成 `float`，需订正）并删掉 `Sampler2` |
| 绑定方式 | 名称绑定：`shader.setSampler("CosmicSampler"+i, 贴图 id)`（1.21.1 仍是 `public setSampler(String,Object)`），`apply()` 按声明顺序上传 unit |
| 构建 | **需要构建**（Java 改动 + 着色器资源） |
| 需求 | 任一贴图缺失 → 不抛异常，回退到现有程序化实现，并只 warn 一次 |

---

## 1. 原作三文件完整内容（2.3.6 主 jar）

### 1.1 `assets/goety_revelation/shaders/core/cosmic.json`（2,808 B）

```json
{
    "blend": {
        "func": "add",
        "srcrgb": "srcalpha",
        "dstrgb": "1-srcalpha"
    },
    "vertex": "goety_revelation:cosmic",
    "fragment": "goety_revelation:cosmic",
    "attributes": [
        "Position",
        "Color",
        "UV0",
        "UV2",
        "Normal"
    ],
    "samplers": [
        { "name": "Sampler0" },
        { "name": "Sampler2" },
        { "name": "CosmicSampler0" },
        { "name": "CosmicSampler1" },
        { "name": "CosmicSampler2" },
        { "name": "CosmicSampler3" },
        { "name": "CosmicSampler4" },
        { "name": "CosmicSampler5" },
        { "name": "CosmicSampler6" },
        { "name": "CosmicSampler7" },
        { "name": "CosmicSampler8" },
        { "name": "CosmicSampler9" }
    ],
    "uniforms": [
        { "name": "ModelViewMat", "type": "matrix4x4", "count": 16, "values": [ 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0 ] },
        { "name": "ProjMat", "type": "matrix4x4", "count": 16, "values": [ 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0 ] },
        { "name": "ColorModulator", "type": "vec4", "count": 4, "values": [ 1.0, 1.0, 1.0, 1.0 ] },
        { "name": "FogStart", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "FogEnd", "type": "float", "count": 1, "values": [ 1.0 ] },
        { "name": "FogColor", "type": "vec4", "count": 4, "values": [ 0.0, 0.0, 0.0, 0.0 ] },
        { "name": "FogShape", "type": "int", "count": 1, "values": [ 0 ] },
        { "name": "time", "type": "float", "count": 1, "values": [ 0 ] },
        { "name": "yaw", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "pitch", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "externalScale", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "opacity", "type": "float", "count": 1, "values": [ 0.0 ] },
        { "name": "hurt", "type": "int", "count": 1, "values": [ 0 ] },
        { "name": "cosmicuvs", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs1", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs2", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs3", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs4", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs5", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs6", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs7", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs8", "type": "vec4", "count": 4, "values": [ 0.0] },
        { "name": "cosmicuvs9", "type": "vec4", "count": 4, "values": [ 0.0] }
    ]
}
```

### 1.2 `cosmic.vsh`（691 B）

```glsl
#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out vec4 normal;
out vec3 fPos;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    fPos = (ModelViewMat * vec4(Position, 1.0)).xyz;

    vertexDistance = fog_distance(ModelViewMat, Position, FogShape);
    vertexColor = Color * minecraft_sample_lightmap(Sampler2, UV2);
    texCoord0 = UV0;
    normal = ProjMat * ModelViewMat * vec4(Normal, 0.0);
}
```

### 1.3 `cosmic.fsh`（7,810 B）

```glsl
#version 150

#define M_PI 3.1415926535897932384626433832795

#moj_import <fog.glsl>

const int cosmiccount = 10;
const int cosmicoutof = 101;
const float lightmix = 0.2f;

uniform sampler2D Sampler0;
uniform sampler2D CosmicSampler0;
uniform sampler2D CosmicSampler1;
uniform sampler2D CosmicSampler2;
uniform sampler2D CosmicSampler3;
uniform sampler2D CosmicSampler4;
uniform sampler2D CosmicSampler5;
uniform sampler2D CosmicSampler6;
uniform sampler2D CosmicSampler7;
uniform sampler2D CosmicSampler8;
uniform sampler2D CosmicSampler9;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

uniform float time;

uniform float yaw;
uniform float pitch;
uniform float externalScale;

uniform float opacity;

uniform int hurt;

uniform vec4 cosmicuvs;
uniform vec4 cosmicuvs1;
uniform vec4 cosmicuvs2;
uniform vec4 cosmicuvs3;
uniform vec4 cosmicuvs4;
uniform vec4 cosmicuvs5;
uniform vec4 cosmicuvs6;
uniform vec4 cosmicuvs7;
uniform vec4 cosmicuvs8;
uniform vec4 cosmicuvs9;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;
in vec4 normal;
in vec3 fPos;

out vec4 fragColor;

mat4 rotationMatrix(vec3 axis, float angle)
{

    axis = normalize(axis);
    float s = sin(angle);
    float c = cos(angle);
    float oc = 1.0 - c;

    return mat4(oc * axis.x * axis.x + c,           oc * axis.x * axis.y - axis.z * s,  oc * axis.z * axis.x + axis.y * s,  0.0,
    oc * axis.x * axis.y + axis.z * s,  oc * axis.y * axis.y + c,           oc * axis.y * axis.z - axis.x * s,  0.0,
    oc * axis.z * axis.x - axis.y * s,  oc * axis.y * axis.z + axis.x * s,  oc * axis.z * axis.z + c,           0.0,
    0.0,                                0.0,                                0.0,                                1.0);
}

void main (void)
{
    vec4 mask = texture(Sampler0, texCoord0.xy);

    float oneOverExternalScale = 1.0/externalScale;

    int uvtiles = 16;

    // background colour
    vec4 col = vec4(vec3(0.4, 0.0, 0.0), .8);

    if (hurt > 0) col = vec4(vec3(0.4, 0.4, 0.4), .8);

    float pulse = mod(time,400)/400.0;

    // get ray from camera to fragment
    vec4 dir = normalize(vec4(-fPos, 0));

    // rotate the ray to show the right bit of the sphere for the angle
    float sb = sin(pitch);
    float cb = cos(pitch);
    dir = normalize(vec4(dir.x, dir.y * cb - dir.z * sb, dir.y * sb + dir.z * cb, 0));

    float sa = sin(-yaw);
    float ca = cos(-yaw);
    dir = normalize(vec4(dir.z * sa + dir.x * ca, dir.y, dir.z * ca - dir.x * sa, 0));

    vec4 ray;

    // draw the layers
    for (int i=0; i<16; i++) {
        int mult = 16-i;

        // get semi-random stuff
        int j = i + 7;
        float rand1 = (j * j * 4321 + j * 8) * 2.0F;
        int k = j + 1;
        float rand2 = (k * k * k * 239 + k * 37) * 3.6F;
        float rand3 = rand1 * 347.4 + rand2 * 63.4;

        //MODIFIED BY MEGA
        // random rotation matrix by random rotation around random axis
        vec3 axis = normalize(vec3(sin(rand1), sin(rand2) , cos(rand3)));

        // apply
        //MODIFIED BY MEGA
        ray = dir * rotationMatrix(axis, mod(rand3, 2*M_PI));

        // calcuate the UVs from the final ray
        float rawu = 0.5 + (atan(ray.z,ray.x)/(2*M_PI));
        float rawv = 0.5 + (asin(ray.y)/M_PI);

        // get UV scaled for layers and offset by time;
        float scale = mult*0.5 + 2.75;
        float u = rawu * scale * externalScale;
        //float v = (rawv + time * 0.00006) * scale * 0.6;
        float v = (rawv + time * 0.0002 * oneOverExternalScale) * scale * 0.6 * externalScale;

        vec2 tex = vec2( u, v );

        // tile position of the current uv
        int tu = int(mod(floor(u*uvtiles),uvtiles));
        int tv = int(mod(floor(v*uvtiles),uvtiles));

        // get pseudorandom variants
        int position = ((171 * tu) + (489 * tv) + (303 * (i+31)) + 17209 );
        int rotation = int(mod(pow(tu,float(tv)) + tu + 3 + tv*i, 8));
        bool flip = false;
        if (rotation >= 4) {
            rotation -= 4;
            flip = true;
        }
        int symbol = int(mod(position, cosmicoutof));;
        // if it's an icon, then add the colour!
        if (symbol >= 0 && symbol < cosmiccount) {

            vec2 cosmictex = vec2(1.0,1.0);
            vec4 tcol = vec4(1.0,0.0,0.0,1.0);

            // get uv within the tile
            float ru = clamp(mod(u,1.0)*uvtiles - tu, 0.0, 1.0);
            float rv = clamp(mod(v,1.0)*uvtiles - tv, 0.0, 1.0);

            if (flip) {
                ru = 1.0 - ru;
            }

            float oru = ru;
            float orv = rv;

            // rotate uvs if necessary
            if (rotation == 1) {
                oru = 1.0-rv;
                orv = ru;
            } else if (rotation == 2) {
                oru = 1.0-ru;
                orv = 1.0-rv;
            } else if (rotation == 3) {
                oru = rv;
                orv = 1.0-ru;
            }

            // get the iicon uvs for the tile
            vec4 cosmicuv = vec4(0.0);
            if (symbol == 0)
                cosmicuv = cosmicuvs;
            if (symbol == 1)
                cosmicuv = cosmicuvs1;
            if (symbol == 2)
                cosmicuv = cosmicuvs2;
            if (symbol == 3)
                cosmicuv = cosmicuvs3;
            if (symbol == 4)
                cosmicuv = cosmicuvs4;
            if (symbol == 5)
                cosmicuv = cosmicuvs5;
            if (symbol == 6)
                cosmicuv = cosmicuvs6;
            if (symbol == 7)
                cosmicuv = cosmicuvs7;
            if (symbol == 8)
                cosmicuv = cosmicuvs8;
            if (symbol == 9)
                cosmicuv = cosmicuvs9;
            float umin = cosmicuv.x;
            float umax = cosmicuv.z;
            float vmin = cosmicuv.y;
            float vmax = cosmicuv.w;

            // interpolate based on tile uvs
            cosmictex.x = umin * (1.0-oru) + umax * oru;
            cosmictex.y = vmin * (1.0-orv) + vmax * orv;

            if (symbol == 0)
                tcol = texture(CosmicSampler0, cosmictex);
            if (symbol == 1)
                tcol = texture(CosmicSampler1, cosmictex);
            if (symbol == 2)
                tcol = texture(CosmicSampler2, cosmictex);
            if (symbol == 3)
                tcol = texture(CosmicSampler3, cosmictex);
            if (symbol == 4)
                tcol = texture(CosmicSampler4, cosmictex);
            if (symbol == 5)
                tcol = texture(CosmicSampler5, cosmictex);
            if (symbol == 6)
                tcol = texture(CosmicSampler6, cosmictex);
            if (symbol == 7)
                tcol = texture(CosmicSampler7, cosmictex);
            if (symbol == 8)
                tcol = texture(CosmicSampler8, cosmictex);
            if (symbol == 9)
                tcol = texture(CosmicSampler9, cosmictex);

            // set the alpha, blending out at the bunched ends
            float a = tcol.r * (0.5 + (1.0/mult) * 1.0) * (1.0-smoothstep(0.15, 0.48, abs(rawv-0.5)));

            // get fancy colours
            float r = (mod(rand1, 29.0)/29.0) * 0.3 + 0.4;
            float g = (mod(rand2, 35.0)/35.0) * 0.4 + 0.6;
            float b = (mod(rand1, 17.0)/17.0) * 0.3 + 0.7;

            // mix the colours
            //col = col*(1-a) + vec4(r,g,b,1)*a;
            col = col + vec4(r,g,b,1)*a;
        }
    }

    // apply lighting
    vec3 shade = vertexColor.rgb * (lightmix) + vec3(1.0-lightmix,1.0-lightmix,1.0-lightmix);
    col.rgb *= shade;

    // apply mask
    col.a *= mask.r * opacity;

    col = clamp(col,0.0,1.0);
    vec4 color = col * ColorModulator * vec4(1.0, 1.0, 1.0, vertexColor.a);
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
```

### 1.4 逐项说明

**samplers（原作 12 条，按 json 声明顺序 → 纹理单元）**

| # | 名称 | 类型 | 用途 | 原作的单元/绑定方式 |
|---|---|---|---|---|
| 0 | `Sampler0` | `sampler2D` | 血条遮罩（`mask.r` 决定 alpha） | 单元 0，`RenderSystem.setShaderTexture(0, barTexture)` |
| 1 | `Sampler2` | `sampler2D` | 光照图（vsh 里 `minecraft_sample_lightmap`） | 原版约定为单元 2，由 `LightTexture.turnOnLightLayer()` 绑定 |
| 2–11 | `CosmicSampler0…9` | `sampler2D` | 10 张星辰贴图 | **名称绑定**：`shader.setSampler("CosmicSampler"+i, textureId)`，不依赖单元号 |

> 说明：原作 json 里这 12 条是按顺序解析的；`CosmicSampler*` 不叫 `SamplerN`，实际由 Java 按名称直接写采样器 uniform。移植端方案去掉 `Sampler2` 后为 **11 条**（`Sampler0` + `CosmicSampler0…9`），单元顺序 0、1…10。

**cosmicuvs（10 个 uniform）**

| uniform 名 | 类型 | count | 默认值 | 含义 |
|---|---|---|---|---|
| `cosmicuvs` | `vec4` | 4 | `[0.0]` | 第 0 张星辰 sprite 在 atlas 中的 `(u0, v0, u1, v1)` |
| `cosmicuvs1` … `cosmicuvs9` | `vec4` | 4 | `[0.0]` | 第 1…9 张的 UV 矩形 |

fsh 用它把 tile 内的 `(oru,orv)` 映射到对应 sprite 的实际 UV 区域，再采样对应 `CosmicSamplerN`。

**其它 uniform**：`ModelViewMat`/`ProjMat`（matrix4x4）、`ColorModulator`/`FogColor`（vec4）、`FogStart`/`FogEnd`/`time`/`yaw`/`pitch`/`externalScale`/`opacity`（float）、`FogShape`/`hurt`（int）。

**星辰贴图**（移植端已有，与主 jar 逐字节相同）

| 文件 | 尺寸 | 字节 | `.mcmeta` |
|---|---|---|---|
| `cosmic_0.png` | 16×64 | 2,914 | 4 帧（首帧 time=7） |
| `cosmic_1.png` | 16×64 | 2,839 | 6 帧 |
| `cosmic_2.png` | 16×80 | 3,448 | 16 帧 |
| `cosmic_3.png` | 16×80 | 2,857 | 8 帧 |
| `cosmic_4.png` | 16×64 | 2,875 | 4 帧 |
| `cosmic_5.png` | 16×64 | 2,875 | 6 帧 |
| `cosmic_6.png` | 16×96 | 4,491 | 未列 frames（按高度推导 6 帧），frametime 1 |
| `cosmic_7.png` | 16×64 | 3,030 | 未列 frames（4 帧），frametime 2 |
| `cosmic_8.png` | 16×112 | 2,963 | 22 帧 |
| `cosmic_9.png` | 16×48 | 3,510 | 未列 frames（3 帧），frametime 2 |

---

## 2. 原作 Java 侧的绑定（字节码依据）

涉及的类（主 jar `z1gned.goetyrevelation.*`）：

| 类 | 作用 |
|---|---|
| `client/util/NetherStarTextures` | 静态持有 `COSMIC_SPRITES[10]`；`init()`/`rl(int)` 用 `Minecraft#getTextureAtlas(InventoryMenu.BLOCK_ATLAS)` 取 `goety_revelation:item/stars/cosmic_<i>` 的 `TextureAtlasSprite` |
| `client/shader/core/NetherStarShaderInstance` | `extends ShaderInstance`；新增 `setSampler(int, ResourceLocation)` 与 `setCosmicIcon()` |
| `client/event/NetherStarShaders` | 持有 `cosmicShader`、10 个 `ATAUniform`（`cosmicUVs…cosmicUVs9`）、`COSMIC_UVS`（float[40]）、RenderType |
| `client/render/ui/NetherStarBar` | `blitCosmicBar(...)` → `enableCosmicShader(yaw, pitch, externalScale, hurt)` → 发 4 顶点 |

**`NetherStarShaderInstance.setSampler(int i, ResourceLocation rl)`（字节码）**

```
Minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(rl)      → TextureAtlasSprite
TextureManager.getTexture(sprite.atlasLocation()).getId()           → int textureId
ShaderInstance.setSampler("CosmicSampler" + i, Integer.valueOf(id)) → 名称绑定
COSMIC_UVS[i*4 + 0..3] = sprite.getU0(), getV0(), getU1(), getV1()
```

- `ShaderInstance.setSampler(String, Object)` 在 1.20.1 的混淆名是 `m_173350_`；本方案在 1.21.1 直接调用 `setSampler`（同名 public，签名相同）。
- 字符串拼接由 `StringConcatFactory`（`makeConcatWithConstants`）完成，前缀常量在常量池里就是 `CosmicSampler`。

**`NetherStarShaderInstance.setCosmicIcon()`（字节码）**

```
for (i = 0; i < 10; i++)            // bipush 10
    setSampler(i, NetherStarTextures.rl(i));
cosmicUVs.set (COSMIC_UVS[0..3]);   // ATAUniform.set(float[])
cosmicUVs1.set(COSMIC_UVS[4..7]);
…
cosmicUVs9.set(COSMIC_UVS[36..39]);
```

**`NetherStarBar.enableCosmicShader(float yaw, float pitch, float externalScale, int hurt)`（字节码顺序）**

1. `cosmicTime.set((float) Util.getMillis())`（**毫秒，未除以 20**）
2. `cosmicYaw.set(yaw)`、`cosmicPitch.set(pitch)`、`cosmicExternalScale.set(externalScale)`
3. `cosmicOpacity.set(10.0f)`（`ldc_w 0x41200000`）
4. `cosmicHurt.set(hurt)`
5. `cosmicShader.setCosmicIcon()`（绑 10 个 sampler + 写 10 组 UV）
6. `cosmicShader.apply()` → `RenderSystem.setShader(() -> cosmicShader)`

**`NetherStarBar.blitCosmicBar(...)`**：先 `RenderSystem.setShaderTexture(0, barTexture)`，再计算相机 shake / yaw / pitch，调 `enableCosmicShader(...)`，`LightTexture.turnOnLightLayer()`，`blendFunc(SRC_ALPHA, ONE)`，用 `Tesselator` + `VertexFormat.Mode.QUADS` + `DefaultVertexFormat.BLOCK` 发 4 个顶点（`UV0` 为血条段、`UV2` 固定 `0xF000F0`、颜色 alpha=2.0）。

**绑定顺序结论**：先写标量 uniform → 绑 10 个 sampler/UV → `apply()` → 发顶点。所有 cosmic 采样器都是**按名称**绑定，不依赖单元号；单元号只由 json 声明顺序决定。

---

## 3. 1.21.1 + NeoForge 21.1.265 的 API 差异与适配

| 项 | 1.20.1（原作） | 1.21.1（本工程） | 处理 |
|---|---|---|---|
| json 的 `samplers` | 支持任意名称、无 `file` 即按声明顺序分配 | 相同（`ShaderInstance#parseSamplerNode` 仍把无 `file` 的名称按序加入 `samplerNames`） | **可直接用**，可保留自定义名 |
| `setSampler(String,Object)` | `m_173350_`，public | **`public setSampler(String,Object)` 仍在**（字节码已核） | 直接调用；值可为 `Integer` 贴图 id、`AbstractTexture` 或 `RenderTarget` |
| `apply()` | 按 sampler 顺序上传单元并绑纹理 | 相同（`apply()` 内 `Uniform.uploadInteger(loc, i)` + `RenderSystem.bindTexture`） | 无需改 |
| `getUniform(String)` | 返回 `Uniform` | 1.21.1 返回 `Uniform`（public，已核） | 直接使用 `Uniform.set(float[])`（存在） |
| GLSL 版本 | `#version 150` | 仍为 `150` | 不变 |
| `#moj_import` | 支持 `<light.glsl>`、`<fog.glsl>` | 支持，两个 include 都在 `assets/minecraft/shaders/include/` | fsh 不变；vsh 按需调整 |
| `fog_distance` 签名 | `fog_distance(mat4 modelViewMat, vec3 pos, int shape)` | **`fog_distance(vec3 pos, int shape)`**（矩阵参数已移除） | 原作 vsh 原样编译会**报错**，必须改 |
| `minecraft_sample_lightmap` | 在 `light.glsl` | 仍在 `light.glsl`（签名不变） | 可用，但见下条 |
| GUI 光照 | 原作 vsh 采样 `Sampler2` | 移植端 RenderType 使用 `NO_LIGHTMAP`，单元 1/2 不会自动绑光照图 | **建议去掉 `Sampler2`**，`vertexColor = Color`（原版 GUI 着色器 `position_tex_color` 也不含 fog/lightmap） |
| `ColorModulator` 类型 | `vec4` | 移植端现状写成 `"type": "float", "count": 4` | 订正为 `"vec4"` |
| 着色器注册 | `RegisterShadersEvent` | 相同（NeoForge） | 沿用现有写法 |

**vsh 适配（建议成品）**

```glsl
#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out vec4 normal;
out vec3 fPos;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    fPos = (ModelViewMat * vec4(Position, 1.0)).xyz;

    // GUI 元素不参与雾计算；置 0 可让 linear_fog 原样返回颜色
    vertexDistance = 0.0;
    vertexColor = Color;
    texCoord0 = UV0;
    normal = ProjMat * ModelViewMat * vec4(Normal, 0.0);
}
```

- 去掉了 `light.glsl`/`Sampler2`（与 11 sampler 方案一致），`UV2` 仍保留在输入里以匹配 `DefaultVertexFormat.BLOCK`。
- `vertexDistance = 0.0` 而不是 `fog_distance(Position, FogShape)`：移植端现在的写法把**屏幕坐标**当距离，1.21.1 下数值很大，一旦某处没有 `setupNoFog`，`linear_fog` 会把整条血条混成 `FogColor`（全透明）。置 0 最稳。
- 其余与原作 vsh 一致（`fPos` 供 fsh 的球面方向使用）。

**json 适配**：删除 `Sampler2` 一条，`ColorModulator` 改回 `vec4`，其余原样（含 10 组 `cosmicuvs`）。

**fsh**：**原样使用**（逐字节，7,810 B）。它只依赖 `linear_fog` 与 10 个 sampler/uv，1.21.1 全兼容。

---

## 4. 移植端现有实现与需要改的点

### 4.1 现状（`client/render/ui/NetherStarBar.java`、`client/shader/NetherStarShaders.java`）

| 点 | 现状 | 与原作差异 |
|---|---|---|
| sampler | json 只有 `Sampler0`，fsh 用程序化圆点 | 缺 10 个 `CosmicSampler` / 10 组 `cosmicuvs` |
| UV | `u0=0, u1=fill/256, v0=32/256, v1=40/256` | 与原作一致，**不改** |
| 混合 | `ADDITIVE_TRANSPARENCY`（等价 `SRC_ALPHA, ONE`）+ `NO_DEPTH_TEST` + `NO_CULL` | 与原作一致 |
| `fill>0` | `BossBarApollyonMixin` 保证 | 与原作一致 |
| 一阶段/二阶段 | 二阶段切换 1.2 s 内改走 `DissolveBar`，之后回到 cosmic | 与原作一致（原作另有 `DissolveBar` 逻辑） |
| 时间 | `Util.getMillis() / 20.0F` | 原作是 **`(float) Util.getMillis()`，不除 20** → 星点流动慢 20 倍 |
| `opacity` | `6.0F` | 原作 **`10.0F`** |
| `externalScale` | `100.0F` | 原作用调用方传入值，移植端等价 |
| `hurt` | `getApollyonTime()` | 一致 |
| `vertexDistance` | vsh 用 `fog_distance(Position, FogShape)` | 1.21.1 语义错误（见第 3 节） |
| 色彩调制 | json `ColorModulator` 写成 `float`×4 | 应为 `vec4` |

### 4.2 需要改的点（伪代码）

**A. `NetherStarShaders`：注册两套 shader、缓存 sprite、写 sampler/uv**

```java
public static ShaderInstance cosmicShader;          // 原作实现（cosmic.*）
public static ShaderInstance proceduralShader;      // 兜底（cosmic_procedural.*）
public static Uniform[] cosmicUVs = new Uniform[10];
public static Uniform cosmicTime, cosmicYaw, cosmicPitch, cosmicExternalScale, cosmicOpacity, cosmicHurt;

private static TextureAtlasSprite[] sprites;        // 10 张
private static boolean spritesReady;                // 是否可用
private static boolean warned;                      // 只 warn 一次

// 注册：RegisterShadersEvent 里注册两次
//   "cosmic"             → 解析 cosmicuvs / cosmicuvs1…9 到 cosmicUVs[0..9]
//   "cosmic_procedural"  → 只取标量 uniform
// 任一 uniform 为 null（被优化掉）→ 该 shader 视为不可用，记一次 warn

public static boolean cosmicUsable() {
    return cosmicShader != null && resolveSprites(); // resolveSprites 内部只尝试一次
}

/** 缺失任何一张 → false + 一次 warn，不抛异常。 */
private static boolean resolveSprites() {
    // Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
    //   .apply(ResourceLocation.fromNamespaceAndPath("goety_revelation", "item/stars/cosmic_" + i))
    // 取 10 个 TextureAtlasSprite；任一步抛异常/为 null/atlasLocation 为 null → catch → warn → false
}

/** 每帧绘制前调用：名称绑定 + 写 UV。 */
public static void bindCosmicSamplers() {
    for (int i = 0; i < 10; i++) {
        TextureAtlasSprite s = sprites[i];
        AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(s.atlasLocation());
        cosmicShader.setSampler("CosmicSampler" + i, tex.getId()); // 或直接传 tex
        uniform(cosmicUVs[i]).set(new float[]{ s.getU0(), s.getV0(), s.getU1(), s.getV1() });
    }
}
```

**B. `NetherStarBar`：两套 RenderType，按可用性选择**

```java
private static RenderType typeFor(ShaderInstance shader); // 以 shader 为 key 缓存

public static void drawCosmicBar(...) {
    boolean stars = NetherStarShaders.cosmicUsable();
    ShaderInstance shader = stars ? NetherStarShaders.cosmicShader : NetherStarShaders.proceduralShader;
    if (shader == null || width <= 0 || height <= 0) return;   // 保底：两套都失败时不画（不 NPE）

    // 标量 uniform：与原作对齐
    setUniform(NetherStarShaders.cosmicTime, (float) Util.getMillis()); // 不再 /20
    setUniform(NetherStarShaders.cosmicYaw, yaw);
    setUniform(NetherStarShaders.cosmicPitch, pitch);
    setUniform(NetherStarShaders.cosmicExternalScale, 100.0F);
    setUniform(NetherStarShaders.cosmicOpacity, 10.0F);                 // 原作 10.0
    if (NetherStarShaders.cosmicHurt != null) NetherStarShaders.cosmicHurt.set(hurt);
    if (stars) NetherStarShaders.bindCosmicSamplers();                  // 10 组 sampler + UV
    shader.apply();

    // 顶点与现有实现完全一致（UV 0..fill/256、v 32/256..40/256、alpha 2.0、light 0xF000F0）
}
```

- RenderType 仍是 `ADDITIVE_TRANSPARENCY` + `NO_DEPTH_TEST` + `NO_CULL` + `NO_LIGHTMAP` + 底图 `boss_bar_simple.png`，只是按 shader 缓存两个实例。
- `drawCosmicBar` 调用点（`BossBarApollyonMixin` 第 73 行）不变。

---

## 5. 防御：贴图缺失不得 NPE，回退程序化并只 warn 一次

| 失败点 | 处理 |
|---|---|
| sprite 取不到（`apply()` 返回 null、atlas 未加载、资源包移除） | `resolveSprites()` 捕获 `Exception` + 显式 null 检查 → `spritesReady=false` |
| `sprite.atlasLocation()` 为空 / `TextureManager.getTexture` 返回 null | 同上 |
| `cosmicuvs`/`cosmicuvsN` uniform 被优化掉（`getUniform` 返回 null） | 注册回调里判空 → `cosmicShader=null`（视为不可用），回退 |
| 两套 shader 都注册失败 | `drawCosmicBar` 直接 return（等价于现有「着色器不可用时回退普通 blit」），不抛异常 |
| 警告频率 | `warned` 布尔 + `GoetyRevelation.LOGGER.warn(...)` 只打一次，内容含具体缺失的贴图 id |
| 回退后的画面 | 继续使用 `cosmic_procedural.*`（即当前上线的程序化圆点），行为与现在完全一致 |

关键点：**不能把回退实现删掉**。因此保留现有三文件改名为 `cosmic_procedural.{json,vsh,fsh}`（`vertex`/`fragment` 指向 `goety_revelation:cosmic_procedural`），`cosmic.*` 才是原作实现。

---

## 6. 改动文件清单、备份与回滚

### 6.1 改动清单（确认后执行）

| 类型 | 文件 | 说明 |
|---|---|---|
| 替换 | `src/main/resources/assets/goety_revelation/shaders/core/cosmic.fsh` | 原作 7,810 B 逐字节 |
| 替换 | `.../shaders/core/cosmic.vsh` | 原作 + 1.21.1 适配（`vertexDistance=0.0`、去 `Sampler2`/light） |
| 替换 | `.../shaders/core/cosmic.json` | 原作 + 删 `Sampler2` + `ColorModulator` 改 `vec4` |
| 新增 | `.../shaders/core/cosmic_procedural.fsh` | 现 `cosmic.fsh` 原文（仅改 `#moj_import` 不需要动） |
| 新增 | `.../shaders/core/cosmic_procedural.vsh` | 现 `cosmic.vsh` 原文 |
| 新增 | `.../shaders/core/cosmic_procedural.json` | 现 `cosmic.json` 原文，`vertex`/`fragment` 改成 `goety_revelation:cosmic_procedural` |
| 修改 | `src/main/java/com/goetyrevelation/client/shader/NetherStarShaders.java` | 双注册、`cosmicUVs[10]`、sprite 缓存、`bindCosmicSamplers()`、`cosmicUsable()`、一次性 warn |
| 修改 | `src/main/java/com/goetyrevelation/client/render/ui/NetherStarBar.java` | 双 RenderType、按可用性选 shader、time/opacity 对齐原作、绘制前绑 sampler/uv |

**不改**：`BossBarApollyonMixin`、`DissolveBar`、星辰 PNG/mcmeta、`program/*`、其它 core shader。

### 6.2 备份目录

- `compare/cosmic-restore-2026122x/`（执行时用当天日期命名，例如 `compare/cosmic-restore-20261221/`）
- 内容：改动前的 `cosmic.json/.vsh/.fsh`、`NetherStarShaders.java`、`NetherStarBar.java` 各一份 `.orig` + `SHA256SUMS.txt` + `README.txt`（含回滚命令与新旧哈希）。

### 6.3 回滚

```
cp compare/cosmic-restore-2026122x/cosmic.*            src/main/resources/assets/goety_revelation/shaders/core/
cp compare/cosmic-restore-2026122x/NetherStarShaders.java.orig  src/main/java/com/goetyrevelation/client/shader/NetherStarShaders.java
cp compare/cosmic-restore-2026122x/NetherStarBar.java.orig      src/main/java/com/goetyrevelation/client/render/ui/NetherStarBar.java
rm src/main/resources/assets/goety_revelation/shaders/core/cosmic_procedural.*
```

（回滚 = 回到当前「程序化星点」状态，不依赖构建以外的任何东西。）

---

## 7. 构建与验证（下一轮执行，本方案不含）

1. **构建**：需要（Java 改动）。注意先补空目录 `src/main/resources/data/goety_revelation/loot_tables/blocks`；构建会一并带上已完成的 4 张图标直替 + `eden_scroll` 回滚 + 三张 UI 图，体积会比基线大约 +1.30 MiB。
2. **启动检查**：日志中 `cosmic` 与 `cosmic_procedural` 均无 `Failed to initialize shader`；无新增 `ClassNotFound`/`Mixin` 报错。
3. **画面**：主世界 `/summon goety_revelation:summon_apollyon`，血条填充层应出现**手绘星辰**（不再是均匀圆点）；与 1.20.1 同场景并排对照星点形状/密度/流动速度。
4. **兜底验证**：临时把 `textures/item/stars/cosmic_3.png` 改名 → 重进世界，血条仍显示程序化圆点、日志只有 1 条 warn、无崩溃；恢复文件名后星辰恢复。
5. **对照项**：星点流动速度（time 改为毫秒后应比现在快 20 倍，若观感明显过快需回看原作 `time` 的除法是否有遗漏）；`opacity` 由 6 改 10 后整体亮度变化；`hurt` 灰化仍生效。

---

## 8. 风险与未决点

1. **time 单位**：字节码显示原作 `cosmicTime.set((float) Util.getMillis())`，而移植端除以 20。若确认原作如此，改动后星点流动会快 20 倍——这是**修正**还是**回归**，需要实机与 1.20.1 并排确认；本方案按原作执行，验证不通过则单独回退这一行。
2. **11 vs 12 sampler**：去掉 `Sampler2`（lightmap）后与用户要求的 11 一致，但与原作 json 的 12 条不同；好处是避开 `NO_LIGHTMAP` 下光照图未绑定的风险。若坚持 12 条，需要额外绑定光照图（`LightTexture`），风险更高。
3. **动画 sprite 的 UV**：10 张星辰都是纵向帧条（16×48…16×112），`getU0/V0/U1/V1` 取的是 atlas 内的 sprite 区域；动画由 atlas 每 tick 重传实现。若实测帧不动或错位，需要改用 `getFrameCount()`/固定首帧 UV。
4. **atlas 依赖**：星辰贴图在方块图集（`item/` 目录默认进 `blocks.json`），资源包若替换图集可能改变 UV；`resolveSprites` 已在每次客户端启动/重载后首次绘制时解析。
5. **性能**：每帧 10 次 `setSampler` + 10 次 `Uniform.set(float[4])`，仅在阿波利昂血条可见时执行，可忽略。
6. **原作 `pulse` 变量未使用**（fsh 里 `float pulse = mod(time,400)/400.0;` 声明后未参与计算），逐字节照搬会保留这个死变量；不影响结果。

---

## 9. 执行记录（2026-12-20）

三点决策已确认并落地：11 个 sampler（去 `Sampler2`）、`time` 用毫秒 + `opacity` 10.0、保留程序化兜底。

### 9.1 备份

`compare/cosmic-restore-20261220/`：`cosmic.json.orig`（`c0a8e112…ede739`）、`cosmic.vsh.orig`（`ac09f068…9b5e0d`）、`cosmic.fsh.orig`（`c4400651…7bf7ce`）、`NetherStarShaders.java.orig`（`faa4b7da…ff55655`）、`NetherStarBar.java.orig`（`6533301d…8346e555`）+ `SHA256SUMS.txt` + `README.txt`（含回滚命令、未验项）。

### 9.2 落地结果

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `shaders/core/cosmic.fsh` | 7,810 | `87ba4ce495f63ab798c0a7f57a9241c7154d00460eb053a9266cf8de9ebc6acf`（**原作逐字节**） |
| `shaders/core/cosmic.vsh` | 760 | `eeb6c2d2b707dbf4848c7b32960eb3a1b2f96fe68dac0f6a581d0a1dbbbaea65` |
| `shaders/core/cosmic.json` | 2,776 | `feac43155d89c99646f035de588e1289bea2fcb8f705839b4fe7b1dc30a76485` |
| `shaders/core/cosmic_procedural.fsh` | 4,385 | `c440065161c91a8d946f4c45324f9365707e8dd6f5464cb6ec152ebb7a7bf7ce`（= 原 cosmic.fsh） |
| `shaders/core/cosmic_procedural.vsh` | 580 | `ac09f0686e4cc61b22823f3f34fa98133715bb58603db60bcd1e80943f9b5e0d`（= 原 cosmic.vsh） |
| `shaders/core/cosmic_procedural.json` | 1,621 | `98af4861212a1642e47534337d42522251ec5a2a37a591f5db6898e3cd2c654b`（program 名改为 `cosmic_procedural`） |
| `NetherStarShaders.java` | — | `db9acc6076ed32b21c75ec1bec3813d694562a9a8a002d33beb8f0f64f1242ee` |
| `NetherStarBar.java` | — | `7343fa1e87138f3e9562e15a52b0069da9d826fc2710989ba786c719c64ddc6d` |

- `cosmic.vsh` 实际内容：`vertexDistance = 0.0`（1.21.1 `fog_distance` 去掉了 mat4 参数；GUI 不参与雾），去掉 `#moj_import <light.glsl>` 与 `Sampler2`，其余与原作一致。
- `cosmic.json`：原作去掉 `Sampler2` 一行，`ColorModulator` 维持 `vec4`（移植端旧配置误写 `float`，新版已订正）。

### 9.3 自查

| 项 | 结果 |
|---|---|
| Java 语法 | 无 JDK，改用 `javalang` 解析两个类：**通过**（无语法错误） |
| API 签名 | 逐条用字节码核对：`ShaderInstance#setSampler(String,Object)`/`getUniform`/`apply`、`Uniform#set([F)`、`Minecraft#getTextureAtlas`、`InventoryMenu.BLOCK_ATLAS`、`TextureAtlasSprite#getU0/V0/U1/V1/atlasLocation`、`TextureManager#getTexture`、`AbstractTexture#getId`、`RenderType#create`、`ShaderStateShard(Supplier)`、`TextureStateShard(RL,ZZ)`、`Util#getMillis` 全部存在且 public |
| sampler 对应 | json 11 条 = fsh 声明 11 条（`Sampler0` + `CosmicSampler0…9`）；Java 用 `"CosmicSampler"+i`（i=0…9），`cosmicuvs`/`cosmicuvs1…9` 与 json uniform 10 条一一对应 |
| 兜底安全性 | `resolveSprites()` 内 null/异常全部收敛为 false + `warnOnce`；`bindCosmicSamplers()` 对贴图为 null 时 `continue`；`drawCosmicBar` 在 shader/uniform/type 任一为 null 时直接 return，无解引用空指针路径 |
| 引用闭合 | `cosmic_procedural.json` 的 vertex/fragment 都指向 `goety_revelation:cosmic_procedural`，对应 `.vsh`/`.fsh` 存在 |
| 补丁 | `8096715159e425044556c7a3a358ee963a909f4246f91a289dd37b6477da7d5a`，917 行，8 个文件；`git archive HEAD` 干净树 `git apply --check` 通过，apply 后 8 文件哈希与本工作区一致 |

### 9.4 未验（留待下一轮构建）

构建后需实机确认：血条填充层是否显示手绘星辰；星点流动速度（`time` 由「毫秒/20」改为毫秒，快 20 倍）；`opacity` 6.0→10.0 的亮度变化；`hurt` 灰化是否仍生效；`cosmic`/`cosmic_procedural` 两个着色器有无编译报错；临时改名一张星辰贴图时是否回退程序化星点且只 warn 一次。


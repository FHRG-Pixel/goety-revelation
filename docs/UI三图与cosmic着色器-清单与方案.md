# UI 三图（noise / fade / lichen）与 cosmic 着色器：清单与方案

- 编制日期：2026-12-20
- 性质：清单部分为**只读核查**（未构建、未启动游戏）；2026-12-20 晚按本方案执行了「三图替换」，执行记录见第 7 节。`cosmic` 未动，留待下一轮。
- 基线：原作 `GoetyRevelation-2.3.6.jar` + 内嵌 `[Forge]RevelationFix-1.20.1-4.9.jar`（下文简称「主 jar」「Fix」）。
- 对应审计报告条目：7.2 #9a（`fade`/`lichen` + `movie` 链路，已收口）与 #9b（`cosmic` + `noise`，未验）。

---

## 0. 结论摘要

| 项 | 结论 |
|---|---|
| `noise.png` | 原作 640×640 / 102,324 B；移植端 256×256 / 43,197 B；**不同**（移植端为程序生成） |
| `fade.png` | 原作 877×523 / 528,547 B；移植端 256×256 / 45,630 B；**不同**（移植端为程序生成） |
| `lichen.png` | 原作 1024×576 / 1,039,918 B；移植端 256×256 / 220,256 B；**不同**（移植端为程序生成） |
| 三图能否纯资源替换 | **能**，不需要构建。使用它们的三段着色器源码与 Fix 逐字节相同，只按归一化 UV 采样，没有尺寸/幂次假设 |
| `cosmic` 三文件 | 原作 7,810 / 691 / 2,808 B；移植端 4,385 / 580 / 1,599 B；**不同实现**（移植端用程序化星点近似） |
| cosmic 能否纯资源替换 | **不能**。原作 fsh 需要 10 个 `CosmicSampler` + 10 个 `cosmicuvs`，移植端 Java 只绑 1 个 `Sampler0`，直接换文件会导致 sampler 未绑定 |
| 与已完成的 5 张图标改动是否冲突 | **无路径冲突**；但若为 cosmic 构建，同一构建会带上 4 张直替与 `eden_scroll` 回滚（已决策，不冲突） |

---

## 1. 三图清单与逐像素差异

### 1.1 基本属性

| 图 | 移植端路径 | 移植端 尺寸 / 字节 / SHA-256 | 原作路径 | 原作 尺寸 / 字节 / SHA-256 | 逐字节 |
|---|---|---|---|---|---|
| noise | `assets/goety_revelation/textures/ui/noise.png` | 256×256 / 43,197 / `716d0beae237777cb88f326f1d2723adc802e21f1942fa37a132f1464e3bf524` | 主 jar 同路径 | 640×640 / 102,324 / `6f812553b343f536158965db8f747cbf432afb6e0a002098aaa80f2cf4ab6112` | 不同 |
| fade | 同上目录 `fade.png` | 256×256 / 45,630 / `cb895f234c1559af6871c991a97ebb30f7d0c756de634ac1b84d20a38a86625b` | 主 jar 同路径 | 877×523 / 528,547 / `50d33fa28a2bb75a21c9455d1068a9fb1c64956840facd64e6bfb86944d6691d` | 不同 |
| lichen | 同上目录 `lichen.png` | 256×256 / 220,256 / `71dd58b4b44d5bae8a498133743308fb6964b25588f32413ddb76cfcf2bef7e5` | 主 jar 同路径 | 1024×576 / 1,039,918 / `0fb92aa4e5a162b9edcf083305d96c18059c60043e11971e77a5bff3646f7556` | 不同 |

- Fix 内**无**这三张图；三者都只出现在主 jar 的 `goety_revelation` 命名空间。
- 通道：原作三张均为 **RGB（无 alpha 通道）**；移植端三张均为 **RGBA，A 恒 255**（脚本导出时补了 alpha）。
- 三图均**无 `.mcmeta`**（不是动画）。

### 1.2 逐像素差异（尺寸不同，先归一化再比）

因为尺寸不同，直接逐像素无意义。下表把原作按两种方式归一化到移植端 256×256 后统计：`差>8` = 任一通道差 >8 的像素占比（近似肉眼可见差异）。

| 图 | 最近邻采样：差>8 / 平均差 | 盒式缩放：差>8 / 平均差 | 平均 RGB（原作 → 移植端） |
|---|---|---|---|
| noise | 89.6% / 49.45 | 89.5% / 49.48 | (118,118,118) → (131,131,131) |
| fade | 95.8% / 94.49 | 95.8% / 93.81 | (181,181,181) → (102,102,102) |
| lichen | 100.0% / 80.38 | 100.0% / 79.18 | (80,85,80) → (112,127,135) |

结论：**不是「原作大图缩到 256」**。若只是缩放，盒式缩放的差值应远小于上表。三张均为另行生成的图案（见 1.3）。

### 1.3 移植端三图的来源

| 图 | 生成脚本 | 脚本自述 |
|---|---|---|
| noise | `scripts/gen_noise.ps1` | 周期格点哈希 + 四八度值噪声，可无缝平铺，输出 32 位 ARGB、A=255 |
| fade / lichen | `scripts/gen_movie_textures.ps1` | 确定性生成 end-ritual movie 后期用的两张程序化噪声图 |

两份脚本的注释都写着「原作包内并不存在 fade/lichen/noise」——**这句是错的**：主 jar 里三张都在同一路径下。这也解释了为何移植端当初会另生成一套（属于基准误判，不是有意的画面取舍）。代码注释同样保留了这个错误说法（`EndMovieEffect` 类注释、`CoreShaders.NOISE_TEXTURE` 注释）。

---

## 2. 可见界面、采样方式与截图点

| 图 | 使用方（移植端） | 采样坐标 | 是否屏幕拉伸 | 可见条件 / 界面 | 截图点 |
|---|---|---|---|---|---|
| noise | `CoreShaders.NOISE_TEXTURE` → `RenderSystem.setShaderTexture(1, …)`，被 `DissolveBar`（`core/dissolve_2d.fsh`）与 `DissolveText`（`core/dissolve_text.fsh`）使用 | `dissolve_2d`：`risingUV` 由条带顶点 `texCoord0` 推导；`dissolve_text`：字形 UV（`animatedUV`），并做 1.85 倍与细粒度二次采样 | **否**（按条带/文字 UV 平铺） | 1) 阿波利昂血条**二阶段切换瞬间**，`BossBarApollyonMixin` 走 `DissolveBar`，持续 `REVELATION_DISSOLVE_MS = 1200 ms`；2) `DissolveText` **当前无任何调用点**（死代码，静态上不会出现在画面里） | 亚波伦血条，二阶段开始后 1.2 s 内连拍/录屏 |
| fade | `EndMovieEffect` → `post/movie.json` → `program/movie.fsh` 的 `FadeSampler` | `vec2 uv = texCoord;`（全屏 quad，0–1） | **是**（全屏归一化 UV） | 终末仪式「就绪」后（`EndRitualState` running + 玩家在末地 + 距祭坛 ≤400 格），且该像素落在冰霜球内、处于**融化层**（`meltStrength > 0`）时才会被采样；画面上下还有 `15%·Percent` 黑边 | 末地祭坛，仪式就绪后的屏幕截图（球内） |
| lichen | 同上，`LichenSampler` | 同上（`uv` + 时间偏移） | **是** | 同上，用于融化/出口层的位移扰动（`frost.rg` 决定扭曲量） | 同上 |

补充：

- `post/movie.json` 的两个 pass 是 `goety_revelation:movie` + `blit`；对应 Fix 的 `post/movie.json`（program 名 `revelationfix:movie`），且 **`program/movie.fsh` 与 Fix 逐字节相同（4,136 B）**。所以三图替换后，着色器数学不变，只恢复输入纹理的原生分辨率/图案。
- `fade`/`lichen` 只在「球内有融化」时参与采样；纯冻结阶段只用 `DiffuseSampler` + 常数色，**替换 fade/lichen 在该阶段看不出差别**——截图必须挑融化/退场帧。
- `noise` 的可见窗口只有 1.2 s（阶段切换），是三者中最难抓的；建议录屏后逐帧挑。

---

## 3. `cosmic` 着色器对照

### 3.1 文件清单

| 文件 | 原作（主 jar） | 移植端 | 是否逐字节相同 |
|---|---|---|---|
| `shaders/core/cosmic.fsh` | 7,810 B | 4,385 B | 否 |
| `shaders/core/cosmic.vsh` | 691 B | 580 B | 否 |
| `shaders/core/cosmic.json` | 2,808 B | 1,599 B | 否 |

Fix 内**没有** cosmic；cosmic 只在主 jar。

### 3.2 逐项差异

| 项 | 原作 | 移植端 |
|---|---|---|
| samplers | `Sampler0`、`Sampler2`（lightmap）、`CosmicSampler0`…`CosmicSampler9`（共 11 个） | 只有 `Sampler0` |
| uniforms | 含 `cosmicuvs`…`cosmicuvs9`（10 个 `vec4`，每个星点 sprite 的 UV 矩形） | **无** `cosmicuvs*` |
| `ColorModulator` 声明 | `vec4` | 写成 `float` × 4（等价，但格式不严谨） |
| 星点来源 | `texture(CosmicSamplerN, …)` 采样 `item/stars/cosmic_0…9` 的图集 sprite | **程序化圆形衰减**：源码注释「程序化星点：用圆形衰减代替原作的星辰贴图」，颜色由 `rand1/rand2` 混合 |
| vsh | 声明 `uniform sampler2D Sampler2` | 未声明 `Sampler2` |

- 移植端保留了 `textures/item/stars/cosmic_0…9.png`（10 张 + 10 个 `.mcmeta`），与主 jar **逐字节相同**，但 Java / 着色器 / 模型 **均无引用** → 当前是死资源。
- 损失与保留：星点位置、旋转、平铺（`cosmiccount = 5 / cosmicoutof = 101`）与原作一致，但星点**形状与配色**是近似的；原作由 10 张手绘星辰 sprite 决定，移植端是圆点 + 伪随机色。

### 3.3 触发链与条件

- 唯一使用方：`client/render/ui/NetherStarBar#drawCosmicBar`，由 `mixin/BossBarApollyonMixin#revelation$drawBar` 在 `BossBarEvent.drawBar` 的 HEAD 处调用。
- 进入条件（全部满足）：
  1. 血条对应的 `Mob` 是 Goety 的 `Apostle`，且 `ApollyonAbilityHelper.isApollyon()` 为真（亚波伦专属血条）；
  2. `fill = health / maxHealth * 182 > 0`；
  3. 着色器注册成功（`-Dgoetyrevelation.shaders=true`，默认；`NetherStarShaders.cosmicShader != null`）。
- 绘制参数：位置 `(x+9, y+4)`、尺寸 `(fill, 8)`；UV 为 `u=0…fill/256`、`v=32/256…40/256`（**硬编码条带 UV，不随屏幕拉伸**）；底图 `textures/ui/boss_bar/apollyon/boss_bar_simple.png`（下界则用 `old/boss_bar_nether.png` 作底色，cosmic 仍叠加在填充层）；加法混合、无深度测试。
- 与 `noise` 的互斥关系：二阶段切换后 1.2 s 内，填充层改走 `DissolveBar`（`dissolve_2d`），cosmic 在这 1.2 s 内**不绘制**。抓 cosmic 截图要避开这个窗口。
- 原作侧同物：`NetherStarBar` + `NetherStarShaders` + `NetherStarTextures`（主 jar），Fix 的 `ApollyonBossbar`/`NetherStarBarMixin` 复用同一套；`NetherStarTextures` 从方块图集取 `item/stars/cosmic_` 前缀的 sprite 绑定到 `CosmicSampler0…9`。

---

## 4. 需要构建还是纯资源替换

| 项 | 结论 | 依据 |
|---|---|---|
| `noise.png` | **纯资源替换，不构建** | 使用它的 `dissolve_2d.fsh`/`dissolve_text.fsh` 与 Fix 逐字节相同；尺寸不参与任何计算 |
| `fade.png` / `lichen.png` | **纯资源替换，不构建** | `program/movie.fsh` 与 Fix 逐字节相同（4,136 B）；`program/movie.json` 仅 program 命名空间不同；均为归一化 UV 采样 |
| `cosmic.*` 三文件 | **必须构建** | 原作 fsh 需要 11 个 sampler、10 个 `cosmicuvs` uniform；移植端 Java 只绑 `Sampler0`，并设置 5 个 float（time / yaw / pitch / externalScale / opacity）+ 1 个 int（hurt）。只换资源会让 10 个 sampler 未绑定（采样到默认纹理），画面比现状更差；必须同时改 `NetherStarBar`/新增 `NetherStarTextures` 等价类绑定 10 张 sprite 并逐帧写 UV |

与既有改动的关系：

- 路径完全不重叠（`textures/ui/*`、`shaders/core/cosmic.*` vs `textures/item/*`），**不冲突**。
- 若为 cosmic 构建，产物会一并包含已决策的 4 张图标直替 + `eden_scroll` 回滚自绘；当前工作区这两项尚未提交（`git status`：`eden_scroll.png` + 本审计报告）。
- 构建前仍需补空目录 `src/main/resources/data/goety_revelation/loot_tables/blocks`，否则 jar 条目数/哈希与基线不一致（历史经验）。

---

## 5. 同一轮验证步骤（一次启动，各自可归因）

**前置**

- 创造模式 + 开启作弊（`/summon`、`/execute`、`/tp` 可用）；关闭光影包（避免后期链被光影接管）。
- 不要加 `-Dgoetyrevelation.shaders=false` / `-Dgoetyrevelation.posteffects=false`（默认 true 即可）。
- 准备录屏（阶段切换只有 1.2 s），或准备连按 F2。

**步骤（严格按顺序，避免相互遮挡）**

| # | 目标 | 操作 | 归因判据 | 截图点 |
|---|---|---|---|---|
| 1 | cosmic | 主世界 `/summon goety_revelation:summon_apollyon ~ ~ ~5`，等 ~1 s 血条出现 | 只有血条**填充层**（红底上的星点）由 cosmic 决定；血条底图、边框不参与 | 血条全宽可见时 1 张 |
| 2 | cosmic（对照） | 不打伤害，静止 3 s 再拍 1 张 | 星点随 `time` 缓慢流动、随视角 `yaw/pitch` 变化；两帧对比可确认 cosmic 生效 | 第 2 张（同位置） |
| 3 | noise | 把亚波伦打到二阶段阈值（血量过半），阶段切换后 **1.2 s 内**连拍/录屏 | 只有这 1.2 s 血条/边框走 `dissolve_2d`（Sampler1 = noise）；之后回到普通 blit + cosmic | 切换瞬间 3–5 张，或录 5 s 后逐帧挑 |
| 4 | fade + lichen | `/execute in minecraft:the_end run tp @s 0 100 0`，在末地搭好 `the_end` 仪式：仪式块 + 激活物 `ascension_halo` + 1000 灵魂 + 7 项材料（`dimensional_will`、`the_needle`、`eternal_watch`、4 个 `mystery_fragment`）+ 祭坛范围内 4 个物品展示框放 4 件谜题封印 | 条件满足瞬间 `BlockShakingEntity` 触发、`EndRitualState` 写入 → 屏幕上下出现 `15%·Percent` 黑边 + 祭坛位置冰霜球；球内颗粒来自 fade/lichen | 球生长到约半屏时 1 张；球退场（融化）时再 1 张 |

**步骤 4 的前置与边界**

- 仪式数据：`data/goety_revelation/recipe/the_end_ritual.json`，`craftType = the_end`、`research = forbidden`（需先解锁）、`soulCost = 1000`、激活物 `ascension_halo`、材料 7 项（`dimensional_will`、`the_needle`、`eternal_watch`、4 个不同 `mystery_fragment`）、`entity_to_sacrifice` 为玩家。
- **只要要求满足就会触发**：`TheEndRitualType#getRequirement` 在「末地 + 祭坛范围内 4 个展示框凑齐 4 件谜题封印」成立时调用 `BlockShakingEntity.spawnAt`，后者发 `EndRitualStatePayload(running=true)`，客户端立刻开始 movie 后期；**不需要把仪式做完**，也就不需要真的献祭玩家。
- 若要求不满足，屏幕不会出现黑边/冰霜球——此时先查两件事：是否在末地、4 个展示框是否各放了对的封印（`PuzzleContext` 记录的四件）。

**为什么这样排序可归因**

- cosmic 与 noise 在同一场 Boss 战里，但时间窗互斥（cosmic 常驻、noise 仅切换后 1.2 s），截图点不同即可分开归因。
- fade/lichen 必须换维度，且会加黑边与全屏后期，放在最后，避免污染前两项截图。
- 三步之间不做资源热替换（不重启），因此每张图只能在其对应的那一步被观测——归因靠「界面 + 时间窗」而不是靠改文件。

**通过判据**

- cosmic：血条填充层出现细密星点，星点形状为手绘星辰（替换原作 fsh 后）而非圆点；星点随视角/时间变化。
- noise：阶段切换的血条溶解边缘颗粒尺度接近原作（640 的细颗粒，而非 256 的粗块）。
- fade/lichen：球内冻结/融化纹理更细、明暗层次更多（1024×576 / 877×523 原图），黑边出现与消失时机不变。

**已知不可归因/不测项**

- `DissolveText`（`dissolve_text.fsh` + noise）当前**无调用点**，本轮不测；若将来接上（例如 BOSS 名文字溶解），需要补测。
- 原作 `FrozenPostEffect` 与主 jar `post/frozen.json` / `program/frozen.*` 未迁移，本轮不涉及。

---

## 6. 归属清单：原作有 / 移植缺 / 移植自绘

### 6.1 原作有、移植端缺（着色器）

Fix 内 **18 个**文件在移植端完全缺失：

| 类别 | 文件 |
|---|---|
| core（4） | `core/dissolve_2d_position_tex_color.{fsh,json,vsh}`、`core/rendertype_hologram.json` |
| post（4） | `post/hologram.json`、`post/odamane.json`、`post/te_color_convolve.json`、`post/the_end.json` |
| program（10） | `program/aberration_distortion.{fsh,json}`、`program/hologram.{fsh,json}`、`program/odamane.{fsh,json}`、`program/rewind.{fsh,json}`、`program/te_color_convolve.{fsh,json}` |

主 jar 另有 **4 个**未迁移：`post/frozen.json`、`program/frozen.fsh`、`program/frozen.json`、`program/frozen_copy.json`。

### 6.2 已有但内容不同（需判断「格式适配」还是「实现差异」）

| 文件 | 原作 → 移植端 | 性质 |
|---|---|---|
| `core/cosmic.*` | 7,810→4,385 / 691→580 / 2,808→1,599 | **实现差异**（程序化星点近似，见第 3 节） |
| `core/rendertype_light_beacon_beam.fsh` / `.json` | 1,656→1,483 / 1,150→802 | 实现差异（简化版光柱） |
| `core/quietus_beam.vsh` / `.json` | 848→1,107 / 885→1,050 | 适配 + 扩展 uniform |
| `core/dissolve_text.vsh` / `.json` | 541→487 / 1,482→1,361 | 适配（顶点格式/uniform 裁剪） |
| `program/aberration.fsh` / `.json` | 1,069→932 / 702→685 | 适配（1.21.1 后期接口） |
| `post/gray.json` | 579→843 | 适配（1.21.1 post 字段） |
| 其余 `*.json`（bossbar_hit、dissolve_2d、hermit_ice_beam*、quietus_beam、aberration、barrel_distortion_coordinates、movie、barrel program） | 字节差 5–8 B | 仅命名空间/字段名适配 |

逐字节相同的 14 个：`bossbar_hit.fsh/.vsh`、`dissolve_2d.fsh/.vsh`、`dissolve_text.fsh`、`hermit_ice_beam.fsh/.vsh`、`hermit_ice_beam_warning.fsh/.vsh`、`quietus_beam.fsh`、`rendertype_light_beacon_beam.vsh`、`post/overwhelming.json`、`program/barrel_distortion_coordinates.fsh`、`program/movie.fsh`。

### 6.3 移植端自绘 / 近似

| 项 | 说明 |
|---|---|
| `textures/ui/noise.png`（256×256） | 原由 `scripts/gen_noise.ps1` 生成；**2026-12-20 已还原为原作 640×640**（见第 7 节），脚本仅作历史记录 |
| `textures/ui/fade.png`、`lichen.png`（256×256） | 原由 `scripts/gen_movie_textures.ps1` 生成；**2026-12-20 已还原为原作 877×523 / 1024×576**（见第 7 节） |
| `shaders/core/cosmic.{fsh,vsh,json}` | 程序化星点近似，丢掉 10 张星辰 sprite 与 UV uniform |
| `textures/item/stars/cosmic_0…9.png` + `.mcmeta` | 与主 jar **逐字节相同**，但当前无引用（死资源，cosmic 恢复后可复用） |
| `textures/ui/aeglos.png`、`amida-icon.png`、`arrow.png`、`arrow2.png`、`keter-icon.png`、`notice-icon.png`、`thaumiel-icon.png` | 移植端新增（原作无同名），非本轮范围 |

### 6.4 `textures/ui/` 目录级缺失（与本轮相关，备查）

- 原作有、移植端无：`boss_bar/apollyon/old/boss_bar.png`（旧版主世界亚波伦血条，Fix 配置默认关闭）、`icons.png`、`tab_items.png`（创造标签图标，已在审计 2.5 记为缺失）。

---

## 7. 执行状态（2026-12-20）：三图已换，cosmic 留待下一轮

### 7.1 已完成：三图按原作字节替换（纯资源，未构建）

| 图 | 替换前（移植端生成） | 替换后（原作字节） | 尺寸变化 |
|---|---|---|---|
| `noise.png` | 256×256 / 43,197 B / `716d0bea…` | 640×640 / 102,324 B / `6f812553b343f536158965db8f747cbf432afb6e0a002098aaa80f2cf4ab6112` | 变大 |
| `fade.png` | 256×256 / 45,630 B / `cb895f23…` | 877×523 / 528,547 B / `50d33fa28a2bb75a21c9455d1068a9fb1c64956840facd64e6bfb86944d6691d` | 变大 |
| `lichen.png` | 256×256 / 220,256 B / `71dd58b4…` | 1024×576 / 1,039,918 B / `0fb92aa4e5a162b9edcf083305d96c18059c60043e11971e77a5bff3646f7556` | 变大 |

- 文件名、路径、引用全部未变；三张与原作**逐字节一致**。
- 备份：`compare/ui-textures-20261220/`（3 个 `.orig` + `SHA256SUMS.txt` + `README.txt`，含回滚命令）。
- 补丁：`/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/ui-textures-fix/ui-textures-fix.patch`，SHA-256 `98b448324852d6271d09ded92e1eb1a1d2f8c58f43e9b1b06558bffc742a1993`，38,040 行 / 3 个二进制 PNG；`git archive HEAD` 干净树 `git apply --check` 通过，apply 后哈希与本工作区一致。
- 采样方复核：`dissolve_2d.fsh` 用 `texCoord0` 推导的 `risingUV`、`program/movie.fsh` 用 `vec2 uv = texCoord`，**全部是归一化 UV**；Java 侧无按贴图宽高计算的代码；`noise` 仍由 `DissolveBar`/`DissolveText` 绑定到纹理单元 1。尺寸变化只改变颗粒密度/细节，不会错位。
- 体积：三图合计 309,083 B → 1,670,789 B，**+1,361,706 B（+1.30 MiB）**；构建后 jar 体积跳变属正常。
- 原因留档：两份生成脚本注释称「原作没有这三张」，实际主 jar 同路径三张都在 → 属**基准误判**，脚本仅保留作历史记录，不应再运行覆盖。

### 7.2 未做：`cosmic` 留到下一轮

- 本轮**未改动** `shaders/core/cosmic.{fsh,vsh,json}`，也未改 `NetherStarBar`/`NetherStarTextures`。
- 保持现状（程序化星点近似）不需要构建；若要恢复原作 10 张星辰 sprite，必须同时改 Java 绑定与 `cosmicuvs`，属下一轮的「构建 + 实机」项。
- 下一轮验证与本轮三图可合并到同一次启动：先拍 cosmic 血条，再打二阶段抓 noise 的 1.2 s 窗口，最后切末地拍 fade/lichen 的冰霜球（步骤见第 5 节）。

---

## 8. 未确认项

- 原作 `fade`/`lichen` 在 1.20.1 实机中的具体观感（球体冻结/融化颗粒的粗细、色温）未对照，只有静态尺寸与用途证据。
- `noise` 在原作里由 `GRShaders` 绑定到 `Sampler1`，其绑定时机（哪些 shader/哪些界面）未逐个反编译确认；移植端只在 `DissolveBar`/`DissolveText` 绑定，`DissolveText` 无调用点。
- 原作 `NetherStarTextures` 取的是方块图集 sprite（`InventoryMenu.BLOCK_ATLAS`），移植端若要恢复，需确认 1.21.1 下 `item/stars/*` 是否仍需 atlas 配置（当前无 `atlases` 目录）。

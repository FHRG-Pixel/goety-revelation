# 资源资产审计报告：移植端 vs 原作 2.3.6

- 审计日期：2026-12-19
- 审计方式：**只读**。仅解包 jar 到 `/tmp/audit` 做哈希/像素/字符串比对，未修改任何工程文件、未构建、未启动游戏；本文件是唯一新增内容。
- 比对对象
  - 原作主线：`GoetyRevelation-2.3.6.jar`（18,713,888 B，SHA-256 `d7e53575…bad606`，审计时重新校验，与任务给定值一致）
  - 原作内嵌：`META-INF/jarjar/[Forge]RevelationFix-1.20.1-4.9.jar`（命名空间 `revelationfix`，142 个 assets 文件）
  - 移植端：`src/main/resources/assets/goety_revelation`（475 个文件），以及 `assets/goety`、`assets/jei`、`assets/tetra`
- 方法
  1. 全量 SHA-256 + 字节数比对（同名同路径）
  2. PNG 尺寸从 IHDR 读取；对哈希不同的 PNG 做解码后逐像素比对（阈值 >8/通道 视为可见差异）
  3. 从原作 1017 个 `.class` 的常量池提取 `textures/…`、`shaders/…` 字面量，反查原作真正引用的资源
  4. 扫描移植端 blockstates / models / particles / Java 字面量 / 物品注册，校验引用闭合

> 结论先行：**方块与 blockstate 完全一致；BOSS 本体贴图（apollyon / husk / inferno / malghast / ice_hermit）逐字节相同；但 6 张物品图标存在可见像素差异（天启护甲层属文件级差异、画面一致，已决策不动，见 7.5），UI 三张后期遮罩被降采样，另有旧版亚波伦血条、创造标签图标、Fix 的后期着色器与 2 个音效未迁移。冰霜隐士血条与幽魂暗法师套装（含帽子、护腿、靴子）已修复并通过实机验收，见第 6 节。**

---

## 1. 总览

### 1.1 逐文件比对（命名空间 `goety_revelation`）

原作侧取"主线 jar + Fix 内嵌 jar 的 `goety_revelation` 命名空间"（2 个文件）合并后共 **353** 个；移植端 **475** 个。

| 分类 | 原作 | 移植端 | 同名同哈希 | 同名不同哈希 | 仅原作有 | 仅移植端有 |
|---|---:|---:|---:|---:|---:|---:|
| models | 118 | 116 | 59 | 51 | 8 | 6 |
| textures | 215 | 277 | 178 | 12 | 25 | 87 |
| blockstates | 2 | 2 | 2 | 0 | 0 | 0 |
| particles | 4 | 6 | 3 | 1 | 0 | 2 |
| shaders | 7 | 35 | 0 | 3 | 4 | 32 |
| sounds(ogg) | 3 | 35 | 3 | 0 | 0 | 32 |
| lang | 3 | 3 | 0 | 3 | 0 | 0 |
| 其他（sounds.json） | 1 | 1 | 0 | 1 | 0 | 0 |
| **合计** | **353** | **475** | **245** | **71** | **37** | **159** |

补充计数：`models` 细分为 block 9 / item 98 / item/transform 9（移植端）对应原作 block 9 / item 98 / transform 10；`textures` 原作 214 + Fix 1 = 215，移植端 277。

### 1.2 其他命名空间

| 命名空间 | 原作 | 移植端 | 结果 |
|---|---:|---:|---|
| `goety`（帕秋莉手册） | 117 | 117 | 路径完全一致；16 个条目内容有改写（物品 id / 图标调整，全部为 `patchouli_books/` 下 json），无缺失文件 |
| `jei` | 1 | 1 | 哈希相同 |
| `tetra` | 13 | 13 | 全部哈希相同 |
| `revelationfix` | 142 | 0 | 移植端整体并入 `goety_revelation`：同路径覆盖 90 个 + 1 个等价改名（`player/odamane_halo.png` → `item/odamane_halo.png`，哈希相同），**51 个未迁移**（见 4.4） |
| `obscure_tooltips` | 3 | 0 | 原作仅 3 个 tooltip 样式文件，移植端未迁移（可选联动） |

### 1.3 移植端"仅移植端有"的 159 个文件构成

- 32 个 `sounds/*.ogg` + `sounds.json`：原作主线只有 3 个 BOSS 主题曲；其余 32 个中 6 个来自 Fix 同名文件（`apollyon_new_nether_theme`、`ice_hermit_beam/post/theme`、`star_arrow_cast/explode`），另 26 个在两个原作 jar 中都找不到同路径 ogg，来源待确认
- 32 个 `shaders/*`：Fix 的 `shaders/core` 着色器被合并进来，另有移植端自建的 post/program 链
- 87 个贴图：其中 **49 个与 Fix 同路径合并**（hellfire 32 张、ice_hermit 4 张、rune 系列之外的 Fix UI 图标、halo_the_end、environment/rain 等），**38 个无原作对应**
- 38 个"无原作对应"贴图中：**13 个**是 1.21.1 适配产物（6 个 `*_armor_layer_1/2` 穿戴层拆分 + 7 个粒子贴图），**4 个**是下界亚波伦贴图改名（`apollyon_nether*.png`，与 Fix `apollyon.png`/`apollyon2.png` 及其 `_glow` 逐字节一致），**1 个**是投掷枪贴图（`item/gungnir.png`，被 `GungnirSpearRenderer` 使用），**20 个**是物品/UI 新图（含 1 个 mcmeta），其中 **9 个文件未被任何模型或代码引用**（清单见 5.D）。

---

## 2. 差异表（哈希不同 / 缺失 / 新增）

像素差异列说明：`差异>8` 指任一通道差值 >8 的像素占比（近似"肉眼可见差异"）；`平均差` 为 0–255 标度的全通道平均绝对差。

### 2.1 BOSS 贴图（详见第 3 节）

| 相对路径 | 原作 SHA-256(16) / 字节 / 尺寸 | 移植端 SHA-256(16) / 字节 / 尺寸 | 像素差异 | 判定 |
|---|---|---|---|---|
| `textures/ui/boss_bar/ice_hermit/ice_boss_bar.png` | `47f22fe7f6954047` / 6835 / 256×256 | `47f22fe7f6954047` / 6835 / 256×256 | 0% | **相同（已替换为原作，`IceHermitHud` UV 同步，见 6.0）** |
| `textures/entity/apollyon/apollyon_nether.png` | Fix `apollyon.png`：`c786c732c2b4738a` / 4056 / 64×128 | `c786c732c2b4738a` / 4056 / 64×128 | 0% | **相同（仅改名；原作一阶段下界即 Fix `apollyon.png`）** |
| `textures/entity/apollyon/apollyon_nether_second.png` | Fix `apollyon2.png`：`ab7a293ae62af1e1` / 4673 / 64×128 | `ab7a293ae62af1e1` / 4673 / 64×128 | 0% | **相同（仅改名；原作二阶段下界）** |
| `textures/entity/apollyon/apollyon_nether_glow.png` | Fix `apollyon_glow.png`：`e3ea49832beada04` / 642 | `e3ea49832beada04` / 642 | 0% | 相同（仅改名） |
| `textures/entity/apollyon/apollyon_nether_second_glow.png` | Fix `apollyon2_glow.png`：`e3ea49832beada04` / 642 | `e3ea49832beada04` / 642 | 0% | 相同（Fix 两份 glow 本就同字节） |
| `textures/ui/boss_bar/apollyon/old/boss_bar.png` | `e423c7fd47482b55` / 1409 / 256×256 | 缺失 | — | **缺失**（原作 Fix 类有引用） |

### 2.2 普通实体 / 穿戴层

| 相对路径 | 原作 / 移植端（SHA-256 前 16 位、字节、尺寸） | 像素差异 | 判定 |
|---|---|---|---|
| `textures/models/armor/apocalyptium_armor_layer_1.png` | 原作名 `new_apocalyptium_armor_layer_1.png`：`cbc12dd9e56f3b4d` / **64×64** → 移植端 `d2cf9f5e0ad85a7c` / **64×32** | 40.9% | **不同（尺寸也变了）** |
| `textures/models/armor/apocalyptium_armor_layer_2.png` | `c74c5483096773e4` / **64×64** → `d027fe8f444edd3c` / **64×32** | 13.7% | **不同** |
| `textures/models/armor/spectre_darkmage_armor_layer_1.png` | `85952565b72fc132` / 704 / 64×32 → `c1fe6b4d6a85519d` / 499 / 64×32 | 17.2% | **不同** |
| `textures/models/armor/spectre_darkmage_armor_layer_2.png` | `4b993bce51418d39` / 488 → `70346ab590f7ff52` / 302 | 9.0% | **不同** |
| `textures/models/armor/spider_armor_layer_1/2.png` | 新增；与原作 `spider_armor_layer.png` 逐像素一致 | 0% | 等价（1.21.1 分层适配） |
| `textures/models/armor/spider_darkmage_armor_layer_1/2.png` | 新增；`_1` 与原件 35.6% 差异 | 35.6% / — | 需确认 |
| `textures/item/armor/spectre_darkmage_helmet.png` | 原作 `spectre_darkmage_hat.png`：`843a0b0f9d98e6a3` → 同名哈希相同 | 0% | 等价（改名） |
| `textures/models/armor/spectre_darkmage_hat.png` | 原作 64×64 帽子贴图，审计时缺失 | 已补齐并逐字节一致 | **已通过（见 6.1）** |
| `textures/entity/nameless_one/*.png` | 2 个文件仅原作有 | — | 缺失；**原作 1017 个 class 中未发现引用该路径**，判定死资源 |

### 2.3 物品

| 相对路径 | 原作 / 移植端 | 像素差异 | 判定 |
|---|---|---|---|
| `textures/item/apocalyptium_ingot.png` | 16×128 → 16×96（mcmeta `frames` 相同） | 重叠区 0% | **视觉等价**（裁掉了从未使用的第 6/7 帧） |
| `textures/item/combat/gungir_gui.png` | 393 B → 302 B，均 16×16 | 平均差 0.5，>8 的像素 **0%** | 视觉等价（重新编码） |
| `textures/item/combat/transform/gungir_gui.png` | 293 B → 285 B | 同上 | 视觉等价 |
| `textures/item/research/eden_scroll.png` | 同名 126 B `5016a323018f09e2`（**整张全透明**）→ 220 B `a2e82457f572daa9` | 43.8% | 自绘；原作同名图无画稿，**保留自绘**（见 7.6） |
| `textures/item/eternal_watch.png`（原作 `curio/eternal_watch.png`） | 16×16 → 16×16 | 65.2% | 自绘（原作棕金怀表 vs 移植端金色圆环+蓝面）；**可直替**（见 7.6） |
| `textures/item/broken_ender_keeper.png`（原作 `combat/`） | 16×16 | 56.2% | 自绘（原作剑周有紫/青碎光 vs 纯黑剑）；**可直替**（见 7.6；旧记 54.3% 为坐标抽样误差） |
| `textures/item/eerie_axe.png`（原作 `tool/`） | 16×16 | 44.1% | 自绘；**可直替**（见 7.6） |
| `textures/item/research/god_forging_scroll.png` | `ccb3372e482a3034` → 同 | **0%** | **逐字节相同（排除）**；原作另有的 `curio/god_forging_scroll.png`（57.4% 差）是**未被模型引用的死资源**，不应作为对照基准 |
| `textures/item/the_needle.png`（原作 `curio/needle.png`） | 16×16 | 44.1% | 自绘；**可直替**（见 7.6） |
| `textures/item/curio/ice_charm.png`（原作 `item/ice_charm.png`） | 16×16 | 0% | 等价（改名） |
| `textures/item/curio/apollyon_robe.png` | 16×16 | 0% | 等价（原作另有一份重复的 `item/apollyon_robe.png`） |
| 新增 `textures/item/bow_of_revelation.png` + `pulling_0/1/2`（16×16） | 原作对应美术为 `combat/` 下 24×24 | — | **未被任何模型/代码引用（死资源）**；弓的 GUI 实际用 `combat/bow_of_revelation_icon.png`（与作同图） |
| 新增 `textures/item/gungnir.png`（16×16） | 原作投掷枪实体用 `combat/gungir.png`（64×64） | 尺寸不同 | **不同**：`GungnirSpearRenderer` 投掷物改用此图 |
| 新增 `textures/item/{valettein,ender_keeper_sword,dimensional_will,mystery_fragment}.png`、`textures/slot/empty_scroll_slot.png` | 原作对应美术为 64×64 / 128×128 / 32×32 / 16×16 的模型贴图 | — | **未被引用（死资源）**：模型/渲染器仍走 `combat/`、`item/3d/`、`mystery_fragment_1` 等原路径 |
| `textures/item/quietus_star.png.mcmeta` | `frames: [0,1,2,3,4,5]` → `frames: [0]` | 元数据 | **动画被关掉**（png 均为 16×16 单帧，原作写法本身越界） |
| `textures/item/curios_storage_crystal.png.mcmeta` | 仅文件末尾换行差异 | — | 无语义差异 |

### 2.4 方块

**零差异**：2 个 blockstate 文件哈希相同；9 个 `models/block` 模型相同；13 张方块贴图（rune_reactor 6 张、runestone_engraved_table 7 张）逐字节相同。

### 2.5 GUI / 粒子 / 其他

| 相对路径 | 原作 / 移植端 | 判定 |
|---|---|---|
| `textures/ui/noise.png` | 640×640 / 102324 B → **已还原为原作同字节**（2026-12-20） | **已一致**（原为脚本生成的 256×256，见 [UI三图与cosmic清单](UI三图与cosmic着色器-清单与方案.md) 第 7 节） |
| `textures/ui/fade.png` | 877×523 / 528547 B → **已还原为原作同字节**（2026-12-20） | **已一致**（同上） |
| `textures/ui/lichen.png` | 1024×576 / 1039918 B → **已还原为原作同字节**（2026-12-20） | **已一致**（同上） |
| `textures/ui/icons.png`、`textures/ui/tab_items.png` | 仅原作有 | **缺失**（原作创造模式标签图标；移植端标签未用图） |
| Fix `textures/gui/bow_barrage.png`、`bow_cooldown.png` | 仅原作有 | **缺失**（HUD 改用 `GuiGraphics.fill` 绘制，属已知有意差异） |
| `particles/wind_gather.json` | 原作 `"textures": []` → 移植端 `["goety_revelation:gathering_trail"]` | **不同**：原作该粒子实际无贴图（原作缺陷），移植端补上了 |
| `sounds.json` | 3 个事件 / 495 B → 35 个事件 / 6819 B | 移植端扩充；32 个 ogg 无法在原作两个 jar 中追溯到同路径文件 |
| Fix `sounds/quietus_beam.ogg` + 事件 `quietus_beam` | 仅 Fix 有 | **未迁移**（移植端另有 `wither_quietus_beam` 事件） |
| Fix `sounds/ender_keeper/back.ogg` + 事件 `ender_keeper.back` | 仅 Fix 有 | **未迁移**（移植端只有 `broken_ender_keeper_swing`） |
| `shaders/core/cosmic.fsh|vsh|json` | 7810 B → 4385 B 等 | **不同实现**（需实机看星空/终末效果） |
| Fix `shaders/post/{hologram,odamane,te_color_convolve,the_end}.json`、`program/{aberration_distortion,hologram,odamane,rewind,te_color_convolve}.*`、`core/dissolve_2d_position_tex_color.*`、`core/rendertype_hologram.json` | 仅 Fix 有 | **未迁移**；移植端代码未引用这些名字 |
| 原作主线 `shaders/post/frozen.json`、`program/frozen.*` | 仅原作有 | **未迁移**；移植端无 `frozen` 后期引用 |

### 2.6 模型 / blockstate

- blockstates：2/2 相同。
- models：51 个哈希不同，按成因归类：
  1. **纯格式**（键序、`parent: item/generated` → `minecraft:item/generated`）：约 30 个，无语义变化。
  2. **加载器改名**（必须）：`models/item/valettein.json`、`models/item/transform/valettein.json` 的 `forge:separate_transforms` → `neoforge:separate_transforms`。
  3. **谓词命名空间**：4 件天启护甲 + valettein 的 `revelationfix:transformed` → `goety_revelation:transformed`（配套 `ClientSetup` 注册）。
  4. **纹理随改名**：`eerie_axe`、`eternal_watch`、`ice_charm`、`the_needle`、`spectre_darkmage_helmet`、`mystery_fragment_2/3`、`the_tip_of_the_aeglos`、`the_tip_of_the_longinus`。
  5. **改为自建渲染器**：`bow_of_revelation.json`（`parent` → `builtin/entity`）、`gungnir.json`、`ender_keeper_sword.json`（后者原作即 `forge:separate_transforms`）。其中弓的 GUI 观感变化：原作 generated 图标使用 24×24 的 `combat/bow_of_revelation`，移植端用 16×16 的 `combat/bow_of_revelation_icon`（`BowOfRevelationItemRenderer.ICON_MODEL`）。
  6. **变体谓词换机制**：`mystery_fragment.json` 的 `predicate.fragment` → `predicate.custom_model_data`（1.21.1 无 Forge item property）。原作的错位映射（变体 2 用 `_3` 贴图、变体 3 用 `_4`）在移植端通过"重命名模型文件"还原成等价视觉。
- 原作 8 个仅在原作的模型：`gungir_normal.json`（原作拼写错误的死文件）、`fake_needle.json`、`heretic_servant_spawn_egg.json`、`maverick_servant_spawn_egg.json`、`mystery_fragment_1.json`（移植端用基模型承载变体 0）、`transform/gungnir.json`（改名 `gungnir_transformed.json`）、`bow_of_revelation_pulling_full_icon.json`、`ender_keeper_sword_normal.json`（后两者被自建渲染器取代）。

---

## 3. BOSS 贴图专表

判定基于逐字节哈希；"原作来源"列标出该图实际位于主线 jar 还是 Fix 内嵌 jar。

| BOSS | 贴图相对路径 | 原作来源 | 结论 | 备注 |
|---|---|---|---|---|
| 亚波伦（本体 一阶段） | `textures/entity/apollyon/apollyon.png` | 主线 | **相同** `c67607b531459247` 5554 B 64×128 | |
| 亚波伦（发光层） | `textures/entity/apollyon/apollyon_glow.png` | 主线 | **相同** `757d10e046ba595b` | |
| 亚波伦（二阶段） | `apollyon_second.png` / `apollyon_second_glow.png` | 主线 | **相同** | |
| 亚波伦（manba 日） | `manba_apollyon*.png` ×4 | 主线 | **相同** | 8/14–8/24 生效 |
| 亚波伦（下界版） | `apollyon_nether.png` / `apollyon_nether_second.png` | Fix（`apollyon.png` / `apollyon2.png`） | **相同**（仅改名，0% 差异） | 一阶段 = Fix `apollyon.png`，二阶段 = Fix `apollyon2.png`（见 6.3） |
| 使徒灵光 | `textures/entity/apollyon/apostle_aura.png` | 主线 | **缺失（等价替代）** | 移植端改用 `goety:textures/entity/cultist/apostle_aura.png`，与原作类常量一致 |
| 冰霜隐士（本体） | `textures/entity/ice_hermit/ice_hermit.png` | Fix | **相同** `3f399ee4fbceeac0` 128×128 | |
| 冰霜隐士（光束） | `ice_hermit/beacon_beam.png` | Fix | **相同** | |
| 冰霜隐士（冰墙/锁链） | `ice_hermit/glacial_wall/{glacial_wall,chain}.png` | Fix | **相同** | |
| 冰霜隐士（血条） | `textures/ui/boss_bar/ice_hermit/ice_boss_bar.png` | 主线 | **已替换为原作** 256×256 / 6835 B | `IceHermitHud` UV 已按 256×256 对齐，实机通过（见 6.0） |
| 玛尔加斯特 | `apollyon/servant/malghast/malghast{,_scream,_shooting}.png` | 主线 | **相同** 3/3 | 64×32 |
| 炎魔仆从 | `apollyon/servant/inferno/inferno1..7.png` | 主线 | **相同** 7/7 | 64×64 |
| 腐尸仆从 | `apollyon/servant/husk/husk{2,3,4,}.png` | 主线 | **相同** 4/4 | 64×64 |
| 亚波伦血条（简易） | `textures/ui/boss_bar/apollyon/boss_bar_simple.png` | 主线 | **相同** | |
| 亚波伦血条（完整） | `textures/ui/boss_bar/apollyon/boss_bar.png` | 主线 | **相同** | |
| 亚波伦血条（旧版 下界） | `textures/ui/boss_bar/apollyon/old/boss_bar_nether.png` | 主线 | **相同** | |
| 亚波伦血条（旧版 主世界） | `textures/ui/boss_bar/apollyon/old/boss_bar.png` | 主线 | **缺失** | Fix 类有引用；移植端 `BossBarApollyonMixin` 未使用 |
| 怀特/凋灵仆从 | `wither_servant/wither.png`、`wither2.png` | 主线 | **相同** | |
| 幻影仆从 | `phantom_servant/phantom_servant.png` | 主线 | **相同** | |
| 无名者 | `nameless_one/*.png` | 主线 | **缺失** | 原作 class 常量池中无引用，判定死资源 |
| 末影守卫剑（手持） | `textures/item/combat/keeper_sword{,_layer,_gui}.png` | 主线/Fix | **相同** | 自建渲染器 `KeeperSwordItemRenderer` 使用同图 |
| 末影人传送体 | `entity/teleport_entity/teleport_entity.png` | 主线 | **相同** | |

**小结**：上表 22 个贴图组中，**19 组逐字节相同**（含已替换为原作的冰霜隐士血条、更正对照对象后的亚波伦下界本体）、1 组等价替代（`apostle_aura` 改走 `goety` 命名空间）、**0 组不同**、**2 组缺失**（旧版亚波伦血条、`nameless_one`——后者已确认原作无引用）。

---

## 4. 引用完整性

### 4.1 移植端内部（全部闭合）

| 检查项 | 结果 |
|---|---|
| blockstates → 模型 | 2/2 存在 |
| models 的 `parent`（`goety_revelation:` 前缀） | 0 处悬空 |
| models 的 `textures.*` → `textures/**.png` | 0 处悬空 |
| models 的 `overrides[].model` | 0 处悬空 |
| `elements` 里的 `#变量` | 全部在 `textures` 中定义 |
| particles 的 `textures[]` → 图集 sprite | 6 个定义全部可解析（`snow_0..3`、`halo_end_spark_0..2`、`valettein_glow_0..2`、`gathering_trail` 均存在） |
| Java 中 `"…textures/…"` 字面量 | 58 处全部可解析 |
| Java 中 `"goety_revelation:…"` 字面量 | 9 处，均为 rarity id / mob_effect id / data component key / 配方 type，不是资源路径 |
| 物品注册（`ITEMS.register*`）→ `models/item/<id>.json` | 58 个直注册物品 0 缺失；`models/item` 共 98 个文件，其余为护甲子模型、弓/枪变体、`transform/` 变体 |
| lang 重复键 | en_us / zh_cn / ja_jp 均 0 重复 |

### 4.2 原作 class 常量池引用 vs 移植端

从原作 1017 个 class 中提取到 85 条含 `textures/` 的字符串与 33 条含 `shaders/` 的字符串（其中含少量第三方/签名串，已剔除），逐条对照：

| 原作引用 | 移植端状态 |
|---|---|
| `textures/ui/icons.png`、`textures/ui/tab_items.png` | 缺失（创造标签图标） |
| `textures/ui/boss_bar/apollyon/old/boss_bar.png` | 缺失 |
| `textures/gui/bow_barrage.png`、`textures/gui/bow_cooldown.png` | 缺失（HUD 改 `fill` 绘制，已知有意） |
| `textures/particle/white.png`、`rune0..10(_layer).png` | 缺失，移植端代码未引用 |
| `textures/particle/trail.png` | 缺失；移植端改用 `particle/spear_trail.png` |
| `player_animation/model.animation.json`（Fix） | 缺失（playerAnimator 动画，移植端无对应） |
| `textures/entity/cultist/apostle_aura.png` | 移植端按原样引用 `goety` 命名空间，闭合 |
| `textures/ui/boss_bar.png`、`boss_bar2.png`、`ui/nether.png`、`ui/icon.png` | 原作 class 有字符串但资产不存在，属死引用（移植端删除正确） |
| 其余实体/物品路径 | 全部存在 |

### 4.3 JEI / Jade / EpicFight / Patchouli

| 联动 | 资源使用 | 结果 |
|---|---|---|
| JEI | `assets/jei/textures/jei/atlas/gui/icons/dark_ingot_hammer.png`；`TetraDarkIngotHammerRecipeCategory` 用 `goety:textures/gui/jei/down_arrow.png` | 两者均存在（jei 同名哈希相同），闭合 |
| Jade | `src/jade/java` 3 个 provider：只用 lang 键（`tooltip.goety_revelation.jade.*`）与 data key `goety_revelation:rune_reactor_id`，无贴图引用 | 无资源依赖 |
| EpicFight | `client/compat/epicfight/*`、`mixin/epicfight/*`、`client/model/armor/*`：无任何 `textures/` 路径字面量，穿戴层复用 `textures/models/armor/{apocalyptium,spectre_darkmage,…}_layer_*.png` | 随 2.2 的护甲层差异一并受影响 |
| Patchouli | `assets/goety/patchouli_books` 102 个 json，`images` 共 5 类：`textures/ui/entries/{church,frostyard}.png`、`ui/overworld_apollyon.png`、`ui/nether_apollyon.png`、`goety:textures/gui/entries/master_forge_ritual.png` | **全部存在**；`icon`/`item` 引用的是物品 id，需数据侧校验（本次未展开） |
| 内置资源包 | Fix 的 `gr_art_style_textures.zip`（Goety/灾变/溢出 物品美术）、`gr_old_textures.zip`（旧版 apollyon/光环） | 移植端**无对应机制**，这两个包里的 BOSS/物品旧素材当前不可用 |

### 4.4 RevelationFix 命名空间未迁移清单（51 项）

Fix 共 142 个 assets 文件，移植端同路径覆盖 90 个、等价改名 1 个，其余 **51 个**未迁移：

| 类别 | 数量 | 明细 |
|---|---:|---|
| 后期着色器 | 18 | `shaders/core/dissolve_2d_position_tex_color.{fsh,json,vsh}`（3）、`shaders/core/rendertype_hologram.json`（1）、`shaders/post/{hologram,odamane,te_color_convolve,the_end}.json`（4）、`shaders/program/{aberration_distortion,hologram,odamane,rewind,te_color_convolve}` 的 `.fsh`+`.json`（10） |
| 粒子贴图 | 23 | `particle/rune0..rune10.png` + 对应 `_layer.png`（22）、`particle/white.png`（1） |
| GUI 贴图 | 2 | `textures/gui/bow_barrage.png`、`bow_cooldown.png`（HUD 改 `fill` 绘制） |
| 实体贴图 | 3 | `textures/entity/apollyon/apollyon2{,_glow}.png`（下界二阶段；移植端改名为 `apollyon_nether_second{,_glow}.png`，逐字节一致）、`textures/entity/player/uom_halo.png` |
| 音效 | 2 | `sounds/quietus_beam.ogg`、`sounds/ender_keeper/back.ogg`（详见 2.5） |
| 动画 | 1 | `player_animation/model.animation.json`（playerAnimator 玩家动画） |
| 内置资源包 | 2 | `gr_art_style_textures.zip`、`gr_old_textures.zip` |

---

## 5. 结论与修复顺序

### A. 必须补（原作有、移植端无，且影响可见表现）

1. `textures/ui/boss_bar/apollyon/old/boss_bar.png`（旧版亚波伦血条；若要支持旧样式）
2. `textures/particle/white.png`、`textures/particle/rune0..10(_layer).png`（若后续要还原符文粒子）
3. `textures/gui/bow_barrage.png`、`bow_cooldown.png`（当前 HUD 用 `fill` 绘制，是否补齐取决于是否要对齐原作 HUD 外观）
4. `textures/ui/icons.png`、`textures/ui/tab_items.png`（创造标签图标，纯观感）
5. `player_animation/model.animation.json` 对应的玩家动画（如需还原原作光环动作）
6. Fix 的 2 个音效事件：`quietus_beam`、`ender_keeper.back`（对应 `sounds/quietus_beam.ogg`、`sounds/ender_keeper/back.ogg`）

### B. 必须换（有图但与原作不一致）

按影响面排序：

1. ~~`textures/ui/boss_bar/ice_hermit/ice_boss_bar.png` — 原作 256×256，移植端 210×96~~ → **已替换为原作并同步 `IceHermitHud` UV，实机通过（见 6.0）**
2. ~~`textures/models/armor/apocalyptium_armor_layer_1/2.png` — 64×64 → 64×32 且 41%/14% 像素差~~ → **已决策「A 不动」**：这两张在双方都无人采样，天启实际走自定义模型 + `apocalyptium_custom.png`（双方逐字节相同 `3e8dce8e…`），画面已一致（见 7.5）
3. `textures/models/armor/spectre_darkmage_armor_layer_1/2.png` — 17%/9% 像素差 → **两张已替换为原作并通过实机验收（见 6.1）**；原记录中的 `spider_darkmage_armor_layer_1` 35.6% 差落在**无代码引用的死文件**上（`SPIDER_DARKMAGE` 走 128×128 单张 `spider_darkmage_armor_layer.png`），不计入剩余差异（见 7.1 注）
4. ~~6 张物品图标：`eternal_watch`、`broken_ender_keeper`、`eerie_axe`、`god_forging_scroll`、`the_needle`、`research/eden_scroll`（44%–65% 像素差，属重绘）~~ → 执行后：**4 张直替**（`eternal_watch`、`broken_ender_keeper`、`eerie_axe`、`the_needle`）、**1 张回滚自绘**（`eden_scroll`，原作同名图整张全透明）、`god_forging_scroll` 与原作逐字节相同**排除**，详见 7.6
5. ~~`textures/entity/apollyon/apollyon_nether{,_second}.png` — 与原作 Fix 的 `apollyon2.png` 不同（27.4%）~~ → **非差异：原记录对照对象错位。一阶段对应 Fix `apollyon.png`、二阶段对应 Fix `apollyon2.png`，两张均逐字节一致（见 6.3）**
6. `textures/ui/{noise,fade,lichen}.png` — 原作 640² / 877×523 / 1024×576，移植端统一降到 256×256，后期噪点/遮罩颗粒感不同
7. `textures/item/quietus_star.png.mcmeta` — `frames` 从 6 帧被改为 1 帧
8. `shaders/core/cosmic.*` — 与 Fix/原作的星空调制实现不同（体量 7810 B → 4385 B）

### C. 属于 1.21.1 格式差异，**不能直接照搬**

1. **粒子贴图必须单帧 sprite**：原作的 `textures/particle/snow.png` + `.mcmeta`（4 帧纵向动画）在 1.21.1 需拆成 `snow_0..3`，移植端做法正确。
2. **穿戴层命名**：1.21.1 的 `ArmorMaterial.Layer(id)` 解析 `textures/models/armor/<id>_layer_1.png` / `_layer_2.png`，因此原作单张 `spider_armor_layer.png` 必须复制成 `_layer_1/_2`；原作 `new_apocalyptium_armor_layer_1/2` 的 64×64 布局也不能直接沿用路径。
3. **模型加载器命名空间**：`forge:separate_transforms` → `neoforge:separate_transforms`（`valettein` 系列）；`forge:*` 谓词一律不可用。
4. **物品模型谓词**：1.21.1 已无 Forge `ItemProperties` 生态等价物之外的选择，`fragment` 谓词必须改 `custom_model_data`；`revelationfix:transformed` 必须改本模组命名空间。
5. **`assets/<ns>/items/` 目录不存在**：物品模型定义（`items/*.json`）是 1.21.2+ 才有，本工程 1.21.1 **不需要**，不要照搬 1.21.4 资料。
6. **Fix 的 post/program 后期链**：`hologram/odamane/te_color_convolve/the_end/rewind/aberration_distortion` 是 1.20.1 的 PostChain 写法，是否能在 1.21.1 直接编译需运行验证（uniform 命名 `DiffuseSampler` 等在 1.21.2 才变，1.21.1 理论兼容但仍需实测）。
7. **`obscure_tooltips` 的 3 个文件**属 1.20.1 联动格式，1.21.1 对应版本 API 不同，不能照搬。

### D. 可不处理（等价或死资源）

- 改名且逐像素一致：`ice_charm`、`apollyon_robe`、`spectre_darkmage_hat`→`helmet`、`apollyon_nether_glow`、`spider_armor_layer_1/2`。
- 重新编码、像素差 <8：`gungir_gui`、`transform/gungir_gui`。
- 裁掉未使用帧：`apocalyptium_ingot.png`（16×128→16×96，重叠区 0% 差异）。
- 原作自身就是死资源/死引用：`nameless_one/*`、`gungir_normal.json`、`fake_needle.json`、`heretic_servant_spawn_egg.json`、`maverick_servant_spawn_egg.json`、`ui/boss_bar.png`、`ui/boss_bar2.png`、`ui/nether.png`、`ui/icon.png`、`particle/trail.png`。
- 原作缺陷被移植端修正：`wind_gather.json`（原作 `textures: []`）。
- 移植端新增但**完全未被引用**的死资源（建议清理，不影响表现）：`item/bow_of_revelation.png`、`item/bow_of_revelation_pulling_0/1/2.png`、`item/valettein.png`、`item/ender_keeper_sword.png`、`item/dimensional_will.png`、`item/mystery_fragment.png`、`slot/empty_scroll_slot.png`。

### 建议修复顺序

1. ~~**冰霜隐士血条**（唯一"尺寸都不一样"的 BOSS 资源）+ 同步核对 `IceHermitHud` UV~~ → **已完成，实机通过（见 6.0）**。
2. ~~**天启护甲 / 幽魂暗法师护甲穿戴层**（尺寸 64×64→64×32 是结构性差异）~~ → **两部分均已关闭**：幽魂暗法师已替换并实机通过（见 6.1）；天启已决策「A 不动」，画面本就一致（见 7.5）。
3. **5 张物品图标直替**（纯贴图替换，零代码风险，收益最直观；清单与方案见 7.6）。
4. ~~**亚波伦下界本体**（确认 `ENABLE_NEW_NETHER_APOLLYON_TEXTURE` 的预期美术：原作 Fix 的 `apollyon2.png` 还是移植端自绘）~~ → **已核实为无差异（见 6.3），无需改动**。
5. **UI 三图 noise/fade/lichen**（会改变所有后期效果观感，建议放在着色器验证同一轮）。
6. **mcmeta 与小件**（`quietus_star` 帧、`curios_storage_crystal` 换行）。
7. **可选补齐**：旧版亚波伦血条、`bow_barrage/bow_cooldown`、rune/white 粒子、创造标签图标；以及评估是否移植 Fix 的两个内置资源包机制。
8. 每完成一项：替换前后各截一张实机图（背包图标 + 实体/护甲 + HUD），报告中记录"实际观测现象"，再进入下一项。

---

## 6. 实机验收状态

### 6.0 冰霜隐士血条（已通过）

- 原作 `textures/ui/boss_bar/ice_hermit/ice_boss_bar.png`（**256×256 / 6835 B**）已原样替换移植端原图（原为 210×96 重绘，重叠区 43.2%）。
- `IceHermitHud` 的 UV 与绘制尺寸已同步改为 256×256 贴图空间，不再按 210×96 拉伸。
- 实机确认通过（2026-12-19）：血条框体、填充比例、文字位置正常。第 3 节原"仍不同"的表述已按此订正。

### 6.1 幽魂暗法师帽子（已通过）

**结论：通过。** 该项从"必须补"移出，转入已验收。

证据：

- 验收构建：v3 产物 **16,358,468 B / SHA-256 `9f479f94…d01923`**。
- 三张贴图与 1.20.1 原作逐字节一致：
  - `textures/models/armor/spectre_darkmage_armor_layer_1.png` — `85952565…15EFC9`
  - `textures/models/armor/spectre_darkmage_armor_layer_2.png` — `4B993BCE…27D1C3`
  - `textures/models/armor/spectre_darkmage_hat.png` — `7924AC9E…06931839`
- 与 1.20.1 原作并排对照通过：
  - **帽形**：宽檐、高帽冠、前倾、冠顶缺角一致；
  - **颜色**：淡紫 `#C5B1D6`、深紫黑 `#342C44` 属原画的高光/暗部，不是 UV 串色（`top` 六个面的 UV 矩形逐一核对均为不透明原画；该贴图是独立 texture、不进图集，不存在邻居采样）；
  - **僵尸比例**：檐宽约为头宽 2.2–2.4 倍，一致；
  - 玩家与僵尸共有的 1 px 左偏为原作 `prepare` 中 `if (entity instanceof Player) offset -= 1` 的行为，非缺陷。
- 实现要点（v3）：`SpectreDarkmageHatModel`（UV 空间 64×64，5 处 texOffs 按反编译订正）；`DarkmageArmorItem#getArmorTexture` 仅 HEAD 槽返回 hat 贴图；`ClientSetup` 只给头盔注册 `IClientItemExtensions`；`ModelPartAccessor` 等价替代 endinglib 的 `AccessorModelPart`。

遗留（不影响本次通过）：

1. **幼年实体缺 0.5 缩放**：`renderToBuffer` 直绘 `hat2`，未走 `HumanoidModel` 的幼年缩放分支。
2. **村民 `LAYER_VILLAGER` 路径未验**：图层已注册，但引擎内暂无使用方（Goety 村民护甲路径未移植）。

### 6.2 腿/靴 64×32 layer 第三人称观感异常（已对照通过：原作实机一致，无需修改）

- **现象**（v3 移植端，第三人称）：全套穿戴时腿部与靴子呈**横向条纹的窄柱**，**两条腿轮廓分不开**，与 `spectre_darkmage_leggings` 物品图标不符。
- **槽位绑定核对**：材质 `ModArmorMaterials.SPECTRE_DARKMAGE` → `ArmorMaterial.Layer("spectre_darkmage_armor")`；`DarkmageArmorItem#getArmorTexture` 仅 HEAD 返回 `spectre_darkmage_hat.png`，其余返回 null（走默认层）；`ClientSetup` 只给头盔注册扩展。因此胸/靴 = `_layer_1`、腿 = `_layer_2`（leggings 走 `innerModel=true`），与原作一致。
- **UV 核对**：原版 64×32 人体护甲 UV 中，腿 block 为 `texOffs(0,16)` 的 16×16 区域，左右腿共用同一矩形（左腿 `mirror`）。该矩形内的画稿本身就是**横向绑带**：不透明率 36%（92/256），带子位于 v=20/21/23/25/27/28，v=22/24/26/29–31 为透明；`_layer_1` 的腿 block 同一 UV，画稿集中在下段 v=26–31（靴筒）。
- **原作实现对照**：原作层 id 同为 `goety_revelation:spectre_darkmage_armor`；`SpectreDarkmageArmor$1` 只覆写 `getHumanoidArmorModel`（HEAD → 帽子模型），`SpectreArmor` 未覆写 `getArmorTexture`；jar 内无腿/靴自定义模型（`SpiderArmorModel`/`SpiderDarkmageArmorModel` 仅用于蜘蛛套装）。

**原作 1.20.1 实机对照（2026-12-20，逐项一致）**

| 核对点 | 原作 1.20.1 实机 | v3 移植端 | 判定 |
|---|---|---|---|
| ① 条纹行位与透明缝 | 护腿背面 6×、侧面 12×：亮/暗横带交替，约 5–6 道带、3–4 处透明缝露出皮肤；带子高度与贴图 v=20/21/23/25/27/28 一一对应，缝在 v=22/24/26/29–31 | 同贴图同 UV，带与缝的行位逐行重合 | **一致** |
| ② 两腿轮廓/间距 | 全套背面静立与走动：两腿合并成一根窄柱，看不出左右分界（左右腿共用 UV 并镜像） | 同样合并为窄柱 | **一致** |
| ③ 靴筒 | 只穿靴侧面 4×：靴筒占小腿下段约 1/3，顶端一圈淡紫/灰边，下部深色包裹脚部 | 同位置、同配色分层 | **一致** |

对照图用途（原作 1.20.1 Forge 实机，9 张）：

| 图 | 用途 |
|---|---|
| 01 全套背面静立 | 全身剪影，确认两腿合并为窄柱、与上身衔接 |
| 02 全套背面走动 | 摆动时条纹是否随腿位移、是否出现撕裂/串色 |
| 03 全套侧面静立 | 侧面整体比例，确认腿宽与靴高 |
| 04 全套侧面 5× | 侧面条纹与靴筒衔接的放大参照 |
| 05 只穿护腿背面 | 排除胸/靴干扰，单独确认护腿覆盖范围 |
| 06 护腿背面腿部 6× | **主证据**：逐行核对护腿带子与透明缝行位 |
| 07 侧面腿部 12× | **主证据**：侧面单腿的带子数量、宽度、缝位置 |
| 08 只穿靴侧面 | 排除护腿干扰，单独确认靴筒高度 |
| 09 靴侧面 4× | 靴筒顶缘淡紫/灰边与脚部包裹形状 |

- **结论**：**原作实机对照一致，无需修改。**「窄柱 / 条纹 / 左右腿合并」= 绑带式画稿 + 左右腿共用 UV 镜像，原作同样如此；物品图标是独立的 16×16 精灵图，本就不由穿戴层贴图派生。
- **残留不确定**：`getArmorTexture` 返回 null 时 1.21.1 的回退路径未能静态确认（实机已证明胸/腿/靴能正常取到分层贴图，故不影响结论）；若后续想彻底消除歧义，可把非 HEAD 的返回值由 null 改为显式的 `layer.getTexture(innerModel)`（零视觉风险，未实施）。
- **关联**：第 5 节 B.3 的暗法师两张层贴图已按原作替换（见 6.1），本条不影响已通过的头盔项。

### 6.3 亚波伦下界本体（核实结论：无差异，原审计记录对照对象错位）

- **对象**：Fix 内置的下界形态亚波伦本体贴图（配置 `ENABLE_NEW_NETHER_APOLLYON_TEXTURE` 开启且实体 `isInNether()` 时生效），一阶段与二阶段各一张，另有对应发光层。
- **原作映射**（`revelationfix` 4.9 反编译 `ApostleRendererMixin`）：

  `<clinit>` 字段赋值（字节码逐条，非推断）：

  | 字段 | 常量 |
  |---|---|
  | `APOLLYON_TEXTURE` | `goety_revelation:textures/entity/apollyon/apollyon.png` |
  | `APOLLYON_TEXTURE_2` | `goety_revelation:textures/entity/apollyon/apollyon_second.png` |
  | `APOLLYON_NETHER_TEXTURE` | **`revelationfix:textures/entity/apollyon/apollyon.png`** |
  | `APOLLYON_NETHER_TEXTURE_2` | **`revelationfix:textures/entity/apollyon/apollyon2.png`** |
  | `MANBA_TEXTURE` / `_2` | `goety_revelation:.../manba_apollyon{,_second}.png` |

  `getTextureLocation0`（101 字节）分支顺序：manba 日 → `isInNether() && enableNewNetherApollyonTexture` → 否则主世界；每条分支内 `isSecondPhase()` 决定用 `_2` 还是基础版。
- **文件级比对**（`cmp` + SHA-256，全部逐字节一致）：

  | 移植端 | 原作对应 | 字节 | 结果 |
  |---|---|---:|---|
  | `apollyon_nether.png` | Fix `apollyon.png` | 4056 | **完全一致** |
  | `apollyon_nether_second.png` | Fix `apollyon2.png` | 4673 | **完全一致** |
  | `apollyon_nether_glow.png` | Fix `apollyon_glow.png` | 642 | 完全一致 |
  | `apollyon_nether_second_glow.png` | Fix `apollyon2_glow.png` | 642 | 完全一致（Fix 两份 glow 本就同字节） |

- **代码级比对**：移植端 `ApostleTextures.base/glow` 的判定顺序与上式一一对应（manba → 下界且开关开 → 主世界；二阶段取 `_second`），`ApostleRendererMixin` 在 `HEAD` 处把 `getTextureLocation` 结果替换为该值，与 Fix 一致。两侧均无自定义模型/几何，共用 Goety 的 `CultistModel`，render type 未改动。
- **原记录错因**：初版审计把移植端 `apollyon_nether.png` 直接对到 Fix `apollyon2.png`（二阶段图），漏看 `APOLLYON_NETHER_TEXTURE` 指向 `apollyon.png`，由此得出"移植端自绘、27.4% 差异"。实际上移植端两张都是原样改名，**0% 差异**。
- **结论**：**资产缺失 / 内容不一致 / 渲染代码差异 三类均不成立，无需改动。** 实机在下界看到的配色、发光层应与原作相同（未做下界实机对照，见下）。
- **明确未验**：未在 1.20.1 与 1.21.1 实机各拍一张下界亚波伦做并排；配置 `enable_new_nether_apollyon_texture` 移植端默认 `true`（已核），原作侧默认值未核；`isInNether()` 在两个版本的判定实现是否等价未核（若不等价，会表现为"该换图却没换"，与贴图本身无关）。

---

## 7. 剩余项与未验项

> 截至 2026-12-20。已完成项见第 6 节，本节只列**尚未关闭**的条目。

### 7.1 剩余差异：1 项等价替代 + 2 项缺失

| 类型 | 条目 | 原作对应 | 判定依据 | 影响范围 | 影响验收? |
|---|---|---|---|---|---|
| 等价替代 | `textures/entity/apollyon/apostle_aura.png`（移植端无此文件） | 主线 `goety_revelation:…/apostle_aura.png`，`060118a2096d215b` / 2110 B / 64×64 | 原作 Fix 类常量本身就指向 `goety:textures/entity/cultist/apostle_aura.png`，主线内同名文件是**未被引用的副本**；移植端直接复用 Goety 原件，取图路径与原作一致 | 使徒灵光 / 玩家无敌光环共 2 处观感 | 否 |
| 缺失 | `textures/ui/boss_bar/apollyon/old/boss_bar.png` | 主线 `e423c7fd47482b55` / 1409 B / 256×256 | 仅"旧版主世界亚波伦血条"使用，受 Fix 配置 `useOldApollyonBossbar` 控制，**默认 `false`**（`<clinit>` 中 `iconst_0`）；移植端 `BossBarApollyonMixin` 只实现 `boss_bar`、`boss_bar_simple`、`old/boss_bar_nether`，无旧样式分支 | 画面：旧样式血条皮肤；玩法 / 音效无影响 | 否（默认关闭，且该样式未实现） |
| 缺失 | `nameless_one/*`（整目录） | Fix jar 内目录 | 原作主线与 Fix 的全部 class 常量池均无引用，属原作死资源 | 无 | 否 |

- **等价替代的可见风险**：灵光贴图跟随 Goety 版本走。若 Goety 升级改了 `apostle_aura.png`，本模组观感会随之变化；要从主线 jar 取副本锁定外观也可，但会与"原作指向 Goety"的取图逻辑分叉。
- **注（死文件，不计入剩余差异）**：`textures/models/armor/spider_darkmage_armor_layer_1/2.png` 在移植端存在但**无任何代码/模型引用**（`SPIDER_DARKMAGE` 四槽统一返回 128×128 的 `spider_darkmage_armor_layer.png`），原审计记的 35.6% 差异落在这两个死文件上；`spider_armor_layer_1/2.png` 为逐像素一致的改名副本，可保留。

### 7.2 未验项汇总

| # | 条目 | 需实机 | 需 1.20.1 对照 | 需要用户做什么 | 验收方式 |
|---|---|---|---|---|---|
| 1 | 幼年实体戴帽（帽子模型缺 `HumanoidModel` 的 0.5 缩放） | 是 | 建议 | 给幼年僵尸/幼年村民戴头盔，第三人称拍 1 张 | 与 1.20.1 同场景并排截图 |
| 2 | 村民 `LAYER_VILLAGER` 路径 | 是 | 是 | 若引擎内有村民护甲路径，给村民戴头盔拍 1 张；若无使用方，回复"无路径"即可 | 截图，或确认"无使用方"后关闭 |
| 3 | `getArmorTexture` 返回 `null` 的回退路径 | 否（构建即可） | 否 | 授权把非 HEAD 改为显式 `layer.getTexture(innerModel)` | 构建后胸/腿/靴截图与当前一致 |
| 4 | 下界亚波伦实机并排 | 是 | 是 | 下界召唤亚波伦：一阶段正面、二阶段正面，两个版本各 2 张（共 4 张） | 并排截图看配色与发光层 |
| 5 | `isInNether()` 两版判定是否等价 | 否 | 否 | 提供 Goety 3.2.3 jar（或允许按 class 常量池比对） | 静态比对，输出"等价/差异点" |
| 6 | 帽子 `prepare` offset 绝对值（僵尸 `head` cube 宽 8 还是 10） | 可选 | 否 | 允许临时加一行调试日志，或按现有画面直接判定 | 日志读数 / 已通过画面即关闭 |
| 7 | F5 首帧"巨帽内壁"是否复现 | 是 | 否 | 复现时拍首帧或录 3 秒 | 视频/截图；不复现即关闭 |
| 8 | 6 张物品图标（`eternal_watch` 等） | 否 | 是 | 我方可直接替换；用户出背包截图 | **已关闭（2026-12-20 实机）**：怀表、破碎的末影守卫、针、怪异斧、伊甸卷轴全部正常显示，`eden_scroll` 为自绘紫色卷轴、无紫黑格；清单见 **7.6**（直替 4 / 回滚自绘 1 / 排除 1） |
| 9 | UI 三图 `noise` / `fade` / `lichen` 与 `shaders/core/cosmic.*` | 是 | 是 | 触发对应后期（终末仪式/亚波伦血条）各拍 1 张 | **资源与代码已落地；`movie` 链路已实机，`cosmic`/`noise` 仍未验**。三图已还原为原作字节（2026-12-20，纯资源）；`cosmic` 已按原作补全 11 sampler + 10 组 `cosmicuvs` 并保留程序化兜底（见 [cosmic补全方案](cosmic-原作补全-实现方案.md)）。`fade`/`lichen` 已用路径 A 在末地拍到：顶边黑边 72 px = 15.0%、6.1 s 相机在球内（中心压暗 −34%）、03/04 帧间 6.1% 像素变化（动态颗粒）；`Time=400` 解释了 16 s 仍有黑边；2.8 s 无球与底边黑边不对称仍待查（详见 [终末仪式命令搭建规格](终末仪式命令搭建规格.md) 第 7 节）。**该组截图顶部是原版「末影龙」血条，没有亚波伦**，故 cosmic/noise 仍无覆盖：`/summon goety:apostle` 与 `/summon goety_revelation:summon_apollyon`（含 `{Apollyon:1b}`）召来的使徒不带 `isApollyon` 标记，`BossBarApollyonMixin` 不画血条 → 测试条件不成立，**不是回归**；真实血条只在召唤使徒仪式命中 `summon_apollyon_random_value=100`（1/100）时出现，需已召唤存档补拍。**2026-12-20 与 1.20.1 并排比对（9 张 vs 5 张）**：顶边黑边 72 px=15.0% 一致；底边「只有中间黑」在 HUD 开时两边逐行黑占比完全相同（70/67/30/32/65/64%），HUD 关时原作上下对称 → 属 HUD，非缺陷；2.5/2.8/2.9 s 两边都无球；**6–9 s 不一致：移植端有球（中心压暗 34–60%），原作全程无球**，成因推断为原作球心来自祭坛包 `TheEndRitualEventPacket`、`block_shaking_entity` 不发自定义包，路径 A 只出黑边；`Time:400` 存活时长两边一致（移植端 16 s、原作 18/19 s 黑边仍在）。详见 [规格第 8 节](终末仪式命令搭建规格.md) |
| 10 | `quietus_star.png.mcmeta` 6 帧→1 帧 | 是 | 是 | 手持观察动画 | 截图/短视频 |
| 11 | JEI / Jade / EpicFight / Patchouli 运行时加载 | 是 | 否 | 按 **7.2-A 清单**一次启动跑完 | **通过**（2026-12-20）：4 模组加载、stdout 关键字 0；curios 标签与雕刻台 Jade 两处缺陷已修并通过；JEI 分类缺省与 EF 武器归类经核对与原作一致，非缺陷（见 7.2-A-4） |
| 12 | 32 个 ogg 的来源与听感 | 是 | 是 | 触发对应音效并对比听感 | 听感记录（无法用截图替代） |
| 13 | Fix 的 post/program 后期链能否在 1.21.1 编译运行 | 是（需构建） | 否 | 构建 + 触发一次后期 | 启动日志 + 画面截图 |
| 14 | 内置资源包 `gr_art_style_textures.zip` / `gr_old_textures.zip` 机制 | 否 | 否 | 决定是否移植 | 决策记录 |
| 15 | HUD 用 `fill` 而非原作 `bow_barrage` / `bow_cooldown` 贴图 | 否 | 是 | 决定是否对齐原作 HUD 外观 | 决策 + 截图 |
| 16 | 末影守卫剑自建渲染器、龙光近似实现、自定义稀有度未迁移（物品名颜色） | 是 | 是 | 各拍 1 张对照 | 并排截图 |
| 17 | `EdenScrollGlowDecorator` 在 GUI 内未见渲染 | 是 | 否 | 背包里看伊甸卷轴格子是否出现洋红脉动光环 | 截图；**实机现象与静态预期矛盾**：`ClientSetup#registerItemDecorations`（第 338 行）已为 `EDEN_SCROLL` 注册该装饰器，理论上 GUI 格子应有光环，实机在空底图状态下报告「图标完全消失」且未见光环。另注：装饰器配色为洋红 `#FF4FD8` 系，原作龙光为灰银 `#907F8492 → #00B6B6B6`。详见 7.6 |

**本轮已静态关闭**：原作 `enableNewNetherApollyonTexture` 默认值 = **`true`**（`ClientConfig.<clinit>` 为 `ldc "enableNewNetherApollyonTexture"` + `iconst_1` + `define(String,Z)`），与移植端默认值一致；同处读到 `useOldApollyonBossbar` 默认 `false`。

#### 7.2-A 四模组加载核验清单（#11 展开，一次启动跑完）

**0. 环境**：1.21.1 + NeoForge 21.1.265、Goety 3.2.3、Curios、goety_revelation 0.1.0、JEI 19.70.0.464、Jade 15.10.6、Patchouli 1.21.1-93、EpicFight 21.17.3.1（Tetra 非必需）。

**1. 启动与日志**（该实例 `latest.log` 不落盘，改用 stdout 重定向）

- 启动方式：`.\runClient.bat *> run_stdout.txt`（或启动器"导出日志"），全程不要关窗口。
- 必查关键字（**0 命中为通过**）：`Mixin apply failed`、`MixinApplyError`、`InvalidInjectionException`、`NoClassDefFoundError`、`ClassNotFoundException`、`Missing or unsupported mandatory dependencies`、`goetyrevelation.mixins.json`。
- 同时确认：日志 Mod List 中出现 4 个模组及版本号；能进入主菜单。

**2. 各模组操作与判据**

| 模组 | 操作 | 通过标准 |
|---|---|---|
| JEI | 物品列表搜索 `@goety_revelation` | 出现启示录物品条目，列表非空 |
| JEI | 搜 `apocalyptium_chestplate`（天启胸甲）→ 看配方 / 用途 | 显示合成配方页；"用途"可反查 |
| JEI | 搜 `halo_of_the_end`（终末之环） | **未佩戴时应故意不显示**（`IJEIInvisibleRitualResult` 隐藏），佩戴后出现；两种状态都记录 |
| Jade | 准星对准「符文反应堆」`rune_reactor` | 显示拥有者 / 结构完整度行，而非只有方块名 |
| Jade | 对准「符文雕刻台」，**先右键装入一个符文核心** | 显示「当前核心: 活力核心」；空台显示「当前核心: 空气」（原作行为，见 7.2-A-2） |
| Patchouli | 打开 Goety「黑之书」→ 世界 / 传闻分类 | 出现霜原、绯红教堂等启示录新增条目 |
| Patchouli | 黑之书 → 女巫酿造 → 催化剂 | 出现「反制法术」页（`BrewPatchouliPages` 注入成功） |
| EpicFight | 穿全套天启护甲，第三人称走动 / 挥剑 | 披风随骨骼摆动、无僵直，即 `WearableItemLayerMixin` 已生效 |
| EpicFight | 手持启示录武器挥砍 | **预期不会被识别为 EpicFight 武器类型**（移植端未注册任何 `WeaponCapability`），动作走默认——**不作为失败判据** |

**3. 截图清单（6 张）**：① Mods 列表含 4 个模组版本号；② JEI `@goety_revelation` 搜索结果；③ JEI 天启胸甲配方页；④ Jade 对准符文反应堆；⑤ Patchouli 黑之书新增条目 + 催化剂页；⑥ EpicFight 天启披风第三人称。

**4. 通过标准**：关键字 0 命中 + 上表 8 项全部符合预期 + 6 张截图齐全。

**5. 已知风险**

- `neoforge.mods.toml` 只声明了 `tetra`、`jei` 两个 optional 依赖，**`patchouli` / `epicfight` 未声明** → 加载顺序不保证；三者 mixin 由 `GoetyRevelationMixinPlugin` 按 modid 运行期门控，未装时整包跳过（属预期，不报错，也不会出现 `Mixin apply failed`）。
- Patchouli 注入依赖 Goety `goety:witches_brew` 内 `entries/brewing/catalysts.json` 路径；Goety 若改名，注入会**静默跳过**（书页数仍 118），只能以"催化剂页是否出现"判定，不能只看无报错。
- EpicFight `WearableItemLayer#renderLayer` 签名变动会触发 `@WrapMethod(require = 1)` 显式报错；因此"日志无注入错误"即可认为该 mixin 已 apply。
- 四模组同开建议 ≥4G 内存；JEI 首次进世界加载较慢，截图前等 5 秒。

#### 7.2-A-1 `halo_of_the_end` 装不进 head 槽 —— **移植漏项（数据）**

- **原作证据**：Fix jar `data/curios/tags/items/head.json` 为
  `{"replace": false, "values": ["goety_revelation:halo_of_the_end", "goety_revelation:apollyon_hat"]}`；
  主线 jar 同名文件为 `[ascension_halo, broken_halo, apollyon_hat]`。两者 `replace:false` 合并后共 4 项，**原作确实包含 `halo_of_the_end`**。
- **移植端现状**：`data/curios/tags/item/head.json` = `[ascension_halo, broken_halo, apollyon_hat]`，缺 `halo_of_the_end`。head 槽校验器是 `curios:tag`，因此该物品入槽被拒。
- **后果链**：`ATAHelper.hasOdamane()` = `CuriosFinder.hasCurio(entity, stack -> stack.getItem() instanceof OdamaneHaloItem)`，只查**已装备**饰品 → 恒 false → JEI 第二态、"时间停滞"、`OdamaneEvents` 全部能力、`BowOfRevelation`/`DeathPerformance`/`ApollyonEvents` 中的 odamane 分支均不可达。
- **最小改动（纯数据，0 行代码）**：`src/main/resources/data/curios/tags/item/head.json` 的 `values` 增加 `"goety_revelation:halo_of_the_end"`。
- **补齐后即可通**：`OdamaneHaloItem implements ICurioItem` 且 `SLOT = "head"`，入槽仅受标签校验；`hasOdamane` 遍历已装备饰品即可命中，无需改代码。
- **实机结果（2026-12-20）：全部通过**。`halo_of_the_end` 可入 head 槽；`dimensional_will` 进背槽；`the_needle` 进手槽；`eternal_watch` 进项链槽且 tooltip 显示「栏位: 项链」，放入护符槽时**物品跟随光标、槽保持空**（拒收）——与 `necklace.json` 含、`charm.json` 不含完全一致；JEI 两态符合预期（佩戴命中 1 条 / 未佩戴条目减少）。
- **闭环范围**：curios 四槽（head / back / hands / necklace）全部可放，charm 拒收行为正确。**7.2-A-1 无未验项。**
- **同处一并发现的标签错位**（同为数据，建议同一轮改完）：

| 槽 | 原作（Fix `data/curios/tags/items/*.json`） | 移植端 `data/curios/tags/item/*.json` |
|---|---|---|
| head | `halo_of_the_end`, `apollyon_hat`（+ 主线 3 项） | 缺 `halo_of_the_end` |
| back | `dimensional_will` | **文件不存在** |
| hands | `the_needle` | **文件不存在** |
| necklace | `eternal_watch` | **文件不存在** |
| charm | `gold_feather`, `amulet_of_slime`, `soul_of_obsidian`, `ice_charm` | 上述 4 项 **+ 多出** `dimensional_will`, `eternal_watch`, `the_needle` |

  即 3 件饰品被并入 charm，`back`/`hands`/`necklace` 三槽对启示录饰品不可用。1.21 目录为 `tags/item/`（单数），内容照抄原作的复数目录即可。

#### 7.2-A-2 `runestone_engraved_table` 无 Jade 行 —— **已修复，实机通过**

- **注册面已核，与原作一致**：UID 同为 `goety_revelation:runestone_id`；原作 `JadePlugin.registerClient` 用 `registerBlockComponent(RunestoneCoreProvider, RunestoneEngravedTableBlock.class)`，移植端同一调用、同一类、同一顺序（雕刻台先、反应堆后）。
- **原作的数据来源（字节码实证）**：`RunestoneCoreProvider` 虽 `implements IServerDataProvider`，但 `JadePlugin.register` **只注册了** `RuneReactorCoreProvider`（对 `RuneReactorBlockEntity`），**从未注册雕刻台的服务端数据**——普通方块没有 BlockEntity，Jade 的 `registerBlockDataProvider` 无法挂。因此原作 `appendTooltip` 的 `getServerData().getString("CoreName")` 分支在实机上永远走不到，**实际生效的就是方块状态分支**：`hasProperty(CORE)` → `getCore(core)` → `Component.translatable(item.getDescriptionId()).getString()`。
- **结论**：移植端「读 client blockstate」这一取数与原作等价，**不是根因**；`getCore(int)` 的 1–4 映射与 `getCore(Item)` 互为逆映射，也没错。唯一实质差异是移植端多了 `core <= 0` 提前 return（原作空台会输出「当前核心: Air」）。
- **判定**：属**收敛过头**。它在「非空台仍无行」时掩盖了判别信息——若状态真是 1，按现逻辑本应显示；既然没有，说明该次「装入 core1」很可能没有真正写回状态（手持物未被 `isCore` 识别，或台子处于 `IS_STRUCTURE_PLACED` 保护态等），而不是 provider 读错字段。
- **最小改动**（1 文件 / −4 +3 行）：`RunestoneCoreProvider#appendTooltip` 删去 `core <= 0` 提前 return，恢复原作「有 CORE 属性即输出一行」的语义（空台显示 Air），保留 `hasProperty` 守卫与取值逻辑不动。
- **备份**：`compare/jade-runestone-20261220/RunestoneCoreProvider.java.orig`（`7078197fb5518c44`）；改后 `d8de0e556e5a15e2`。
- **补丁**：`/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/jade-runestone-fix/jade-runestone-fix.patch`，SHA-256 `513887500b66788f…`，18 行，`git apply --check` 通过。
- **实机结果（2026-12-20，新包 `9ed2dc3f…` / 16,359,083 B / 1736 条目）：通过**。空台显示「当前核心: 空气」；装入 `goety:animation_core` 后显示「当前核心: 活力核心」；台面模型切到带核心版本；核心消耗 1 个；stdout 关键字全 0 命中。
- **上一轮 `/setblock …[core=1]` 为何没显示**：用户确认那次**右键从未触发**（输入注入问题），台子始终是空台，被 `core <= 0` 的提前 return 静默吞掉。该条记为**测试过程不确定**，不追。

- **归属**：Revelation 方块（`RunestoneEngravedTableBlock`，`CORE` 属性 0–4）。反应堆另有 `RuneReactorCoreProvider`（拥有者 / 结构完整度，走 BlockEntity + server data）。

#### 7.2-A-3 三项补测结果与原作核对

**① JEI 用途页 —— 已收口（与原作一致，非缺陷）**

- **实测**：`U`（用途）与 `R`（配方）都能出面板；分类只有 铁砧 / 砂轮 / 锻造台 / 物品标签；「锻造台」页签点不动（注入点击被容器吃掉）。
- **原作核对**：主 jar 内 **没有任何 JEI 类**；Fix 的 `JeiPlugin`（`@JeiPlugin`，uid `revelationfix:jei_plugin`）经字节码核对只做三件事——注册 **1 个分类** `TetraDarkIngotHammerRecipeCategory`（RecipeType `goety_revelation:dark_ingot_hammer`）、注册 1 个催化剂 `tetra:hammer_base`、按键遍历加 `.guide` 物品信息页。**从未为 `equipment_appearance` 注册分类**。
- `equipment_appearance` 由 Fix `ModRecipeSerializers` 定义，序列化器不是 `minecraft:smithing_transform`；JEI 的锻造台分类按 RecipeType 绑定，只收原版 smithing_recipe → 天启胸甲升变配方在原作 JEI 里同样不出现在任何页签。
- **结论**：与原作一致，**不是缺陷**，记为测试缺口并收口。移植端 `RevelationJeiPlugin` 也确认只注册 `TetraDarkIngotHammerRecipeCategory`（且仅在 Tetra 加载时）。
- **附带静态差异（新发现，未列入本轮修复）**：原作 `registerRecipes` 遍历全部 `ModItems`，给存在 `<descId>.guide` 语言键的物品加 JEI 信息页；移植端只对 Tetra 锤加。是否补齐取决于是否有对应 `.guide` 语言键，属可选优化。

**② 末影守卫剑被 EF 识别 —— 原假设错误，非缺陷**

- **实测**：tooltip 显示 `One Handed` 与整套 EF 数值，说明 EF 已归类该武器；原地「未被识别为 EpicFight 武器」的判据不成立，已作废。
- **静态核对**：主 jar、Fix、移植端**三处均无 `WeaponCapability` 注册**（常量池 0 命中）；Fix 的 epicfight 包只有披风相关类（`ApocalyptiumArmorMeshBaker`、`EpicFightCapeCollisionGeometry` 等），不含武器能力。
- **结论**：归类由 EF 自身按物品类型/属性自动完成，**两边机制一致，不是移植缺陷**。
- **差异边界**：原作是 1.20.1 时代的 EF（Fix 4.9 依赖），移植端为 21.17.3.1，自动归类的规则与数值可能不同，因此只能确认「均由 EF 自动生成、模组不显式注册」，不能逐项对拍数值。

**③ Patchouli 催化剂末页 —— 实机通过**

- 全书 **118 页**，末页为「反制法术」催化剂页；与三份 `catalysts.json`（zh_cn / en_us / ja_jp 均 118 页、末页 `type=goety:catalyst`、`recipe=effect.goety_revelation.counterspell`）静态一致；运行期注入按 `(type, recipe)` 去重，无重复页。

#### 7.2-A-4 四模组核验最终状态

| 层面 | 结论 |
|---|---|
| **产品缺陷** | **0 项**。三处均已闭环：curios 标签漏项（7.2-A-1）已修并通过；雕刻台 Jade「收敛过头」（7.2-A-2）已修并通过；JEI 无启示录分类与 EF 武器归类均为**与原作一致**，非缺陷 |
| 加载 | 通过：4 模组全部加载，stdout 无 mixin / ClassNotFound / 依赖缺失关键字 |
| 已实机验证 | JEI 物品列表 / 配方 / 用途三态、Jade 反应堆（拥有者 / 结构完整度）+ 雕刻台（空台「空气」/ 装核心「活力核心」）、Patchouli 黑之书新增条目、催化剂 118 页末页、EF 披风摆动与武器归类（tooltip `One Handed`） |
| **测试缺口** | **0 项**（原 3 项已全部收口；JEI 缺启示录分类属原作行为） |
| 未验 | **无**（`eternal_watch` 项链槽已于 2026-12-20 通过，见 7.2-A-1） |
| 测试过程不确定（不追） | 上一轮 `/setblock …[core=1]` 未显示，实为右键从未触发导致空台；与产品无关 |

**测试环境限制（记录备查，非产品问题）**

| 限制 | 表现 | 应对 |
|---|---|---|
| PostMessage 鼠标注入 | 仅在 GUI 内有效，游戏内世界交互收不到 | 世界内交互一律改用键盘键位 |
| 真实输入需窗口前置 | 窗口失焦时注入按键被吞 | 截图/操作前先点一次窗口置前 |
| `G` 与 `curios.open` 冲突 | 开书/开饰品栏抢同一键 | 临时改 `key.curios.open` 或改用其它键 |
| `F` 与 `swapOffhand` 冲突 | 攻击键按 F 会顺带换副手 | 临时改 `key.swapOffhand` |
| `use` 最终改用 `E` | 右击注入失效后的替代键 | `options.txt` 中 `key_key.use` 改为 E 对应的键码 |

**测试世界环境注记**：该测试世界**未开作弊**，`/give` 不可用——物品需从创造模式搜索页取；Curios 面板需在生存式 `InventoryScreen` 中按 `G` 打开（与上表 `G` 冲突项同一按键，操作前先确认 `key.curios.open`）。项链槽验证即在此条件下完成（包 `9ed2dc3f`，测毕配置已还原）。

### 7.3 建议顺序

**第一档：影响验收（先决策 / 先跑通）**

1. **[第一项·已通过]** JEI / Jade / EpicFight / Patchouli 加载验证 —— 2026-12-20 通过，产品缺陷 0、测试缺口 0、未验 0（结果与两处原作核对见 7.2-A-3、状态汇总见 7.2-A-4）。
2. **[已通过]** 6 张物品图标（零代码、纯资源）：4 张直替 + `eden_scroll` 回滚自绘 + `god_forging_scroll` 排除，见 7.6。2026-12-20 实机确认 5 张全部正常显示、无紫黑格，**关闭**。
3. **[资源/代码已就绪；`fade`/`lichen` 已有实机画面，`cosmic`/`noise` 仍卡测试条件]** UI 三图 `noise`/`fade`/`lichen` 已还原为原作字节（纯资源、零构建）；`cosmic` 已按原作补全（11 sampler + 10 组 `cosmicuvs` + 程序化兜底），需构建后验证。`fade`/`lichen` 已用路径 A 在末地拍到（顶边黑边 15.0%、球内冻结层、动态颗粒，见 [规格第 7 节](终末仪式命令搭建规格.md)）。**`cosmic`/`noise` 的卡点是测试条件**：该组截图顶部是原版末影龙血条；`/summon` 召来的使徒没有 `isApollyon` 标记，亚波伦血条不出现；需已召唤亚波伦的存档（或召唤仪式 1/100）才能补拍。`fade`/`lichen` 若要声称「与原作一致」，还需 1.20.1 同机位并排图（1.20.1 命令见规格 2.1）。
4. ~~天启护甲层 A / B / C 决策~~ → **已决策「A 不动」，不再是前置项**（见 7.5）。

**第二档：影响观感**

5. **[串行，同一次启动拍完]** 幼年实体戴帽 + 村民路径（7.2#1、#2）。验收：截图对照。
6. **[串行，需切维度]** 下界亚波伦并排（7.2#4）。验收：4 张并排。
7. **[可按序]** `quietus_star` 帧、HUD 贴图决策、末影守卫剑/龙光/稀有度（7.2#10、#15、#16）。验收：截图 + 决策记录。
8. **[可与 7 并行]** 音效听感（7.2#12）。验收：听感记录。

**第三档：纯核实（不改变画面）**

9. `isInNether()` 等价性（需 Goety jar）、`getArmorTexture` 回退硬化、`spider_darkmage_armor_layer_1/2` 死文件清理决策、僵尸 offset 读数、F5 首帧复现（7.2#5、#3、7.1 注、#6、#7）。验收：静态结论 / 构建后截图不变 / 决策记录。

**串行约束说明**：当前**无硬前置**（原「天启决策」已消解，见 7.5）；UI 三图与 `cosmic` 必须同一轮（都改后期观感，分开验无法归因）；下界亚波伦必须独占一轮（要切维度）。其余均可并行。

### 7.4 本次审计未覆盖的范围

- 除第 6 节已完成的实机项外，其余"视觉差异"结论来自像素/哈希比对，不等同于实机观感；第 7.2 节列出了仍未做运行时验证的条目。
- `assets/goety` 帕秋莉手册的 `icon`/`item` 物品 id 是否全部注册（属数据侧审计，建议单独一轮）。
- 音效文件的听感差异（32 个 ogg 仅比对存在性，未比对来源）。
- 实体几何模型（`client/model/*` Java 类）与原作的逐骨骼对比，不在本次 assets 范围内。

### 7.5 天启护甲层：A / B / C 是三选一方案，不是三件事

同一项待定的三个**互斥**选项（改不改 `apocalyptium_armor_layer_1/2.png`）：

| 方案 | 做法 | 涉及文件 | 结果 |
|---|---|---|---|
| **A（已选）** | 不动，保留移植端现有 64×32 图 | `apocalyptium_armor_layer_1.png`（`d2cf9f5e…` / 498 B / 64×32）、`_2`（`d027fe8f…` / 302 B / 64×32） | 文件与原作不同，**画面一致** |
| B | 整张换成原作 64×64 | 原作 `new_apocalyptium_armor_layer_1.png`（`cbc12dd9…` / 2233 B / 64×64）、`_2`（`c74c5483…` / 971 B / 64×64） | 文件级一致；同目录出现「模型按 64×32 用、文件却是 64×64」的隐患 |
| C | 取原作上半张裁成 64×32 再换 | 同上，输出 64×32 | 尺寸统一；视觉与 B 等价 |

- **三者画面等价的原因**：这两张 layer 在**双方都无人采样**。天启走 `ApocalyptiumArmorModel`（`LayerDefinition.create(mesh, 128, 64)`），`getArmorTexture` 恒返回 `apocalyptium_custom.png`（双方 `3e8dce8e…` 逐字节相同）；EpicFight 披风链只处理 CHEST，`ArmorRenderContext.chestTexture` 最终仍取 custom.png，不读 layer 文件。
- 因此 A 的判定是「文件不同、表现相同」，归入 **5.D 可不处理**，不是待办项。
- **决策时间**：2026-12-19（上一轮「按 A 收尾，天启两张不动」）。7.3 曾把它列为「唯一硬前置」，属笔误，本轮已订正为「已决策」，7.3 的第一项改为 JEI / Jade / EpicFight / Patchouli 加载验证。

### 7.6 6 张物品图标：4 张直替 + 1 张回滚自绘 + 1 张逐字节一致

**逐张核对**（移植端路径 → 原作模型实际引用的路径；差值为 16×16 逐像素「任一通道不同」的比例）

| 物品 id | 移植端图标（字节 / SHA-256 前 16） | 原作图标（字节 / SHA-256 前 16） | 像素差 | 判定 |
|---|---|---|---|---|
| `goety_revelation:eternal_watch` | `textures/item/eternal_watch.png` 225 B `289c0b73b22f011b` | `textures/item/curio/eternal_watch.png` 526 B `de65e3dd7d977ccf` | **65.2%** | 可直替 |
| `goety_revelation:broken_ender_keeper` | `textures/item/broken_ender_keeper.png` 300 B `2ca61368cfdc0354` | `textures/item/combat/broken_ender_keeper.png` 477 B `984dd95ec1cbfd82` | **56.2%** | 可直替 |
| `goety_revelation:eerie_axe` | `textures/item/eerie_axe.png` 291 B `08f59fb8d3b8cef5` | `textures/item/tool/eerie_axe.png` 509 B `ffe5dc20022d5ba7` | **44.1%** | 可直替 |
| `goety_revelation:the_needle` | `textures/item/the_needle.png` 157 B `e24341ed142af42f` | `textures/item/curio/needle.png` 449 B `1e6ef57703f2ad2b` | **44.1%** | 可直替（原作文件名是 `needle.png`） |
| `goety_revelation:eden_scroll` | `textures/item/research/eden_scroll.png` 220 B `a2e82457f572daa9` | 同路径 126 B `5016a323018f09e2`（**256 px 全透明，最大 alpha 0**） | 43.8% | **回滚自绘**：原作是空底图，直替后图标消失，见下方说明 |
| `goety_revelation:god_forging_scroll` | `textures/item/research/god_forging_scroll.png` 347 B `ccb3372e482a3034` | 同路径 347 B `ccb3372e482a3034` | **0%** | **逐字节相同，排除** |

- 原作 6 张均有同名/同路径文件，但 `eden_scroll` 那张是**空图**（见下），因此实际**直替 4 张、回滚自绘 1 张**，没有需要新绘的素材（新绘 M = 0）。
- `god_forging_scroll` 需注意：原作另有一张 `textures/item/curio/god_forging_scroll.png`（453 B），但原作 `models/item/god_forging_scroll.json` 的 `layer0` 指向 `research/`，`curio/` 那张是**死资源**；移植端与 `research/` 版本一致，判定正确，不要误换成 `curio/` 那张。
- **移植端图标来源**：`eternal_watch`、`broken_ender_keeper`、`eerie_axe`、`the_needle` 4 张为**同母题自绘**——与原作不是同一画稿，且移植端把原作的分类子目录（`curio/` `combat/` `tool/`）拍平到 `textures/item/` 根下，字节数普遍更小、笔触更简（差值 44.1%–65.2%）。不是占位图，也不是旧版残留。`eden_scroll` 的自绘画稿同样属移植端原创，见执行结果。

**汇总：直替 4 张 / 回滚自绘 1 张 / 逐字节一致排除 1 张。**

**`eden_scroll` 为何不能直替（静态核查结论）**

- 原作 `textures/item/research/eden_scroll.png`：16×16 / 126 B / `5016a323…80b309`，解码后 256 个像素 **RGBA 全为 0**（非透明像素 0、最大 alpha 0），既不是低 alpha，也不是「有 RGB 但 alpha 被清空」。
- 原作 `models/item/eden_scroll.json` 只有 `layer0` = `goety_revelation:item/research/eden_scroll`，没有 `layer1`；Fix jar **不覆盖**该模型与贴图；全 jar 搜索 `eden` 再无第二张物品贴图 → **基准没找错**。
- 原作可见效果来自 EndingLibrary：`EdenResearchScrollItem implements IDragonLightRendererItem`，`enableDragonLightRenderer` 字节码为 `iconst_1; ireturn`（恒 true），起止色 `#907F8492` → `#00B6B6B6`；同类接口也被 `SpiderDarkmageArmor`、`SpectreDarkmageArmor`（贴图可见）实现，说明它是**叠加在画稿上的光晕**，不是贴图来源。对照：`GodForgingResearchScrollItem` 不实现该接口，其贴图 347 B / 138 个不透明像素，可见。
- 结论：**原作 base 画稿全透明，等于「空底图 + 龙光」**；移植端没有 EndingLibrary，改用自绘卷轴图案作为可见载体，**属有意补绘**，不是移植差错。若照抄空图，背包/JEI/创造栏里该物品将没有任何可辨画稿。

**执行结果（2026-12-20）**

- **4 张直替**：`eternal_watch`（`de65e3dd…`）、`broken_ender_keeper`（`984dd95e…`）、`eerie_axe`（`ffe5dc20…`）、`the_needle`（`1e6ef577…`），均为原作字节，**路径未变、`models/item/*.json` 一个未改**，尺寸 16×16。
- **1 张回滚**：`eden_scroll.png` 恢复为移植端自绘 220 B `a2e82457f572daa91561a20abddf17dd2f4c042814c2497fc54be4e8723ebd65`。
- 备份：直替前的 5 张旧图在 `compare/item-icons-20261220`（含 `SHA256SUMS.txt`）；回滚前被临时换上的 126 B 原作空图另存于 `compare/eden-scroll-rollback-20261220/eden_scroll.png.orig-126B`（`5016a323…80b309`），并附 `SHA256SUMS.txt`。
- 补丁：`/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/item-icons-fix/item-icons-fix.patch`（`f9239deb25151609…`，96 行 / 5 个二进制 PNG）覆盖「4 张直替 + `eden_scroll` 换 126 B 空图」，**其中 `eden_scroll` 部分已被本轮回滚覆盖**，不可再整体套用；回滚补丁见 `…/eden-scroll-rollback/eden-scroll-rollback.patch`（SHA-256 `2af5e04f42b0680f35466e19c3835bcce0720861013962bf4620b81203161668`，12 行 / 1 个二进制 PNG），在含 126 B 空图的树上 `git apply --check` 通过，apply 后回落到 `a2e82457…3ebd65` / 220 B。
- `god_forging_scroll.png` **未动**（与原作 `research/` 版本逐字节一致 `ccb3372e482a3034…`）。
- **尺寸确认**：直替 4 张与回滚图**均为 16×16**，无尺寸变化；不存在非 16×16 需单独标注的情况。
- **实机验证（2026-12-20）**：5 张全部通过 —— `eternal_watch`（怀表）、`broken_ender_keeper`（破碎的末影守卫）、`the_needle`（针）、`eerie_axe`（怪异斧）与原作字节一致且显示正常；`eden_scroll` 显示为自绘紫色卷轴，**无紫黑格**（确认回滚自绘是正确的处置）。本项关闭。
- 未验：无（本项已完成）；构建与整包回归另算。
- **本轮新暴露的独立待办**（不属本项修复范围，已列入 7.2 #17）：`ClientSetup#registerItemDecorations` 已为 `EDEN_SCROLL` 注册 `EdenScrollGlowDecorator`，静态上 GUI 格子应有洋红脉动光环；实机在空底图状态下报告「图标完全消失」且未见光环，**实机现象与静态预期矛盾**，需单独核查装饰器是否生效、以及洋红配色与原作灰银龙光的偏差。

**可见界面**：6 张图标均出现在 **背包/快捷栏格子、JEI 物品列表与配方页、创造模式物品栏（搜索页与标签页）**；`broken_ender_keeper`、`eerie_axe` 为 `item/handheld` 模型，**手持时第一/第三人称**也用这张图；`eternal_watch`（项链槽）与 `the_needle`（手部槽）另在 **Curios 面板格子**与 tooltip 中显示；两张 scroll 另在**研究台/JEI 用途页**中出现。

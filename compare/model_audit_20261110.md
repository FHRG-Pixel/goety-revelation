# 全量模型审计：GoetyRevelation 2.3.5（含 RevelationFix 4.8）vs 1.21.1 NeoForge 移植

- 日期：2026-11-10
- 性质：**只读审计**。未修改原作、未修改移植资源/代码。
- 原作：
  - 外层 `C:\Users\1\Downloads\GoetyRevelation-2.3.5.jar`（内容包，资产为主）
  - 内嵌 `META-INF/jarjar/[Forge]RevelationFix-1.20.1-4.8.jar`（RF，代码 + 部分资产）
  - 工作解包：`_modelaudit\orig_gr`、`_modelaudit\orig_rf`
- 移植：`goety-revelation\src\main\resources`（解包副本 `_modelaudit\port`）
- 方法：jar 条目枚举 → 模型 JSON 规范化逐字段比对（parent / textures / elements / display 七槽位）→ 贴图存在性、尺寸、`.mcmeta`、PNG 像素差 → 渲染器与 `IClientItemExtensions`/BER/ItemProperties 代码核对。
- 与上一轮文档的关系：物品/方块/实体数量以 `full_content_audit_20261110.md` 为准；本轮补的是“显示层”。

## 证据等级

| 级别 | 含义 |
|---|---|
| A | 资源原文/JSON 字段/PNG 像素直接对账，或代码常量直接读到 |
| B | 渲染器/模型类存在且调用链可读，但未在游戏内逐角度实测 |
| C | 仅能确认“有此资源”，无法确认实际显示 |

---

## 1. 总览（按类统计）

| 类别 | 原作 | 移植 | 差异条数 | 结论 |
|---|---:|---:|---:|---|
| 物品模型 JSON（`goety_revelation`） | 109 | 106 | 25（其中真实变换差异 1） | 覆盖；1 处手持缩放不同 |
| 物品模型 JSON（`goety` 焦点覆盖） | 14 | 0 | 14 | **整组缺失**（升天光环改变聚晶外观） |
| 物品贴图 PNG | 114 | 116 | 3 同名内容不同 + 6 重命名重绘 + 1 动画丢失 | 引用全部可解析，有外观差 |
| 方块模型 JSON | 11 | 11 | 0 | 完全一致（规范化 JSON 相等） |
| `blockstates` | 2 | 2 | 0 | 完全一致 |
| 方块贴图 PNG | 13 | 13 | 0 | 完全一致 |
| 方块实体渲染器（BER） | 1 | 0 | 1 | **缺失**，反应堆插入物不显示 |
| 实体类型 | 22 | 22 | 1（`fake_speller`→`reactor_caster`） | 已在本轮前的全量清点确认 |
| 实体渲染器注册 | 22 | 22 | 6 处实现路径不同 | 见 §4 |
| 实体贴图 PNG | 76（GR 33 + RF 43） | 49 | 2 处替换 | 冰系列一致；冰川墙/终末之环不同 |
| 自定义装备/饰品模型类 | 8 | 3 | 5 | 见 §5 |
| `.mcmeta` | 8 | 6 | 2（均为无害） | 原作那 2 个本身贴在 16×16 上，动画无效 |

---

## 2. 物品模型 · 手持（第一/第三人称、左右手、display 七槽位）

### 2.1 有 `display` 的 3D 物品模型（9 个，逐槽位比对）

| 模型 | 原作 | 移植 | 结论 |
|---|---|---|---|
| `base_bow` | 有 display | 同值 | 一致（A） |
| `dimensional_will` | 有 display | 同值 | 一致（A） |
| `ender_keeper_sword_normal` → 移植 `ender_keeper_sword` | 有 display | **缩放/位移减半** | **变换不同**（A） |
| `frostbloom_staff` | 有 display | 同值 | 一致（A） |
| `gungnir_normal` | 有 display | 同值 | 一致（A） |
| `transform/gungnir_normal` | 有 display | 同值 | 一致（A） |
| `valettein_normal` | 有 display | 同值 | 一致（A） |
| `transform/valettein_normal` | 有 display | 同值 | 一致（A） |
| `gungir_normal`（原作拼写错误的历史文件） | 有 display，无引用 | 无 | 原作死资源，无影响 |

其余 3D 武器（`eerie_axe`、`broken_ender_keeper`）走 `item/handheld` 父模型，`display` 由父模型提供；两侧父模型均指向 `minecraft:item/handheld`，等价。

### 2.2 唯一真实数值差异：末影守卫剑手持

| 槽位 | 原作 `ender_keeper_sword_normal.json` | 移植 `ender_keeper_sword.json` |
|---|---|---|
| `thirdperson_righthand` | t=`[4,-7,7]` s=`[0.5,0.5,0.5]` | t=`[2,-3,4]` s=`[0.25,0.25,0.25]` |
| `thirdperson_lefthand` | t=`[-4,-7,7]` s=`[0.5,0.5,0.5]` | t=`[-2,-3,4]` s=`[0.25,0.25,0.25]` |
| `firstperson_righthand` | t=`[9,-8,-3]` s=`[0.5,0.5,0.5]` | t=`[5,-4,-2]` s=`[0.25,0.25,0.25]` |
| `firstperson_lefthand` | t=`[1,-8,-3]` s=`[0.5,0.5,0.5]` | t=`[1,-4,-2]` s=`[0.25,0.25,0.25]` |
| `head` | s=`[0,0,0]`（隐藏） | s=`[0,0,0]` |

- 两侧几何是同一套 Java `KeeperSwordItemModel`（`addBox` 数值序列逐一相同）。
- 移植渲染器 [KeeperSwordItemRenderer.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/client/render/KeeperSwordItemRenderer.java#L64-L75) 直接 `renderToBuffer`，没有再乘任何缩放。
- 因此**若原作 0.5 是有效值，移植剑在手中/第一人称会只有一半大小，位置也更贴近手**。不排除移植作者为补偿 1.21 `builtin/entity` 变换差异而下调的可能，需实机确认（标记 B）。
- 原作走 `forge:separate_transforms`（base=`_normal` + gui=`_gui`），移植改成 `builtin/entity` 单模型 + 渲染器内区分 GUI；渲染路径不同，但 display 槽位仍由 ItemRenderer 应用。

### 2.3 弓的拉弓槽位

- 原作 `bow_of_revelation.json` 的 overrides：`pulling=1`、`pull=0.5`、`pull=3.5`。
- 移植 [ClientSetup.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/client/ClientSetup.java#L122-L138) 注册同名的 `pulling`/`pull`，阈值一致。
- 但原作 RF 的 `pull` 属性在 `time>2 且未戴升天光环/终末之环` 时**钳制为 2.0**，导致普通玩家永远到不了 3.5 → 原作其实看不到 `pulling_full` 模型；移植返回真实拉弓秒数，3.5s 后会显示满弓模型。属**行为等价性差异（移植更“正常”）**，玩家可见但轻微（B）。
- 原作 `bow_of_revelation_pulling_full_icon.json` 引用的 `item/combat/bow_of_revelation_full_icon` 在原作两个 jar 内都不存在（原作自身坏资源），移植未复制，无影响。

---

## 3. 物品模型 · 非手持（GUI/展示框/掉落物/盔甲架）

- 98 个 2D `item/generated`/`item/handheld` 模型：两侧 parent、textures 键与路径语义一致，**GUI 图标、展示框（fixed）、掉落物（ground）走同一父模型变换，等价**（A）。
- 3D 物品的 `gui`/`ground`/`fixed` 槽位：除末影守卫剑外全部同值；守卫剑两侧都未定义 `gui/ground/fixed`，都使用默认变换（A）。
- 26 个模型存在“路径改写但语义等价”的差异（`minecraft:item/generated` 显式命名空间、纹理目录 `curio/`→`item/` 等），逐项已核对，不构成显示差（A）。
- 例外（真实差异）：见 §6 的图标重绘清单。

### 3.1 模型集合差

原作独有 8 个：
| 文件 | 性质 | 影响 |
|---|---|---|
| `bow_of_revelation_pulling_full_icon.json` | 原作引用缺失贴图，死模型 | 无 |
| `ender_keeper_sword_normal.json` | 被移植 Java 模型 + `builtin/entity` 取代 | 仅变换差见 §2.2 |
| `fake_needle.json` | 引用不存在的 `item/combat/needle`，死模型 | 无 |
| `gungir_normal.json` | 拼写错误的历史死文件 | 无 |
| `heretic_servant_spawn_egg.json` / `maverick_servant_spawn_egg.json` | 原作未注册对应实体，死资源 | 无 |
| `mystery_fragment_1.json` | 移植把变体重编号为 `_2.._4` | 等价（见 §7） |
| `transform/gungnir.json` | 移植改用渲染器直接取 `transform/gungnir_normal`+`_gui` | 等价 |

移植新增 5 个：`apollyon_staff`、`bow_of_revelation_icon`、`bow_of_revelation_held`、`gungnir_transformed`、`mystery_fragment_4`（拆分/重编号，均服务于等价实现）。

---

## 4. 方块、方块实体与渲染类型

### 4.1 方块模型与 blockstate

| 项目 | 原作 | 移植 | 结论 |
|---|---|---|---|
| `rune_reactor` blockstate | 1 | 1 | 规范化 JSON 完全相等（A） |
| `runestone_engraved_table` blockstate | 1 | 1 | 完全相等（A） |
| 方块模型（reactor 6 + table 5） | 11 | 11 | 全部逐字段相等（A） |
| 方块贴图 | 13 | 13 | 全部 MD5 相同（A） |
| 渲染类型（cutout/translucent） | 未显式设置 | 未显式设置 | 一致：两侧都用默认 solid（A） |

### 4.2 方块实体渲染器（**缺失，玩家可见**）

- 原作：`RuneReactorBlockEntity` 有 BER `RuneReactorBERenderer#render`，把反应堆内“插入物”以 `ItemDisplayContext.GROUND` 悬浮在方块上方，带上下浮动 + 旋转。
- 移植：全仓库 `registerBlockEntityRenderer` / `BlockEntityRenderer` **零命中**；`RuneReactorBlockEntity` 仍保存 `insertItem`，但世界中无任何渲染。
- 影响：**放入反应堆的核心/物品在方块上方不可见**（只剩方块本体）。属于“无平台悬浮类模型”中唯一被完全漏掉的实现。

---

## 5. 实体模型与渲染路径

### 5.1 渲染器映射（22/22 均有注册）

| 实体 | 原作渲染 | 移植渲染 | 结论 |
|---|---|---|---|
| `summon_apollyon` | `SummonApostleRenderer` + RF `ApostleRendererMixin` 换 `apollyon*.png` | 同为 Goety 渲染器 + 同名 mixin | 贴图与 GR 原作逐字节相同（A）；RF 内另有一份旧贴图，属原作自身覆盖冲突 |
| `phantom_servant` | 内容包 `PhantomServantRenderer`（原版 phantom 贴图） | 同名实现，原版 phantom 贴图 | 一致（A） |
| `wither_servant` | 内容包 `WitherServantRenderer`（原版 wither 贴图） | 同名实现 | 一致（A） |
| `apostle_servant` | Goety `ApostleRenderer` | Goety `ApostleRenderer` 子类适配 | 一致（B） |
| `ice_hermit` | `IceHermitEntityRenderer` + 同贴图 | 同 | 贴图 MD5 相同（A） |
| `hermit_ice_beam` | 自定义双层冰柱 + `ice_hermit/beacon_beam.png` + 自定义 shader | 自定义冰柱 + 同贴图，**无 shader** | 贴图一致、着色不同（B） |
| `hermit_ice_beam_warning` | 自定义警示 | 同 | 基本一致（B） |
| `hermit_ice_spike` | Goety `IceSpikeRenderer`（3D 冰刺） | **`ThrownItemRenderer`（渲染物品图标）** | **显示不同**（A） |
| `hermit_ice_storm` | Goety `IceStormRenderer` | 复用同渲染器 | 一致（B） |
| `hermit_hail_cloud` | Goety `TrapRenderer` | **`NoopRenderer`（只留粒子）** | **显示不同**（A） |
| `hermit_ice_chunk` | Goety `IceChunkRenderer` | 复用同渲染器 | 一致（B） |
| `hermit_glacial_wall` | RF `HermitGlacialWallRenderer` + RF 专属 `glacial_wall*.png`/锁链 | Goety `GlacialWallRenderer` + Goety 贴图 | **贴图不同**（A，同尺寸、MD5 不同） |
| `revelation_cage` | RF 渲染器 + 自定义 shader | 自绘红色半透明正二十面体 | **几何/着色不同**（B） |
| `the_end_hellfire` | RF 渲染器 + 自定义 shader/火焰贴图 | Goety 冰花模型 + 32 帧 `hellfire/fire*.png` | **表现不同**（B） |
| `star_arrow` | 自定义星芒 | 自定义星芒 | 一致（B） |
| `gungnir_spear` | 自定义长枪 | 同 | 一致（B） |
| `shadow_player` | 自定义玩家残影 | 同 | 一致（B） |
| `fake_item_entity` | 展示用掉落物 | 同 | 一致（B） |
| `teleport_entity` | RF `TeleportEntityModel` + `teleport_entity.png` | **程序化紫色圆环（无模型/贴图）** | **几何不同（3D→平面环）**（A） |
| `quietus_virtual_entity` | RF 世界效果 + `quietus_beam` shader | 程序化紫白十字光带 | 表现不同（B） |
| `block_shaking_entity` | 1.1× 方块虚影 | 同 | 一致（B） |
| `fake_speller` | RF 代理施法者渲染 | 无（由 `reactor_caster` + `NoopRenderer` 替代） | 见全量清点，功能替代 |

### 5.2 实体贴图

- 共同实体贴图：`ice_hermit/*`（含 `beacon_beam.png`）MD5 与原作完全相同（A）。
- `glacial_wall`：移植改用 Goety 贴图，与原作同尺寸不同图（A）。
- `apollyon*`：移植与 **GR jar** 的原作贴图逐字节相同；RF 内另有一份不同的同路径贴图（原作加载顺序决定谁生效），不判移植错（A）。
- 终末之环：原作 RF `player/halo_the_end.png` 为 64×64 单图 + 3D 模型；移植拆成 512×512 多张分层贴图 + 程序化面片（见 §7）。
- 剩余 12 张（`manba_apollyon*`、`apollyon/servant/*`、`nameless_one/*`）在原作代码中无引用，属死资源，移植未复制的无影响（A）。

---

## 6. 贴图与材质

### 6.1 存在性

- 移植全部物品/方块模型引用的贴图**均可解析**（脚本解析 106 个物品模型 + 11 个方块模型的 `textures` 值并查文件，0 缺失）。
- 原作自身坏引用 1 处：`bow_of_revelation_full_icon`（两个 jar 皆无），移植未复制，无影响。

### 6.2 尺寸

- 共同路径物品贴图：**尺寸全部一致**（脚本比对 114 个，0 异常）。
- 例外（重命名路径）：
  - `tetra:aeglos2.png` 16×128（8 帧动画）→ 移植 `the_tip_of_the_aeglos.png` 16×16 静态：**动画丢失**。
  - `tetra:longinus2.png` 16×128 → 移植 16×16 静态：同为动画丢失。
  - 终末之环 64×64 → 512×512（分层重制）。
- **异常尺寸（疑似显示错误）**：
  - `textures/models/armor/spider_armor_layer_1/2.png` = 128×128
  - `textures/models/armor/spider_darkmage_armor_layer_1/2.png` = 128×128
  - 这两组被当作原版 `HumanoidModel` 的护甲层（UV 按 64×32 解释），128×128 只会采样左上角 1/4，**穿在身上会错位/花图**（A，代码证据 `SpiderArmorItem` 使用 `ArmorMaterial.Layer("spider_armor")`，且无 `IClientItemExtensions` 自定义护甲模型）。

### 6.3 `.mcmeta`

| 文件 | 原作 | 移植 | 影响 |
|---|---|---|---|
| `item/curios_storage_crystal.png.mcmeta` | 有，但 PNG 16×16 | 无 | 原作动画本身无效，无影响 |
| `item/curio/eternal_watch.png.mcmeta` | 有，但 PNG 16×16 | 无（且路径改名） | 无影响 |
| `item/3d/dimensional_will_3d_layer.png.mcmeta` | 有 | 有 | 一致（A） |
| `particle/snow.png.mcmeta` | 有（8×32 动画） | 无（改用 `snow_0..3` 四帧纹理） | 等价实现 |
| `tetra .../aeglos2.png.mcmeta` | 有（8 帧） | 保留在 tetra 目录，但枪尖模型指向静态新图 | **动画未使用** |

### 6.4 内容不同的贴图（像素级）

同名同路径、内容不同（3）：
| 贴图 | 差异 |
|---|---|
| `item/combat/gungir_gui.png` | 80/256 像素（31.3%）不同，轮廓/描边重绘 |
| `item/combat/transform/gungir_gui.png` | 同上 |
| `item/book/eden_scroll.png` | 非物品图标（研究书页），不影响手持/背包 |

重命名后重绘（6，均玩家可见）：
| 原作 | 移植 | 视觉差异 |
|---|---|---|
| `item/curio/eternal_watch.png` | `item/eternal_watch.png` | 原作华丽表盘 → 移植简化金环时钟 |
| `item/curio/needle.png` | `item/the_needle.png` | 原作绿色雕花长针 → 移植素色浅灰针 |
| `item/combat/broken_ender_keeper.png` | 同名新目录 | 原作带碎屑/紫光 → 移植简化暗紫断剑 |
| `item/tool/eerie_axe.png` | `item/eerie_axe.png` | 原作图腾青斧 → 移植绿色平面斧 |
| `tetra:aeglos2` | `the_tip_of_the_aeglos.png` | 原图 8 帧动画 → 静态、造型不同 |
| `tetra:longinus2` | `the_tip_of_the_longinus.png` | 同上 |

---

## 7. "无平台 / 悬浮类"专项（本轮重点）

| 对象 | 原作实现 | 移植实现 | 结论 |
|---|---|---|---|
| 符文反应堆上方悬浮的插入物 | `RuneReactorBERenderer` 每帧渲染 `insertItem`（浮动+旋转） | **无 BER** | **缺失，玩家可见** |
| 升天光环（头上悬浮光环） | 内容包 `PlayerHaloLayer` + `PlayerHaloModel`，贴图 `player/halo*.png` | 同名层/模型，贴图 MD5 一致 | 一致（A/B） |
| 终末之环（时间停止光环） | RF `OdamaneHaloModel`（3D 骨骼）+ 单张 64×64 `halo_the_end.png` | 程序化分层面片：`halo_the_end_central/caps/sides` 512×512 三张，按骨骼角度拼接 | **几何不同（3D→平面分层）、贴图重制**，需实机比对（B） |
| 维度意志的 3D 悬浮层 | `item/3d/dimensional_will_3d*.png` + mcmeta | 同文件、同 mcmeta、同模型 | **已是原作形态**（A） |
| 亚波伦帽 / 袍（穿在身上的悬浮织物） | RF `CuriosRenderer` + `ApollyonHatModel`/`ApollyonRobeModel` | **无模型、无渲染器**，物品本体无 `IClientItemExtensions` | **穿上后不可见**（A） |
| 传送标记 | `TeleportEntityModel` + `teleport_entity.png` | 程序化紫色圆环 | 几何不同（A） |
| 炼狱结界外观 | RF 渲染器 + 自定义 shader | 自绘正二十面体 | 几何/着色不同（B） |
| 寂灭光束 | RF `WorldEffectRenderer` + shader | 程序化十字光带 | 着色不同（B） |

补充：Shader 文件原作 57 / 移植 35（上一轮已计数），上述结界/光束/冰光束的差异与此一致。

---

## 8. 三处历史模型差异的现状

| 项 | 现状 | 证据 |
|---|---|---|
| 天启锭 `apocalyptium_ingot` | **已是原作形态** | 模型 JSON 规范化后完全相等；`textures/item/apocalyptium_ingot.png` MD5 相同（A） |
| 维度意志 `dimensional_will` | **已是原作形态** | 模型、`item/3d/*` 两张贴图、`.mcmeta`、display 全部一致（A） |
| 神秘碎片 `mystery_fragment` | **视觉等价** | 贴图 `mystery_fragment_1..4` MD5 全同；原作 `fragment` NBT 谓词（0→贴图1 … 3→贴图4）被移植改为 `custom_model_data`（0→`mystery_fragment`→贴图1，1→`_2`，2→`_3`，3→`_4`），映射一致；见 `MysteryFragmentItem` 与 `mystery_fragment*.json`（A） |

---

## 9. 玩家可见差异清单（重点）

按严重度排序：

1. **反应堆插入物不显示**：`RuneReactorBlockEntity` 有数据，无 BER。核心/祭品放在反应堆上，方块上方空无一物。
2. **亚波伦帽/袍穿上不可见**：原作有专属 curio 模型与渲染器，移植完全没有。
3. **蜘蛛护甲 / 蜘蛛暗法师护甲贴图错位**：128×128 图当原版 64×32 护甲层使用；且原作这两套是自定义几何（尖刺/法师帽），移植退回原版人形护甲。
4. **末影守卫剑手持尺寸减半**：0.25 vs 0.5，位移同比减半（待实机确认是否有补偿）。
5. **升天光环改变手中聚晶外观的功能整组缺失**：原作 14 个 `goety/models/item/*` 覆盖 + `owner_halo_state` 属性（戴上光环/手持下界法杖时聚晶变成长杖形态），移植 0 个模型、0 个属性。
6. **幽魂暗法师头盔**：原作有专属帽檐模型 `SpectreDarkmageHatModel`，移植用原版头盔模型。
7. **冰锥显示为物品图标**：原作 3D 冰刺 → 移植 `ThrownItemRenderer`。
8. **冰雹云实体不渲染**：原作 `TrapRenderer` → 移植 `NoopRenderer`（仅粒子）。
9. **传送标记从 3D 模型变成平面圆环**。
10. **终末之环由 3D 骨骼模型改为分层平面**，贴图重制。
11. **冰川墙使用 Goety 贴图**而非原作 RF 专属冰川贴图/锁链。
12. **炼狱结界 / 寂灭光束 / 终末狱火 / 冰光束** 的原作 shader 表现未复刻（移植为程序化几何或帧动画）。
13. **6 个图标被重绘**（永恒怀表、针、破碎守卫、怪异斧、两根枪尖），与原件明显不同。
14. **两根枪尖的 8 帧动画丢失**（变静态单帧）。
15. **弓的满弓模型触发时机不同**：原作普通玩家永远看不到 `pulling_full`（属性被钳制到 2.0），移植 3.5s 后正常显示。

仅细节/无影响：`gungnir` GUI 图标轻微重绘、`eden_scroll` 书页图不同、死资源未复制、mcmeta 缺失但原作动画本身无效、`fake_needle` 等死模型。

---

## 10. "文件对得上但显示不对" 可疑项

1. `textures/models/armor/spider_armor_layer_1/2.png`、`spider_darkmage_armor_layer_1/2.png`：文件存在、尺寸 128×128、被原版护甲层按 64×32 采样 → 必花。
2. `ender_keeper_sword.json` display 0.25（原作 0.5）→ 尺寸/位置不对。
3. `RuneReactorBlockEntity` + `insertItem` 存在但无 BER → 数据对、画面无。
4. `ApollyonHatItem`/`ApollyonRobeItem` 注册与属性存在，但无 worn 模型 → 装备后无外观。
5. `PhantomServantRenderer`/`WitherServantRenderer` 使用原版 phantom/wither 贴图——这是原作内容包本身的做法，**不是**移植错（已核对 `goetyrevelation-2.3.5` 源码），排除。
6. `OdamaneHaloRenderer` 的 512 分层贴图文件齐全，但与原作 64×64 单图+3D 骨架不是同一实现，需实机看拼接是否严丝合缝。
7. 弓的 `pulling_full` 模型文件齐全、属性已注册，但触发阈值与原作钳制逻辑不同。
8. 亚波伦贴图：移植用的是 GR jar 版本，RF jar 内另有同路径不同图；若原作加载顺序让 RF 生效，则外观会不同（原作侧冲突，非移植缺资源）。

---

## 11. 实机验证状态

- 本轮为**只读静态审计**，未启动客户端，因此**没有新增截图**。
- 现有客户端截图（`goety-revelation/run/screenshots/2026-11-09_*`）来自上一轮 Tetra/配方验证，画面为 Tetra 组装界面，不覆盖本轮模型抽样点，不能作为模型证据。
- 需要实机确认的最小抽样（每类 ≥3）：
  1. 创造栏图标：`eternal_watch`、`the_needle`、`broken_ender_keeper`、`eerie_axe`、`the_tip_of_the_aeglos`、`apocalyptium_ingot`、`dimensional_will`、`mystery_fragment`（4 变体）。
  2. 手持：`ender_keeper_sword`、`gungnir`、`valettein`、`bow_of_revelation`（拉满 3.5s）、`frostbloom_staff`（第一/第三人称 + 左右手）。
  3. 方块：`rune_reactor` 放入物品后上方是否显示；`runestone_engraved_table` 摆放。
  4. 实体：`ice_hermit` 的冰锥/冰雹云/冰川墙；`summon_apollyon` 两阶段；`teleport_entity`；`revelation_cage`。
  5. 装备：蜘蛛套、蜘蛛暗法师套、幽魂暗法师头盔、亚波伦帽/袍、升天光环（手持 fireball/barricade/cyclone 聚晶看外观是否变成法杖形态）。

---

## 12. 修复建议（仅列清单，等确认后执行）

按投入/收益排序：

| 优先级 | 项 | 建议 |
|---|---|---|
| P0 | 蜘蛛系护甲贴图 | 把 `spider_armor_layer_*`/`spider_darkmage_armor_layer_*` 重新导出为 64×32 的原版护甲 UV 图；或移植原作自定义 ArmorModel（更还原） |
| P0 | 反应堆 BER | 新增 `RuneReactorRenderer`（原样移植 `RuneReactorBERenderer`：GROUND 上下文 + 浮动/旋转） |
| P1 | 亚波伦帽/袍 | 移植 `ApollyonHatModel`/`ApollyonRobeModel` + curio 渲染器 |
| P1 | 末影守卫剑缩放 | 实机对比后决定是否把 `0.25/±2,-3,4` 改回 `0.5/±4,-7,7` |
| P1 | 升天光环聚晶外观 | 移植 14 个 `goety/models/item/*` 覆盖 + 注册 `owner_halo_state` 属性 |
| P2 | 冰锥/冰雹云 | 改用 Goety `IceSpikeRenderer`/`TrapRenderer`（1.21.1 Goety 3.2.2 中均存在） |
| P2 | 幽魂暗法师帽 | 移植 `SpectreDarkmageHatModel` |
| P2 | 枪尖动画 | 模型改回引用 `tetra:aeglos2`/`longinus2`（动画资源已在 jar 内） |
| P3 | 终末之环/结界/光束 | 若要 1:1，需移植 shader 与模型；否则接受现代表现并注明 |

> 以上均未执行。等确认优先级后再动资源。

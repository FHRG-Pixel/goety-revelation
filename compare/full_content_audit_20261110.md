# 全量内容清点：GoetyRevelation 2.3.5（含 RevelationFix 4.8）vs 1.21.1 NeoForge 移植

- 日期：2026-11-10
- 原作：`C:\Users\1\Downloads\GoetyRevelation-2.3.5.jar`
  - 内嵌：`META-INF/jarjar/[Forge]RevelationFix-1.20.1-4.8.jar`
- 移植：`C:\Users\1\Documents\Trae-CN\temp_20261103_02\goety-revelation`
- 性质：**只读审计**。未修改原作、未修改移植代码、未修改上一轮九条复核文档。
- 冲突处理：上一轮"九条独立复核"结论作为基准；本轮发现与其冲突时，以复核为准并标注。

> **2026-11-12 校正注记**
>
> 本文是 **2026-11-10 的历史审计快照**。本次仅订正已确证的数字错误，其余结论与结构保持原样，**不代表当前最终口径**；当前口径见 `启示录数据差异报告.md` 第十三节（与 `全量清点报告.md`、《移植验收清单》第 8 节同源）。
>
> 订正原因：当轮使用的 `registrations.csv` 只匹配 `.register("…")`，漏计 `registerSimpleItem`（`doom_icon`、`doom_medal`、`ice_heart`、`revelation`、`spider_fang`）、`spectre/spider/apocalyptium/*Darkmage/unique` 等辅助注册方法（23 件护甲/材料）以及 2 个 `registerSimpleBlockItem` 方块物品。已确证数字：物品 **原作 79 / 移植 83 / 对齐 79 / 缺失 0 / 移植新增 4**。

## 证据等级

| 级别 | 含义 |
|---|---|
| A | jar 原始资源/数据/注册表直接对账，或字节码/反编译常量直接读到 |
| B | 类与方法存在、调用点可读，但未逐 tick/逐分支实测；只能判"有实现"，不能判"行为等价" |
| C | 仅有同名类/资源，未找到行为调用点 |

状态定义：**完整** / **简化** / **仅注册无逻辑** / **缺失** / **无法判定**。

---

## 1. 总览计数

| 类别 | 原作 | 移植 | 结论 |
|---|---:|---:|---|
| 物品（唯一 id） | 原记 78（79 次注册，`wither_quietus_focus` 双注册），已订正为 **79** | 83（原记 78 对齐 + 5 新增；已订正为 **79 对齐 + 4 新增**） | id 全覆盖，行为差异见下 |
| 方块 | 2 | 2 | 一致 |
| 方块实体 | 1（rune_reactor） | 1 | 一致 |
| 实体类型 | 22（内容包 3 + RF 19） | 22（21 原作 + reactor_caster） | `fake_speller` 缺失，由 `reactor_caster` 替代 |
| MobEffect | 2 | 2 | 一致 |
| 附魔 | 1（reality_piercer） | 1 | 已实现，数值/算法有差异（A） |
| 药水 | 3 | 3 | 一致（B） |
| 法术焦点 | 9（4 实装 + 5 空法术） | 9 | 一致（B） |
| 仪式类型定义 | 2（simple / master_forge） | 4（多 2 个） | 超集 |
| 配方 | 113 | 117 | 仅 1 项路径改名 + 4 项新增 |
| 结构 NBT | 50（church 13 + frostyard 37） | 50 | 一致（A） |
| worldgen JSON | 4 | 4 | 一致（A） |
| 进度 | 21 | 25 | 覆盖（2 项改名 + 6 项新增） |
| 战利品表 | 37 | 38 | 覆盖 + `entities/ice_hermit` |
| 标签文件 | 84 | 59（1.21 目录重命名后） | 少数标签缺失 |
| 音效文件 | 11 | 35 | 超集 |
| 粒子 | 4 | 6 | 超集 |
| 伤害类型 | 3 | 3 | 一致（A） |
| Tetra 数据 | materials 39 / improvements 15 / modules 7 / schematics 6 / crafting_effects 6 / synergies 3 | 同 | 一致（A） |
| 物品模型 | 99 个唯一名 | 97 | 仅模型变体/未注册刷怪蛋差异 |
| 物品贴图 | 132 | 130 | 基本一致 |
| 实体贴图 | 33 | 49 | 超集 |
| Shader 文件 | 57 | 35 | **少 22 个（A）** |
| 语言键 | en_us 全量 | 未缺 item/entity/effect/advancement 键 | 一致（A） |

---

## 2. 物品（逐项）

> "移植证据"列给出注册位置 + 行为类/事件。凡仅写 `SimpleItem`/`DisplayItem` 且原作也无行为者，可视为等价；凡原作有行为但移植只注册者，标"仅注册无逻辑"。
> 上轮九条已覆盖的条目只给结论，不重复展开。

### 2.1 法术焦点 / 聚晶（9）

| 原作 id | 移植状态 | 移植证据 | 差异 / 备注 | 证据 |
|---|---|---|---|---|
| revelation_focus | 完整 | `RevelationFocusItem` | 炼狱结界；单类型伤害差异见机制章 | A/B |
| heretic_focus | 完整 | `HereticFocusItem` | 异端法术 | B |
| wither_quietus_focus | 完整 | `WitherQuietusFocusItem` | 原作内容包与 RF 同名双注册；移植合并为一项 | A |
| ice_focus | 完整 | `IceFocusItem` | 至冷领域 | B |
| dementor_focus | 完整 | `MagicFocus(EmptySpell)` | 原作即空法术 | A |
| dragon_nirvana_focus | 完整 | 同上 | 原作即空法术 | A |
| dragon_skyrocket_focus | 完整 | 同上 | 原作即空法术 | A |
| shadow_clone_focus | 完整 | 同上 | 原作即空法术 | A |
| nether_meteor_focus | 完整 | 同上 | 原作即空法术 | A |

### 2.2 饰品 / 护符（12）

| 原作 id | 移植状态 | 移植证据 | 差异 / 备注 | 证据 |
|---|---|---|---|---|
| dimensional_will | **错（简化）** | `RevelationCurios.DimensionalWillItem` + `CurioEvents#tryDimensionalWill` | 原作 70% 减伤 + 33% 免死、无冷却；移植 15% 免死、120s 冷却、无 70% 减伤（九条已核） | A |
| eternal_watch | **错（简化）** | `EternalWatchItem` + `TimeStopHandler` | 原作 9s/70s（180t/1400t）、单体 6%/5s/10 伤害；移植 300t/600t，单体逻辑缺失 | A |
| the_needle | **简化** | `TheNeedleItem` + `CurioEvents#applyNeedleModifiers` | 原作 0.7 护甲穿透 + 0.5 附魔穿透 + 14 次永久属性；移植仅 +10% 伤害/+5% 攻速 | A |
| gold_feather | **简化** | `GoldFeatherItem` + `CurioEvents` | 原作使用物品时移动输入 ×3.0（LocalPlayerMixin）；移植移动速度 +10% | A |
| soul_of_obsidian | **简化** | `SoulOfObsidianItem` + `CurioEvents#onLivingDeath` | 原作 +10% 夺魂/+5% 减耗/+25% 特殊掉落；移植仅击杀 +1 灵魂 | A |
| amulet_of_slime | 完整（B） | `AmuletOfSlimeItem` + `CurioEvents` | 致死摔落免疫 + 召唤史莱姆；冷却与原作 2.5s 对齐待实测 | B |
| ice_charm | 完整 | `IceCharmItem` + `CurioEvents#tickIceCharm` | 持续清除冻结 | A |
| halo_of_the_end | 简化（B） | `OdamaneHaloItem` + `HaloEvents` | 提供头槽与时间停止触发；与原作终末之环的完整能力未逐项验证 | B |
| ascension_halo | 实现（B） | `AscensionHaloItem` + `HaloEvents` | 原作本体仅 tooltip，能力在事件/mixin；移植有对应事件，未逐条核 | B |
| broken_halo | 完整 | `BrokenHaloItem` | 原作仅 tooltip，无行为 | A |
| apollyon_hat | 完整（B） | `ApollyonHatItem` + 粒子 | 原作本体无逻辑；移植额外加粒子，属表现增强 | B |
| apollyon_robe | 完整（B） | `ApollyonRobeItem` + 粒子 | 同上 | B |
| curios_storage_crystal | 简化 | `CuriosStorageCrystalItem` | 原作有 `playerTick → processInventory` 夺取链；移植仅保留手动 useOn 归还（九条已核） | A |

### 2.3 护甲 / 套装（20）

| 原作 id | 移植状态 | 移植证据 | 差异 / 备注 | 证据 |
|---|---|---|---|---|
| apocalyptium_helmet | 实现（B） | `ApocalyptiumArmorItem` + `ArmorEvents` | 逐件属性 + 套装；头盔/护腿抗性效果有实现 | B |
| apocalyptium_chestplate | 完整（B） | 同上 | 死亡 15% 概率 40t 抗性 126，与原作常量一致（ArmorEvents:191-197） | A/B |
| apocalyptium_leggings | 实现（B） | 同上 | — | B |
| apocalyptium_boots | 实现（B） | 同上 | 摔落免疫 | B |
| spectre_helmet/chestplate/leggings/boots | 实现（B） | `SpectreArmorItem` + `ArmorEvents` | 套装伤害/减伤分支存在 | B |
| spider_helmet/chestplate/leggings/boots | 实现（B） | `SpiderArmorItem` + `ArmorEvents` + `SpiderClimbHandler` | 爬墙、摔落免疫、攻击回血分支 | B |
| spider_darkmage_*（4） | 实现（B） | `DarkmageArmorItem` + `ArmorEvents` | 施法属性 + 20% 攻击回血 | B |
| spectre_darkmage_*（4） | 实现（B） | 同上 | 护盾冷却 600t/消耗 30，与原作配置 30s/30 对齐（ArmorEvents:78-79） | A/B |

### 2.4 武器 / 工具 / 法杖（10）

| 原作 id | 移植状态 | 移植证据 | 差异 / 备注 | 证据 |
|---|---|---|---|---|
| bow_of_revelation | 完整（B） | `BowOfRevelationItem` | 3 箭条件、doom、发光、拉弓阈值均有实现 | B |
| ender_keeper_sword | 完整（B） | `EnderKeeperSwordItem` | 原作 +20 伤害、NETHERITE、+3 实体触及；移植一致 | A/B |
| broken_ender_keeper | 完整（B） | 同上 | 收藏品形态 | B |
| gungnir | 完整（B） | `GungnirItem` | 原作耐久 6666；移植新增独立 `gungnir_transformed` id（原作靠状态切换） | A/B |
| valettein | 完整（B） | `ValetteinItem` | 原作 APOCALYPTIUM 级 3 伤害修正；移植同型 | A/B |
| eerie_axe | 完整（B） | `EerieAxeItem` | 原作 SPECIAL 级 5 伤害、伐木深度 32；移植常量未逐项核 | B |
| spectre_whip | 完整（B） | `SpectreWhipItem` | — | B |
| venomous_spider_whip | 完整（B） | `VenomousSpiderWhipItem` | — | B |
| frostbloom_staff | 完整（B） | `FrostbloomStaffItem` | — | B |
| apollyon_staff | **移植新增** | `ApollyonStaffItem` | 原作只有同名模型，无注册；移植补成可用法杖 | A |

### 2.5 材料 / 食物 / 唱片 / 刷怪蛋 / 展示（其余）

| 原作 id | 移植状态 | 移植证据 | 差异 / 备注 | 证据 |
|---|---|---|---|---|
| apocalyptium_ingot | 完整 | `ApocalyptiumIngotItem` | — | B |
| the_tip_of_the_longinus | 完整 | `unique()` | 原作即无行为材料 | A |
| the_tip_of_the_aeglos | 完整 | `unique()` | 同上 | A |
| haunted_whip_hilt | 完整 | `unique()` | 同上 | A |
| quietus_star | 完整 | `QuietusStarItem` | 原作即简单掉落材料 | B |
| ice_heart | 完整 | `registerSimpleItem` | 原作即材料 | A |
| mystery_fragment | 简化（B） | `MysteryFragmentItem` | 4 变体；原作 `revelationfix:mystery_0..3` 标签未迁移 | B |
| ascension_hard_candy | 完整（B） | `AscensionHardCandyItem` | 配方由 `cooking/` 改名 | B |
| atonement_voucher | 完整（B） | `AtonementVoucherItem` | 72 格范围，与原作一致 | A/B |
| eternal_waystone | 完整（B） | `EternalWaystoneItem` | 仪式核心不消耗 | B |
| god_forging_scroll | 完整（B） | `GodForgingScrollItem` | — | B |
| eden_scroll | 完整（B） | `EdenScrollItem` | 移植额外补 1 个配方 | B |
| blessing_scroll | **移植新增/补全**（已订正为对齐项） | `BlessingScrollItem` | 原记「原作有模型+配方但无注册」；已订正：原作在 Enigmatic Legacy 环境下经 `EnigmaticLegacyItemInit.init()` 注册进 `ModItems.ITEMS` | A |
| revelation | **移植新增/补全** | `registerSimpleItem` | 原作有模型无注册 | A |
| puzzle_item | 简化（B） | `PuzzleItem` | 解谜标签 `te_puzzles*`/`te_craft` 未迁移 | B |
| puzzle_display | 完整（B） | `DisplayItem` | — | B |
| random_display | 完整（B） | `DisplayItem` | — | B |
| doom_icon / doom_medal | 完整 | 简单物品 | 原作仅 DoomIcon | A |
| spider_fang | 完整（B） | 食物注册 | 3 饥饿 + 酸毒 | B |
| apostle_servant_spawn_egg | 完整 | `ModSpawnEggItem` | — | A |
| ice_hermit_spawn_egg | 完整 | 同上 | — | A |
| disc_arch_illager / _remix / decisive_moment / ice_disc | 完整 | `jukeboxPlayable` | 4 张唱片齐全 | A |
| rune_reactor / runestone_engraved_table | 见方块章 | 方块物品 | — | A |

### 2.6 移植额外物品（原记 5，已订正为 4）

| id | 性质 | 说明 |
|---|---|---|
| apocalypse_crystal | 新增 | 原作无 |
| apollyon_staff | 补全 | 原作仅资源，无注册 |
| blessing_scroll | 原记「补全」；已订正为对齐项 | 原作在 `SafeClass.isEnigmaticLegacyLoaded()` 为真时经 `EnigmaticLegacyItemInit.init()` 注册进 `ModItems.ITEMS`，并非无注册；不列入移植新增（原表述保留） |
| gungnir_transformed | 拆分 | 原作靠状态切换，移植拆成独立 id |
| revelation | 补全 | 原作仅资源，无注册 |

合计：**4 项移植新增**（`apocalypse_crystal`、`apollyon_staff`、`gungnir_transformed`、`revelation`）；`blessing_scroll` 为原作在 Enigmatic Legacy 环境下的注册项，故从新增数中剔除（原表 5 行保留，便于对照）。

---

## 3. 方块与方块实体

| 原作 id | 移植状态 | 移植证据 | 差异 | 证据 |
|---|---|---|---|---|
| rune_reactor | **简化** | `RuneReactorBlock` + `RuneReactorBlockEntity` + `ReactorCaster` | 塔模式可自动施法并扣灵魂；但原作走 `FakeSpeller` + 每 10t 扫描 + `simulateOnUseTick`，移植改为瞬发 `SpellResult` + ≥20t 冷却 | A/B |
| runestone_engraved_table | 完整（B） | `RunestoneEngravedTableBlock` | 方块本身无 tick 逻辑 | B |

- 方块实体：1/1（`rune_reactor`）。
- 反应台领域码：原作与移植均 **10 个，含 `3010` 空实现**（九条已核，A）。

---

## 4. 实体（22）

| 原作 id | 移植状态 | 移植证据 | 差异 | 证据 |
|---|---|---|---|---|
| summon_apollyon | 实现（B） | `SummonApollyonEntity` + `ApostleApollyonMixin` 等 | 阶段/技能大量依赖 mixin；本轮未逐技能验证 | B |
| phantom_servant | 实现（B） | `PhantomServant` | — | B |
| wither_servant | 实现（B） | `WitherServant` | — | B |
| apostle_servant | 实现（B） | `ApostleServant` | — | B |
| ice_hermit | 实现（B） | `IceHermitEntity` | Boss 技能组未逐项验证 | B |
| hermit_ice_beam | 实现（B） | `HermitIceBeam` | — | B |
| hermit_ice_beam_warning | 实现（B） | `HermitIceBeamWarning` | — | B |
| hermit_ice_spike | 实现（B） | `HermitIceSpike` | — | B |
| hermit_ice_storm | 实现（B） | `HermitIceStorm` | — | B |
| hermit_hail_cloud | 实现（B） | `HermitHailCloud` | — | B |
| hermit_ice_chunk | 实现（B） | `HermitIceChunk` | — | B |
| hermit_glacial_wall | 实现（B） | `HermitGlacialWall` | — | B |
| revelation_cage | 实现（B） | `RevelationCageEntity` | — | B |
| the_end_hellfire | 实现（B） | `TheEndHellfire` | — | B |
| star_arrow | 实现（B） | `StarArrowEntity` | — | B |
| gungnir_spear | 实现（B） | `GungnirSpearEntity` | — | B |
| shadow_player | 实现（B） | `ShadowPlayerEntity` | — | B |
| fake_item_entity | 实现（B） | `FakeItemEntity` | — | B |
| teleport_entity | 实现（B） | `TeleportEntity` | — | B |
| quietus_virtual_entity | 实现（B） | `QuietusVirtualEntity` | — | B |
| block_shaking_entity | 实现（B） | `BlockShakingEntity` | — | B |
| **fake_speller** | **缺失** | 无 | 原作用于反应台代理施法；移植用 `ReactorCaster` 替代 | A |
| reactor_caster | **移植新增** | `ReactorCaster` | 承接 fake_speller 职责 | A |

---

## 5. 效果 / 附魔 / 药水

| 项目 | 原作 | 移植 | 结论 | 证据 |
|---|---|---|---|---|
| MobEffect `quietus` | 有 | `ModEffects.QUIETUS` | 实现（B） | B |
| MobEffect `counterspell` | 有 | `ModEffects.COUNTERSPELL` | 实现（B） | B |
| 附魔 `reality_piercer` | `RealityPiercerEnchantment`：从目标当前无敌帧中减去 `min(间接?9:20, 等级×(1或2))`，并对 Apollyon 保留最少 1t | `RealityPiercerEvents#onIncomingDamage`：`setInvulnerabilityTicks(10 - 等级×2)` | **已实现，算法简化**：未区分间接伤害，直接“设为”而非“减去”，且无 Apollyon 最少 1t 分支 | A |
| 药水 | counterspell / long / strong | 3 项 | 完整（B） | B |

---

## 6. 仪式与配方

- 仪式类型定义：原作 2（`simple`、`master_forge`，见 `data/goety_revelation/goety_ritual/ritual/`）；移植 4（多 `TheEndRitualType`、`TeMagicRitualType`），属超集。
- 配方：原作 113，移植 117。唯一"缺失"为 `cooking/ascension_hard_candy`（移植改名 `ascension_hard_candy`）；新增 4 项（2 个酿造、`broken_ender_keeper`、`eden_scroll`）。功能上无缺口。

---

## 7. 结构 / 世界生成

| 项目 | 原作 | 移植 | 结论 | 证据 |
|---|---|---|---|---|
| church 切片 | 13 | 13 | 一致 | A |
| frostyard 切片 | 37 | 37 | 一致 | A |
| worldgen structure/structure_set | church + frostyard | 同 4 项 | 一致 | A |

结论：结构数据为原样搬运，**完整（A）**。结构内的战利品/方块 id 是否全部能在 1.21.1 解析，需启动日志再验（B）。

---

## 8. 进度 / 战利品 / 标签

### 8.1 进度
- 原作 21，移植 25。
- 原作 `apocalyptium_set` → 移植 `apocalyptium`；`quietus` → `quietus_star`（改名）。
- 新增 6 项（`darkmage`、`ender_keeper`、`gungnir`、`valettein` 等）。
- 结论：覆盖完整（A），改名不影响解锁链需实测。

### 8.2 战利品表
- 原作 37，移植 38；全部对应，额外新增 `entities/ice_hermit`。
- 结论：完整（A）。

### 8.3 标签
- 1.21 目录重命名（`items→item`、`blocks→block`、`entity_types→entity_type`）后，原作 82 → 移植 59。
- **真实缺失**：
  - `curios:item/back`、`curios:item/hands`、`curios:item/necklace`（饰品槽标签，影响槽位判定）
  - `revelationfix:item/mystery_0..3`（神秘碎片变体）
  - `revelationfix:item/no_stealing`、`vanishing_enchantment_book`
  - `revelationfix:item/te_puzzles`、`te_puzzles2..4`、`te_craft`（终末解谜）
- 说明：后两类移植分别迁到 `goety_revelation:item/no_stealing`、`goety_revelation:item/invulnerable_item`，其余未迁。forge 系列标签由 1.21 的 `c:` 替代，不计缺失。

---

## 9. 资源：音效 / 粒子 / 模型 / 贴图 / 语言 / Shader

| 项目 | 原作 | 移植 | 结论 |
|---|---:|---:|---|
| 音效文件 | 11 | 35 | 超集；11 个原键均有对应（含改名 `ender_keeper.back→hit/kill`、`quietus_beam→wither_quietus_beam`） |
| 粒子 JSON | 4 | 6 | 超集 |
| 物品模型 | 99 唯一名 | 97 | 缺 `fake_needle`、`gungir_normal`、`ender_keeper_sword_normal` 等模型变体；不影响主模型 |
| 物品贴图 | 132 | 130 | 基本一致 |
| 实体贴图 | 33 | 49 | 超集 |
| 语言（en_us） | 全量 | item/entity/effect/advancement 键零缺失 | 完整（A） |
| Shader | 57 | 35 | **少 22 个（A）**；需确认是否为时停/星空后处理缺失 |
| Tetra | 39/15/7/6/6/3 | 同 | 完整（A） |

---

## 10. 核心机制

| 机制 | 原作实现 | 移植实现 | 结论 | 证据 |
|---|---|---|---|---|
| Boss 阶段与技能 | `SummonApollyon` + goals + 大量 mixin | `ApostleApollyonMixin`、`LivingEntityApollyonMixin`、`PlayerApollyonMixin`、`BossBarApollyonMixin` 等 | 有实现（B），技能逐项未验 | B |
| 时间停止 | 9s / 70s，单体 6%/5s/10 | `TimeStopHandler` 300t / 600t | **数值错** | A |
| 死亡结界 | 560t、半径 17、34 种伤害、每 tick 禁疗 20、非 Odamane 锁位移、有人暂停、复活 +7% | `DeathPerformance` 560t，但单类型伤害、无禁疗/锁位移、复活条件不同 | **简化/错**（九条） | A |
| 维度意志 | 70%/33%，无冷却 | 15%，120s | **错**（九条） | A |
| 饰品夺取 | `Player.tick HEAD → playerTick → processInventory` | 无自动夺取，仅手动归还 | **缺失**（九条） | A |
| 锻造体系 | 专家下界仪式 + 模板 | 配方/模板齐 | 完整（B） | B |
| 反应台塔模式 | FakeSpeller + 10t 扫描 + simulate + 扣灵魂 | ReactorCaster + 瞬发 + 冷却 | **简化** | A/B |
| 谜题系统 | 物品 + 标签 + 终末仪式 | PuzzleItem + 部分标签缺失 | 简化 | A/B |
| Tetra 集成 | 39 材料等 | 同 | 完整 | A |
| 光环/终末之环 | 事件 + mixin | `HaloEvents` + `EntityHaloMixin` | 实现（B） | B |

---

## 11. 严重差异清单（按影响排序）

1. **时间停止 300t/600t**：原作 180t/1400t，且缺单体 6%/5s/10 伤害分支。影响：玩家可见。
2. **死亡结界单类型伤害 + 缺禁疗/锁位移**：原作 34 个伤害源、每 tick 禁疗 20、非 Odamane 锁位移。影响：玩家可见（可被单一抗性完全挡下）。
3. **维度意志 15%/120s**：原作 70% 减伤 + 33% 免死、无冷却。影响：玩家可见。
4. **恶蝗蛰针仅 +10%/+5%**：缺 0.7/0.5 穿透与 14 次永久属性。影响：玩家可见。
5. **金羽毛 +10% vs ×3**：强度差约 30 倍。影响：玩家可见。
6. **黑曜石之魂仅 +1 灵魂/击杀**：缺 +10%/+5% 属性与 +25% 特殊掉落。影响：玩家可见。
7. **饰品夺取链缺失**：原作 5t 全盔甲+curio 入晶体，移植无自动路径。影响：玩家可见（机制不可用）。
8. **反应台塔模式简化**：瞬发 + 冷却，原作逐 tick 模拟与 10t 扫描。影响：玩法强度/节奏。
9. **现实穿刺算法简化**：原作按等级从当前无敌帧扣减并区分间接伤害/Apollyon 下限；移植直接设为 `10-2×等级`。影响：高攻速流派手感（玩家可见）。
10. **Shader 少 22 个**：可能影响时停/星空/净魂视觉效果。影响：仅表现。
11. **curios 槽位标签缺失 3 个**：可能影响 back/hands/necklace 槽饰品装配判定。影响：玩家可见（需实测）。
12. **谜题/神秘碎片标签缺失**：终末解谜与神秘碎片变体可能无法按原作运转。影响：玩家可见（需实测）。
13. **fake_speller 缺失**：由 ReactorCaster 替代，属实现方式变化，不一定有玩家可见差异。影响：仅内部。

---

## 12. 证据不足 / 应降级为"待验证"

以下条目本轮只有"类/方法存在"的证据，不能判"完整"：

- 除 `apocalyptium_chestplate`、`spectre_darkmage` 外的全部护甲套装效果（B）。
- `halo_of_the_end`、`ascension_halo` 的完整能力（B）。
- `bow_of_revelation` 的 3 箭触发条件是否与原作逐项一致（B）。
- `gungnir`/`valettein`/`eerie_axe` 的伤害、耐久、特殊效果数值（B）。
- `IceHermitEntity` 的全套技能与阶段（B）。
- `SummonApollyonEntity` 的技能逐项行为（B）。
- 2 个 MobEffect 的具体效果数值（B）。
- 3 个药水的时长/等级是否与原作一致（B）。
- 结构内方块/战利品在 1.21.1 的实际解析（需启动日志，B）。
- Shader 少 22 个是否造成可见缺陷（B）。
- 反应台 10 个领域码的实际施法结果（A 仅证明码存在）。

---

## 13. 结论

1. **注册层面几乎无缺口**：物品 原记 78/78（已订正为原作 **79** / 移植 **83** / 对齐 **79** / 缺失 **0** / 移植新增 **4**）、方块 2/2、实体 21/22（1 个被替代）、效果 2/2、药水 3/3、结构 50/50、配方/进度/战利品/标签基本齐全；另有 5 个移植新增物品（已订正为 4，`blessing_scroll` 实为原作注册项）。
2. **行为层面存在系统性简化**：核心饰品数值（维度意志、怀表、蛰针、金羽毛、黑曜石之魂）、死亡结界、反应台、现实穿刺算法与 Shader 均弱于原作。
3. **最需要先修的不是"缺内容"，而是"有内容但行为不对"**：优先时间停止、死亡结界、维度意志、蛰针、金羽毛、黑曜石之魂、现实穿刺。
4. 本文件只报清单，未改任何代码；等待确认优先级后再动。

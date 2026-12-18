# 创造模式标签页全量对照：GoetyRevelation 2.3.5（1.20.1）↔ goety-revelation 0.1.0（1.21.1）

只读分析，未改动任何仓库/jar/存档，也未启动游戏。

## 0. 双方标签页结构（先对齐基准）

| 项 | 原作 1.20.1 | 移植 1.21.1 |
|---|---|---|
| 启示录自己的页 | **1 页**：注册名 `goety_revelation:goety_revelation`，标题键 `itemGroup.goety_revelation`，图标 `WITHER_QUIETUS`，背景 `goety_revelation:textures/ui/tab_items.png` | **1 页**：`goetyrevelation:revelation`，标题键 `itemGroup.goety_revelation.revelation`，图标 `APOCALYPSE_CRYSTAL` |
| 页面内容来源 | 代码式：`ModItems.ASCENSION_HALO`、`ModItems.BROKEN_HALO`，再遍历 `GRItems.CREATIVE_TAB_ITEMS`（= `GRItems` 里所有 `RegistryObject` 字段，`@Self` 标注的除外，由 ASM `NormalClassNodeProcessor` 在类加载期注入 `add()`），再按 `insertAfterTabMap` 在 7 个锚点后插入额外物品 | 显式清单：`ModCreativeTabs.lambda$static$1` 内 58 次 `Output.accept`（57 个唯一物品，`revelation` 出现 2 次） |
| 向 Goety 页注入 | 有：`ModCreativeTabMixin` 向 `SERVANT_TAB` 追加 `apostle_servant_spawn_egg`；向 `FOCUS_TAB` 追加 `ModItems` 中 `isFocus()` 的物品（实测为 0，见 §4） | 无：全 jar 只有 1 个 `CreativeModeTab` 注册点，无 `BuildCreativeModeTabContentsEvent`、无 Goety 页 mixin |
| 原作的 7 页说明 | 截图里 “3 / 7” 是创造界面标签条的**分页页码**，不是 7 个启示录页；启示录相关页只有上面这 1 页 + 注入的 2 个 Goety 页 | 同左 |

## 1. 清单①：原作启示录页有、移植启示录页缺（25 项）

这 25 个物品在**移植版里都已注册**，只是没有出现在 `revelation` 页。

| # | 注册名 | 移植侧状态 |
|---|---|---|
| 1 | `soul_of_obsidian` | 已注册，未入页 |
| 2 | `amulet_of_slime` | 已注册，未入页 |
| 3 | `gold_feather` | 已注册，未入页 |
| 4 | `god_forging_scroll` | 已注册，未入页 |
| 5 | `puzzle_item` | 已注册，未入页 |
| 6 | `curios_storage_crystal` | 已注册，未入页 |
| 7 | `spider_fang` | 已注册，未入页 |
| 8 | `venomous_spider_whip` | 已注册，未入页 |
| 9 | `spectre_whip` | 已注册，未入页 |
| 10 | `spider_helmet` | 已注册，未入页 |
| 11 | `spider_chestplate` | 已注册，未入页 |
| 12 | `spider_leggings` | 已注册，未入页 |
| 13 | `spider_boots` | 已注册，未入页 |
| 14 | `spectre_helmet` | 已注册，未入页 |
| 15 | `spectre_chestplate` | 已注册，未入页 |
| 16 | `spectre_leggings` | 已注册，未入页 |
| 17 | `spectre_boots` | 已注册，未入页 |
| 18 | `heretic_focus` | 已注册，未入页 |
| 19 | `wither_quietus_focus` | 已注册，未入页 |
| 20 | `ice_heart` | 已注册，未入页 |
| 21 | `doom_medal` | 已注册，未入页 |
| 22 | `ascension_halo` | 已注册，未入页 |
| 23 | `broken_halo` | 已注册，未入页 |
| 24 | `rune_reactor`（方块物品） | 方块已注册，物品未入页 |
| 25 | `runestone_engraved_table`（方块物品） | 方块已注册，物品未入页 |

补充（变体级缺失，注册名相同故不单列）：原作在 `apocalyptium_boots` 之后插入了 6 个 `EquipmentAppearance` 转化态栈——`valettein`、`gungnir`、`apocalyptium_helmet/chestplate/leggings/boots` 各一条外观转化版；移植只补了独立的 `gungnir_transformed`，其余 5 个转化态在创造页没有入口。

原作用来凑出这一页的还有 14 条 **goety 命名空间**物品（帕秋莉黑书、女巫酿 + `insertAfterTabMap` 里的 12 把 Goety 法杖）。这类不算启示录内容缺失，已归入清单③。

## 2. 清单②：移植启示录页多出（9 项）

| # | 注册名 | 原作情况 |
|---|---|---|
| 1 | `apocalypse_crystal` | 原作无此物品（移植新增，并用作页图标） |
| 2 | `gungnir_transformed` | 原作无此注册名，转化态用数据组件/外观配方表达 |
| 3 | `revelation` | 原作有同名 id（`ModItemsMixin.modifyRevelationRegistryName` 把原 `doom_icon` 改名成 `revelation`），但**不在启示录页** |
| 4 | `apollyon_staff` | 原作未注册该物品（只有 `apollyon_hat`/`apollyon_robe`） |
| 5 | `blessing_scroll` | 原作已注册（`EnigmaticLegacyItemInit` 在 `ModItems.ITEMS` 上注册），但不在任何创造页 |
| 6 | `halo_of_the_end` | 原作已注册（字段 `ODAMANE_HALO`），因 `@Self` 被排除出启示录页，全页无入口 |
| 7 | `mystery_fragment` | 同上，`@Self` 排除，原作创造页无入口 |
| 8 | `random_display` | 同上，`@Self` 排除 |
| 9 | `puzzle_display` | 同上，`@Self` 排除 |

注：移植页里 `revelation` 被 `accept` 了两次（第 32、58 位），属重复条目；原作无重复。

## 3. 清单③：页归属不一致

| 项 | 原作 | 移植 |
|---|---|---|
| `apostle_servant_spawn_egg` | 字段带 `@Self`，不进启示录页；由 `ModCreativeTabMixin` 注入 **Goety 的 `SERVANT_TAB`（仆从页）** | 放在 `revelation` 页 |
| 12 把 Goety 法杖（`dark_wand`、`ominous_staff`、`necro_staff`、`geo_staff`、`wind_staff`、`storm_staff`、`frost_staff`、`wild_staff`、`abyss_staff`、`void_staff`、`nether_staff`、`nameless_staff`） | 通过 `insertAfterTabMap` 挂在 `nether_meteor_focus` 之后，**出现在启示录页内** | 不收录（由 Goety 主体自己的页提供；未逐项核对 1.21 Goety 页归属） |
| 帕秋莉黑书 + 女巫酿（goety 命名空间，2 条） | 追加在启示录页最前面（`PatchouliLoaded.isLoaded()` 为真时） | 不收录，归 Goety/帕秋莉自身页 |
| `rune_reactor`、`runestone_engraved_table` | 作为方块物品混在启示录页里 | 方块在移植版注册了，但**两个创造页都没有**（落入清单①第 24、25 项） |
| 标签页数量/注入 | Goety 4 页 + 启示录 1 页，并在 `FOCUS_TAB`、`SERVANT_TAB` 各做一处注入 | 只有 1 页 `revelation`，零注入——原作“分散在多页”的部分被移植“统一收进一页” |

`FOCUS_TAB` 注入实测为空：`ModCreativeTabMixin.registerFocus` 遍历的是 `z1gned.goetyrevelation.item.ModItems.ITEMS`（5 个物品：`ascension_halo`、`broken_halo`、`doom_icon`、`doom_medal`、`wither_quietus_focus`），过滤条件是 Goety 的 `ModItems.isFocus(item)`，即 `instanceof MagicFocus`；而 `z1gned.goetyrevelation.item.ModFocusItem` 直接继承 `net.minecraft.world.item.Item`，不是 `MagicFocus`，所以 5 个全部被过滤掉。即原作 `wither_quietus_focus` 实际只出现在启示录页（与移植一致），此处不计为归属差异。

## 4. 数字总览

| 指标 | 原作 | 移植 |
|---|---|---|
| 启示录页唯一物品数 | 约 68（53 主表 + 2 halo + 6 转化态 + 4 唱片 + 2 尖端 + 8 暗法师套 + 1 doom_medal + 14 条 goety 物品） | 57 |
| 注册的启示录物品总数 | 5（ModItems）+ 72（GRItems）+ 1（EL 兼容） | 1 + 80 |
| 页内 goety 命名空间条目 | 14 | 0 |
| 页内方块物品 | 2 | 0 |
| 注入到其它页 | 1 项（`apostle_servant_spawn_egg` → SERVANT_TAB） | 0 |

## 5. 结论要点

1. 移植版把“原作散落在 3 个页（启示录页 + Goety 仆从页 + Goety 物品页隐含）的内容”**收敛成单一 `revelation` 页**，代价是 25 个已注册物品在创造模式里拿不到——这是最需要决策的一条，属功能可达性问题，不是美术/命名问题。
2. 移植页的排序与原作完全不同（原作按 `GRItems` 字段序 + 7 处锚点插入；移植按手写顺序，且唱片排在很前面、防具排在中间）。
3. 移植新增了 5 个创造页可见、原作页内没有的物品（`apocalypse_crystal`、`gungnir_transformed`、`revelation`、`apollyon_staff`、`blessing_scroll`），另有 4 个原作刻意隐藏（`@Self`）的物品被公开到创造页。
4. 若要与原作一致，最小改动是：把清单①的 25 项补进 `ModCreativeTabs` 的 `accept` 序列，并决定 `apostle_servant_spawn_egg` 是继续留在 `revelation` 页还是学原作注入 Goety 仆从页。

---

### 方法留痕（可复核）
- 原作：`GoetyRevelation-2.3.5.jar` + 内嵌 `META-INF/jarjar/[Forge]RevelationFix-1.20.1-4.8.jar`（解出为 `fix25.jar`）。页内容由 `ModMainMixin`（gr）注册、`GRItems.init` 注册物品、`NormalClassNodeProcessor` 注入 `CREATIVE_TAB_ITEMS.add`、`ModCreativeTabMixin` 做跨页注入。
- 移植：`goety-revelation-0.1.0.jar`，`ModCreativeTabs` 单页 58 条 `accept`；`RevelationItems`（1 项）+ `RevelationLegacyItems`（80 项）。
- 归属判定依据：`@Self`（`com.mega.revelationfix.util.java.Self`）标注 → 不进 `CREATIVE_TAB_ITEMS`；`insertAfterTabMap` 7 个锚点 → `ascension_hard_candy`（4 唱片）、`the_needle`（真针变体）、`apocalyptium_boots`（6 转化态 + Tetra 尖端 2 条）、`quietus_star`（`doom_medal` + `wither_quietus_focus`）、`nether_meteor_focus`（12 法杖）、`spider_boots`/`spectre_boots`（暗法师套装各 4 件）。

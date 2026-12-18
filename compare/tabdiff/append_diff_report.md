
## 创造模式标签页对齐（2026-11-16）

### 改动（只动创造页归属）
- `ModCreativeTabs`：启示录页按原作顺序补齐 **23 项**原缺条目——`ascension_halo`、`broken_halo`（页首）、`ice_heart`（排在 `ice_charm` 前）、`soul_of_obsidian`、`amulet_of_slime`、`gold_feather`、`god_forging_scroll`、`puzzle_item`、`curios_storage_crystal`、`doom_medal`（`quietus_star` 后）、`wither_quietus_focus`、`heretic_focus`（`revelation_focus` 后）、`spider_fang`、`venomous_spider_whip`、`spider_helmet/chestplate/leggings/boots`、`spectre_whip`、`spectre_helmet/chestplate/leggings/boots`。
- 变体级：`apocalyptium_boots` 之后补 **5 个外观转化态栈**（`valettein` + 灾厄四件套，用 `EquipmentAppearance.copyWithState(stack,true)`）；`gungnir` 在移植版是独立物品 `gungnir_transformed`，本就在页内，不重复造。
- 去重：`revelation` 由 2 条减为 1 条。
- 摘除 4 项原作以 `@Self` 刻意不进页的物品：`halo_of_the_end`、`mystery_fragment`、`random_display`、`puzzle_display`。
- `apostle_servant_spawn_egg` 移出启示录页，改由 `BuildCreativeModeTabContentsEvent` 注入 Goety 的 `SERVANT_TAB`（对应原作 `ModCreativeTabMixin` 的注入点）。
- 明确保留不动：`apocalypse_crystal`、`gungnir_transformed`、`blessing_scroll`、`apollyon_staff`。

### 页内条目数变化
60（旧 jar）→ 87（补 23 + 5 变体 − 1 使徒蛋）→ **82**（再 −5：去重 1 + 摘除 4）。其中 5 条是 `accept(ItemStack)` 的转化态栈。

### 有意不搬的 14 条 goety 条目
原作启示录页混入了 14 条 goety 命名空间条目：帕秋莉黑书、女巫酿，以及 `insertAfterTabMap` 挂在 `nether_meteor_focus` 后的 12 把 Goety 法杖。本次**有意不搬**，理由：
1. 它们不属于启示录内容；1.21 Goety 本体已有自己的创造页，重复收录会出现两份同名入口。
2. 原作塞进启示录页属 1.20.1 展示排序的权宜做法，是观感差异而非内容缺失。
3. 强行复制会让「启示录页 = 启示录内容」的边界失真，后续按页验收会互相污染。
若将来确需对齐观感，应在 Goety 页内做兼容注入，而不是往 `revelation` 页塞。

### 构建产物
- `build/libs/goety-revelation-0.1.0.jar`，16,262,577 字节（15.51 MB）
- SHA1：`E5DFC64EBBFECCDE25E37640C201943116D06E09`
- SHA-256：`548A2F93F14F7DBFB3F706126768DF25253C7DEB1E98047AA36A0BDEF5A43E1D`
- 已覆盖同步到 `versions/1.21.1-NeoForge_21.1.265/mods/goety-revelation-0.1.0.jar`（副本哈希一致）。

### 实机取证（2026-11-16 01:2x–01:34）
- 截图目录 `versions/1.21.1-NeoForge_21.1.265/screenshots/`：
  - `2026-11-16_01.21.07.png`：创造物品栏第 2/3 页，标题「诡厄巫法：启示录」，页首；
  - `2026-11-16_01.21.37.png`：同页下滚一屏；
  - `2026-11-16_01.21.56.png`：滚到底部；
  - `2026-11-16_01.32.38.png`：标签条翻到 1/3 页（验证标签分页结构）；
  - `2026-11-16_01.34.46.png`：底段网格，悬停提示「蜘蛛头盔：+2 护甲值 +2 盔甲韧性 +10% 击退抗性」——直接证明新补的 `spider_helmet` 已在页内。
- 取证限制：该客户端的标签图标在当前桌面会话下对合成鼠标按键不响应（光标悬停、滚轮、键盘均正常，只有标签条左右翻页箭头可点），故 **Goety 仆从页截图未取得**；使徒蛋的跨页归属改以字节码为证——全 jar 仅 `ModCreativeTabs.onBuildTabContents` 一处 `SERVANT_TAB` 注入，`lambda$static$1` 的 accept 序列里已无该条目。
- 副产物：验证用新世界 `tabcheck`（创造模式），未触碰 `e2e_survival` 等既有存档；游戏进程验证后仍保持运行。

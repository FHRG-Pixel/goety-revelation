# 单存档验收：cosmic / noise（A 段）+ C-1 临界（B 段）

- 版本：2026-12-22（B 段预期已按 `9c51ed87` 构建更新）
- 适用：本机 1.21.1 测试实例，存档 `apollyon_ref`（由 1.20.1 的 `新的世界 (5)` 复制而来）
- **目标构建：`9c51ed87…`（17,731,475 B / 1740 条目），不是 `4e75c02a…`**。该构建已实现 C-1（Y≤10 守卫 + `end_rod` ≥4 / `purpur_block` ≥8 / `end_stone_bricks` ≥16 计数），本清单 B 段是它的验收用例。
- 性质：**只做验收，不改代码**。A 段测 `cosmic`/`noise` 的实机表现；B 段测 C-1 的五条临界限是否按预期拦截。
- 硬约束：同一存档同一时刻**只允许 1 只 Boss**；亚波伦拍完立即清除，再进末地。

> 判据分「应然」（RF 4.9 字节码语义）与「实然」（`9c51ed87` 预期）。两列**应当一致**：基线通过，Y=11 / end_rod 3 / purpur 7 / bricks 15 / 展示框 3 全部**静默失败**。任何一条「该失败却通过」都是 C-1 回归，必须单独记录现象（截图 + `/data get block` 输出 + 当时的方块清单）。

---

## 0. 前置（进存档后立刻执行）

```
/gamemode creative
/gamerule doMobSpawning false
/gamerule doFireTick false
/time set noon
/weather clear
/execute if entity @e[type=goety:apostle] run say 警告：存档里已有亚波伦
```

- 若最后一条有输出，先确认是不是 A 段要用的那一只；若是多余个体：`/kill @e[type=goety:apostle]`。
- 建议先复制一份存档做备份（关游戏后复制 `saves/apollyon_ref` 整个目录）。

---

## A 段：cosmic + noise（主世界，现有亚波伦）

### A.1 确认标记

```
/data get entity @e[type=goety:apostle,limit=1] isApollyon
```

- 输出 `1b` → 跳到 A.2。
- 输出 `0b` 或无输出：
  - 无输出说明存档里没有存活亚波伦 → 见本文末尾「替代方案」。
  - `0b` →

```
/data merge entity @e[type=goety:apostle,limit=1] {isApollyon:true,deathPerformance:-1}
/data get entity @e[type=goety:apostle,limit=1] isApollyon
/data get entity @e[type=goety:apostle,limit=1] deathPerformance
```

- `deathPerformance` 必须是 `-1`（或不存在）。若为 `0` 或正数，实体会 `setInvulnerable(true)+setNoAi(true)`，打不掉血、血条异常。
- `/data merge entity` 走 `Entity#load`，正常**立即生效**；若属性没变（`/attribute … minecraft:generic.max_health get` 仍是旧值），离开 128 格让区块卸载再回来，或退出重进。

### A.2 站到能看见血条的位置

```
/execute at @e[type=goety:apostle,limit=1] run tp @s ~ ~ ~8
/attribute @e[type=goety:apostle,limit=1] minecraft:generic.max_health get
/data get entity @e[type=goety:apostle,limit=1] Health
```

- 期望：`max_health = 560.0`，`Health = 560.0f`（读档后被 `setApollyon(true)` 重置为满血）。
- 血条应出现在屏幕顶部（200×16，亚波伦专属样式）。没有条 → 先回 A.1 查 `isApollyon`；仍无 → 记录「血条未出现」并停止 A 段。

### A.3 拍 cosmic（星点滚动）

- 不按 `F1`（要保留血条）。
- **A1**：血条刚出现时立刻截一张 → `A1_bar_cosmic_t0.png`
- 等约 **3 秒**再截一张 → `A2_bar_cosmic_t3s.png`
- 判据：两张的血条星点/星云**位置应不同**（`time` 按毫秒推进）；若两张完全一致 → 记「cosmic 未动」。
- 建议同时记一条数值：

```
/gamerule sendCommandFeedback false
/data get entity @e[type=goety:apostle,limit=1] Health
/gamerule sendCommandFeedback true
```

### A.4 触发二阶段（拍 noise 溶解）

创造模式**空手**左键亚波伦一次：

- 移植端的创造攻击特判会把血直接设为 `max(1, health*0.5)`：560 → **280**（正好 50%）。
- 校验：

```
/data get entity @e[type=goety:apostle,limit=1] Health
```

期望 `280.0f`。若仍是 560 → 说明特判没触发（可能不是空手/不是创造/`deathPerformance` 未清），停下来记录。

- 血量 ≤50% 且玩家是它的目标时，`Apostle$SecondPhaseIndicator` 的 `canUse` 才为真 → 进入 `settingUpSecond` → 稍后 `secondPhase=true`，血条做 **1.2 s 溶解转场**。
- 连拍 5 张（间隔约 0.2 / 0.4 / 0.4 / 0.4 s）：
  - `A3_dissolve_0.2s.png`、`A4_dissolve_0.6s.png`、`A5_dissolve_1.0s.png`、`A6_dissolve_1.4s.png`、`A7_phase2_bar.png`
- 判据：
  - 溶解段应有 `noise` 颗粒/撕裂纹理覆盖血条区域（不是纯色渐变）。
  - 1.4 s 后血条应稳定在二阶段样式（无颗粒）。
  - 若完全没有溶解过程 → 记「noise 未观测到」，并记下 `Health` 与截图时刻。

### A.5 清除 Boss（必须）

```
/kill @e[type=goety:apostle]
/kill @e[type=goety_revelation:block_shaking_entity]
/execute if entity @e[type=goety:apostle] run say 仍有亚波伦，检查是否漏杀
```

- 最后一条**没有输出**即为清空成功；有输出就再执行一次 `/kill`。

---

## B 段：C-1 临界（末地，目标构建 `9c51ed87`）

> 本节所有「实然」列都以 **`9c51ed87…`（17,731,475 B / 1740 条目）** 为准。若你的实例仍是 `4e75c02a…` 或更早构建，五个失败用例会「全部通过」，那是旧构建的表现，不是回归，不要按本节判负。

### B.1 场地

在末地任意空地执行（示例锚点 **X=100, Y=10, Z=100**，换坐标时把所有 100 同步替换）：

```
/execute in minecraft:the_end run tp @s 100 12 100
/fill 88 9 88 112 9 112 minecraft:end_stone
```

- 平台用 `minecraft:end_stone`（**不计入**三类阈值；不要用 `end_stone_bricks` 当平台）。
- 平台的 25×25 已覆盖 ±8 判定立方体在水平面的投影，便于肉眼核对。

### B.2 最小祭坛（三要素 + 三类方块 + 4 展示框）

```
/setblock 100 9 100 goety:cursed_cage
/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]
/data merge block 100 9 100 {Souls:2000}
```

七个基座（`goety:pedestal`，与祭坛同高）：

```
/setblock 102 10 100 goety:pedestal
/setblock 98 10 100 goety:pedestal
/setblock 100 10 102 goety:pedestal
/setblock 100 10 98 goety:pedestal
/setblock 102 10 102 goety:pedestal
/setblock 98 10 98 goety:pedestal
/setblock 102 10 98 goety:pedestal
```

三类方块（**恰好** 4 / 8 / 16，全部在 ±8 内）：

```
# end_rod ×4        (dz = -4)
/setblock 103 10 96 minecraft:end_rod
/setblock 104 10 96 minecraft:end_rod
/setblock 105 10 96 minecraft:end_rod
/setblock 106 10 96 minecraft:end_rod

# purpur_block ×8   (dz = -4 / -5，x = 94..97)
/setblock 97 10 96 minecraft:purpur_block
/setblock 96 10 96 minecraft:purpur_block
/setblock 95 10 96 minecraft:purpur_block
/setblock 94 10 96 minecraft:purpur_block
/setblock 97 10 95 minecraft:purpur_block
/setblock 96 10 95 minecraft:purpur_block
/setblock 95 10 95 minecraft:purpur_block
/setblock 94 10 95 minecraft:purpur_block

# end_stone_bricks ×16 (dz = -5..-8，x = 103..106)
/fill 103 10 95 106 10 95 minecraft:end_stone_bricks
/fill 103 10 94 106 10 94 minecraft:end_stone_bricks
/fill 103 10 93 106 10 93 minecraft:end_stone_bricks
/fill 103 10 92 106 10 92 minecraft:end_stone_bricks
```

计数自查（三条都有输出才说明三类方块至少各有一个）：

```
/execute if block 106 10 96 minecraft:end_rod run say rod_ok
/execute if block 94 10 95 minecraft:purpur_block run say purpur_ok
/execute if block 106 10 92 minecraft:end_stone_bricks run say bricks_ok
```

> 手数更可靠：end_rod 4、purpur 8、bricks 16，**不要**在这块区域再放同类方块（尤其别用 purpur 当装饰）。

四个展示框（背板 + 框；框朝向即「贴着哪一面」）：

```
/setblock 104 10 100 minecraft:stone
/setblock  96 10 100 minecraft:stone
/setblock 100 10 104 minecraft:stone
/setblock 100 10  96 minecraft:stone

/summon minecraft:item_frame 105 10 100 {Facing:4b,Item:{id:"<SEAL1>",count:1}}
/summon minecraft:item_frame  95 10 100 {Facing:5b,Item:{id:"<SEAL2>",count:1}}
/summon minecraft:item_frame 100 10 105 {Facing:3b,Item:{id:"<SEAL3>",count:1}}
/summon minecraft:item_frame 100 10  95 {Facing:2b,Item:{id:"<SEAL4>",count:1}}
```

四件封印的来源（必须与存档一致，否则展示框判定永远不过）：

```
<实例目录>/saves/apollyon_ref/data/goety_revelation_the_end_puzzle.dat
```

- 用 NBT 查看器读 `Puzzle1`…`Puzzle4`（字符串 id），逐字填进上面的 `<SEALn>`。
- **不改存档**的读法优先；若一定要改，先备份整个 `apollyon_ref` 目录，再把四个字段设为 `minecraft:end_stone`、`minecraft:bone`、`minecraft:iron_ingot`、`minecraft:red_flower`，然后重进世界（不会重新抽取）。
- 展示框里的物品只比对 `Item`，不看数量/NBT。

研究解锁 + 七项材料：

```
/goety research add @s forbidden
/goety research get @s

/give @s goety_revelation:dimensional_will
/give @s goety_revelation:the_needle
/give @s goety_revelation:eternal_watch
/give @s goety_revelation:mystery_fragment[goety_revelation:mystery_fragment_variant=0]
/give @s goety_revelation:mystery_fragment[goety_revelation:mystery_fragment_variant=1]
/give @s goety_revelation:mystery_fragment[goety_revelation:mystery_fragment_variant=2]
/give @s goety_revelation:mystery_fragment[goety_revelation:mystery_fragment_variant=3]
```

手持材料**逐个右键基座**，7 个基座各 1 件（最稳，不依赖基座 NBT 字段名）。

### B.3 每组测试的固定动作

1. `/give @s goety_revelation:ascension_halo`（只需一次，后续复用）
2. 手持 `ascension_halo` **右键祭坛**（`100 10 100`）
3. 2 秒内观察并记录下面三条，然后**立刻中止**，避免仪式跑完真的召出 Boss：

```
/data get block 100 10 100
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say 已启动
/setblock 100 10 100 minecraft:air
/kill @e[type=goety_revelation:block_shaking_entity]
/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]
```

**判据（每次都要写清）**：

| 观察项 | 怎么判 | 含义 |
|---|---|---|
| `lit: true` 或出现 `BlockShakingEntity` | `/data get block` 里 `lit=true`，或第 2 条有输出 | 仪式**已启动** |
| 血条/黑边/冰霜球 | 客户端画面 | 启动后的客户端表现（仅供旁证） |
| 无 `lit`、无实体、屏幕无变化 | — | **静默失败** |
| 底部 action bar 有红/灰字 | `info.goety_revelation.ritual.the_end.dimension` / `.the_end.seals` | 移植端显式拦下（维度/封印） |
| 有 `lit` 立刻回 false | 复测 `/data get block` | 被中止或条件瞬时满足后失败 |

> 中止三连要在截图后 **2 秒内**做完；**每次成功启动后必须在 2 秒内中止，不得让仪式跑完召出 Boss**（仪式完成会真的召唤亚波伦，违反「同一存档 1 只 Boss」）。

### B.4 测试矩阵（同一祭坛增删，不重搭）

| # | 用例 | 改动命令（在当前基线上） | 应然（RF 4.9） | 实然（`9c51ed87`，应与应然一致） | 截图 |
|---|---|---|---|---|---|
| B1 | 基线：4/8/16 + 4 框 + Y=10 | 无 | **通过** | **通过** | `B1_c1_baseline_pass.png` |
| B2 | Y=11 | `/setblock 100 11 100 goety:dark_altar_end_stone[lit=false]`<br>`/setblock 100 10 100 goety:cursed_cage`<br>`/setblock 100 9 100 minecraft:end_stone` | **静默失败**（`getY()>10 → false`） | **静默失败**；若通过 → **C-1 回归** | `B2_y11_must_fail.png` |
| B2r | 还原到 Y=10 | `/setblock 100 11 100 minecraft:air`<br>`/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]`<br>`/setblock 100 9 100 goety:cursed_cage` | 通过 | 通过 | — |
| B3 | end_rod 3 | `/setblock 103 10 96 minecraft:air` | **静默失败** | **静默失败**；若通过 → **C-1 回归** | `B3_endrod3_must_fail.png` |
| B4 | end_rod 4 | `/setblock 103 10 96 minecraft:end_rod` | 通过 | 通过 | `B4_endrod4_pass.png` |
| B5 | purpur 7 | `/setblock 94 10 95 minecraft:air` | **静默失败** | **静默失败**；若通过 → **C-1 回归** | `B5_purpur7_must_fail.png` |
| B6 | purpur 8 | `/setblock 94 10 95 minecraft:purpur_block` | 通过 | 通过 | `B6_purpur8_pass.png` |
| B7 | bricks 15 | `/setblock 103 10 92 minecraft:air` | **静默失败** | **静默失败**；若通过 → **C-1 回归** | `B7_bricks15_must_fail.png` |
| B8 | bricks 16 | `/setblock 103 10 92 minecraft:end_stone_bricks` | 通过 | 通过 | `B8_bricks16_pass.png` |
| B9 | 展示框 3 | `/kill @e[type=minecraft:item_frame,distance=..20]` 后重放 3 个框（或清空其中一个的 `Item`） | **静默失败** | **静默失败**（应出现 `…the_end.seals` 提示）；若通过 → **C-1 回归** | `B9_frames3_must_fail.png` |
| B10 | 展示框 4 | 补回第 4 个框 | 通过 | 通过 | `B10_frames4_pass.png` |

- 每次测完都执行 B.3 的中止三连，再改下一个条件。
- **每次成功启动后必须在 2 秒内中止**（`setblock air` + `kill block_shaking_entity`），不得让仪式跑完召出 Boss。
- B9 最快做法：`/data merge entity @e[type=minecraft:item_frame,limit=1,sort=nearest] {Item:{id:"minecraft:air",count:0}}`（或直接 `/kill` 最近的一个框），只留 3 个有效封印。
- **Y 用例的额外注意**：Y=11 时诅咒之笼要在 `100 10 100`（祭坛正下方），原来的 `100 9 100` 换成 `minecraft:end_stone`，否则会变成「囚笼不贴祭坛」的另一种失败，归因不清。
- 若 B1 就没启动，先排查：`/goety research get @s`、`/data get block 100 9 100`（`Souls`）、7 个基座是否都有物品、4 个框的 id 是否与 `.dat` 一致、是否在末地。**B1 不过时后续全部作废**。

### B.5 预期结论怎么落（`9c51ed87` 构建）

- B1 通过、B2/B3/B5/B7/B9 全部静默失败 → C-1 验收通过，五条临界限都生效。
- B2/B3/B5/B7 任一条「通过（启动）」→ **C-1 回归**：说明 Y 守卫或某一类方块计数在该构建没生效。记录：用例号、`/data get block 100 10 100` 的 `lit`、`/execute if entity` 输出、当时三类方块的实际数量（逐一点数）、截图。
- B9「通过（启动）」→ 展示框判定回归（`4e75c02a…` 及更早构建的展示框拦截是正常的，属本次新构建引入，优先怀疑改动波及封印比对分支）。
- 失败但 action bar 有 `…the_end.dimension` → 维度判定提前拦下，用例作废（先确认自己确实在末地）。
- 失败但 action bar 有 `…the_end.seals` → 展示框判定拦下；若此时 B3/B5/B7 也失败，需确认提示是封印而不是方块计数（计数当前无提示，属静默）。

---

## C. 截图清单（统一命名，放在 `compare/one-save-cosmic-c1/`）

| 文件 | 内容 |
|---|---|
| `A1_bar_cosmic_t0.png` | 亚波伦血条初现（cosmic 第 1 帧） |
| `A2_bar_cosmic_t3s.png` | 3 秒后（星点应移动） |
| `A3_dissolve_0.2s.png` ~ `A5_dissolve_1.0s.png` | 二阶段溶解过程（noise） |
| `A6_dissolve_1.4s.png` / `A7_phase2_bar.png` | 溶解结束 / 二阶段稳定条 |
| `B0_setup_overview.png` | 祭坛全景（含三类方块与 4 框） |
| `B1_c1_baseline_pass.png` | 基线启动（lit / 抖动 / 黑边） |
| `B2_y11_must_fail.png` | Y=11（应静默失败） |
| `B3_endrod3_must_fail.png` / `B4_endrod4_pass.png` | end_rod 3 / 4 |
| `B5_purpur7_must_fail.png` / `B6_purpur8_pass.png` | purpur 7 / 8 |
| `B7_bricks15_must_fail.png` / `B8_bricks16_pass.png` | bricks 15 / 16 |
| `B9_frames3_must_fail.png` / `B10_frames4_pass.png` | 展示框 3 / 4 |
| `B_log.txt`（可选） | 每组的 `/data get block` 输出与 action bar 文字 |

---

## D. 清理

```
/kill @e[type=goety:apostle]
/kill @e[type=goety_revelation:block_shaking_entity]
/kill @e[type=minecraft:item_frame]
/fill 88 10 88 112 12 112 minecraft:air
/fill 88 9 88 112 9 112 minecraft:air
/gamerule doMobSpawning true
/gamerule doFireTick true
/time set day
/weather clear
/gamemode survival
```

- 研究/物品不需要还原（`/goety research remove @s forbidden` 可选）。
- 若改过 `.dat`：用备份的 `apollyon_ref` 目录整体覆盖回去。

---

## E. 若存档里没有存活亚波伦（替代方案）

```
/summon goety:apostle 100 70 100
/data merge entity @e[type=goety:apostle,limit=1] {isApollyon:true,deathPerformance:-1}
/attribute @e[type=goety:apostle,limit=1] minecraft:generic.max_health get
```

- 期望 `560.0`。若仍是 100（Goety 默认），说明 merge 没生效 → 离开 128 格再回来。
- **验证性质变化**：这条路径测的是「渲染层对 `isApollyon` 标记的响应」，**不能**再声称验证了「1.20.1 存档继承 + 数据修复」，也不能覆盖 `apollyon_ref` 里原有个体的 NBT 兼容性。汇报时必须写明用的是 `/summon` 替代。
- A 段其余步骤（A.2–A.5）完全相同。

---

## F. 预计耗时与顺序

| 段 | 内容 | 预计 |
|---|---|---|
| 前置 | 备份、游戏规则、确认个体 | 3–5 分钟 |
| A | 标记 → 传送 → 2 张 cosmic → 二阶段 → 4 张溶解 → 清除 | 5–10 分钟 |
| B | 搭场（约 40 条命令）+ 7 组用例 + 每组复位 | 20–35 分钟 |
| 清理 | 收尾命令 + 截图归档 | 3 分钟 |

总计约 **35–55 分钟**。若 B1 基线不通过，停在 B1 排查，不要继续后面的用例。

---

## G. 已知前提（写进汇报，避免误判）

1. `cosmic`/`noise` 只在亚波伦血条出现时才有画面；血条由 `BossBarApollyonMixin` 在 `isApollyon` 为真时接管，无距离判定。
2. 二阶段触发是「血量 ≤ 50% **且** 玩家是目标」的 Goal 判定，不是纯血量脚本；创造空手左键一次正好到 280。
3. C-1 的 Y 守卫：**按 RF 4.9 字节码保留 `Y ≤ 10`**（`pos.getY() > 10 → return false`，`pos` 为祭坛方块坐标），与旧记录「要求 Y>10」相反；`9c51ed87` 已按字节码实现。**2026-12-22 用户决策：把祭坛搬到 Y ≤ 10 后重试，不再改代码**（不撤回 Y 守卫）。B2 的判据就是**应静默失败；若通过则判回归**，不再作为「现状观察」。仍未做 1.20.1 主岛对照（原作是否故意要求低空），属**可选项**，不阻塞本清单。
4. 三类方块阈值只在**祭坛中心 ±RANGEI（8）的立方体**内计数，平台、基座、展示框背板都不计入。
5. 本清单的 B 段只对 `9c51ed87…`（17,731,475 B / 1740 条目）有效；用 `4e75c02a…` 或更早构建跑，五个失败用例会全部通过，属构建版本不符，不算回归。

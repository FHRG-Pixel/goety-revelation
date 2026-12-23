# 单存档验收：cosmic / noise（A 段）+ C-1 临界（B 段）

- 版本：2026-12-22（B 段预期已按 `9c51ed87` 构建更新）；**2026-12-24 修订 B.2 灵魂写法与 B.3 中止/判据**（`lit` 语义更正，见附录 H）；**2026-12-24 已对被测 jar 本体反编译核对 C-1 四条判定**（见附录 I）
- 适用：本机 1.21.1 测试实例，存档 `apollyon_ref`（由 1.20.1 的 `新的世界 (5)` 复制而来）
- **目标构建：`9c51ed87…`（17,731,475 B / SHA-256 `9c51ed8710672db6588de5f822354d1dc4f13c90b2c8b570189e1891cbb49983`）**，不是 `4e75c02a…`。**该 jar 已实测核对：确实含 Y≤10 守卫 + `end_rod` ≥4 / `purpur_block` ≥8 / `end_stone_bricks` ≥16 计数 + 四展示框判定**（附录 I 给出字节码偏移），本清单 B 段是它的验收用例。
- 性质：**只做验收，不改代码**。A 段测 `cosmic`/`noise` 的实机表现；B 段测 C-1 的五条临界限是否按预期拦截。
- 硬约束：同一存档同一时刻**只允许 1 只 Boss**；亚波伦拍完立即清除，再进末地。

> **B 段执行状态（2026-12-24 复跑，最终）**：**B1.3 + B2–B10 共 10/10 PASS**——B1.3 用「双右键」中止（两次右键间隔 1281 ms，同 tick 清虚影，随后 `AUTO_ALTAR_REMOVED`，>5 s 无产物）；B2/B3/B5/B7 四个负向门槛（Y=11、端杆 3、紫珀 7、砖 15）全部**静默拒绝**（空槽、无虚影、无产物）；B4/B6/B8/B10 四个恢复对照真实启动并安全中止（双右键间隔 1533 / 1242 / 1320 / 1371 ms）；B9 仅 3 个封印时拒绝并提示「祭坛附近需要陈列四件封印物品。」。**C-1 闸门关闭**。
> 历史记录保留：上一轮 B1.3 曾判 `SAFETY_VIOLATION`（超 2 s + 以 `lit` 判中止三次误判 `STILL_LIT`，后经 `setblock air`/`fill air` 也被占用祭坛拒绝而阻断），该 FAIL 已由本轮取代，**旧中止判据作废**（见 B.3 与附录 J）。逐条过程见 `docs/单存档验收-运行记录-B段-20261224.md`。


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

> 本节所有「实然」列都以 **`9c51ed87…`（17,731,475 B，SHA-256 `9c51ed87…b49983`）** 为准。若你的实例仍是 `4e75c02a…` 或更早构建，五个失败用例会「全部通过」，那是旧构建的表现，不是回归，不要按本节判负。上表「应然」列已由被测 jar 字节码逐条核对（附录 I）。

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
```

灵魂来源（**2026-12-24 更正**：`/data merge block … {Souls:…}` 是无效写法）——诅咒之笼的 BE 只持久化 `item` 字段，没有任何顶层 `Souls` 键；写进去的是无人读取的野键，读回即消失。灵魂必须来自**插进笼子里的灵魂图腾**的 `custom_data.Souls`：

```
/data merge block 100 9 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}
/data get block 100 9 100
```

- 读回应为 `{id:"goety:cursed_cage", item:{id:"goety:totem_of_souls", components:{"minecraft:custom_data":{"Max Souls":10000,Souls:10000}}}, y:9}`。
- **≥5000** 才够跑完：`the_end_ritual.json` 的 `soulCost=1000`，`duration=100` tick，祭坛每 20 tick 扣一次 → 5 次共 5000。
- `checkCage()` 只要求「笼内有物品 **且** `getSouls()>0`」，低于 5000 也能**启动**，但会在某个 20 tick 扣费点因余额不足而播 action bar `info.goety.ritual.noSouls.fail` 并 `stopRitual(false)`——看起来像「莫名中止」，别误判成 C-1 相关。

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
3. 2 秒内记录「启动证据」→ **立刻按下面的双右键中止流程收场**。

**启动证据（唯一有效判据）**：

```
/data get block 100 10 100 inventory
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say 已启动
```

- `inventory.Items[0]` 变成 `goety_revelation:ascension_halo` = 仪式**已启动**（`startRitual` 把激活物 split(1) 塞进槽位 0）。
- `BlockShakingEntity` 出现是旁证：它在 `TheEndRitualType.getRequirement` 里生成（`spawnAt` 有 3×3×3 去重），`activate` 每次右键只走一次，所以「有实体」只代表当次右键通过了门槛。
- **实体 id 必须是 `goety_revelation:block_shaking_entity`**：Goety 3.2.3 的 jar 里根本没有 `block_shaking_entity`（无类、无资源），写成 `goety:block_shaking_entity` 时这条 `/kill` 匹配不到实体（或直接解析报错），等于空操作（该实体 120 tick 后也会自己 `discard`，所以不影响安全，只影响校验的可信度）。

**正式中止流程：双右键（2026-12-24 实测通过，替换全部旧写法）**

第 1 步 — 再右键祭坛一次取回激活物（`DarkAltarBlock#useItemOn` 见槽 0 非空即 `removeItem` → `clearRitual`，仪式立刻停止；这条路径**不**调 `Ritual.interrupt`，也不会掉落物品）：

```
/data get block 100 10 100 inventory
/kill @e[type=goety_revelation:block_shaking_entity]
```

第 2 步 — 确认槽位已空后移除祭坛（**占用中的祭坛拆不掉**，见下）：

```
/setblock 100 10 100 minecraft:air
```

校验（前三条立即读，第四条等 ≥5 s）：

```
/execute if block 100 10 100 minecraft:air run say ABORT_ALTAR_GONE
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say ABORT_SHAKE_REMAINS
/execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:ascension_halo"}}] run say NOTE_CATALYST_ON_PLAYER
/execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:halo_of_the_end"}}] run say ABORT_CRAFTED_BAD
```

| 回执 | 含义 |
|---|---|
| `inventory` 里 `Items` 不再有 `Items[0]` | 激活物已取回 = 仪式已停（`clearRitual`） |
| `ABORT_ALTAR_GONE` | 空槽后 `setblock air` 成功；随后 `onRemove` 再补一次 `stopRitual(false)` |
| 无 `ABORT_SHAKE_REMAINS` | 抖动虚影已清空 |
| 无 `ABORT_CRAFTED_BAD`（等 ≥5 s 再读一次） | 仪式没有偷偷跑完产出 `halo_of_the_end` |

> **两条已作废的旧判据（2026-12-24 实测）**
> 1. **`lit` 不能判仪式状态**：`tick()` 末尾每 tick 都执行 `setValue(LIT, checkCage())`，`lit` = 「祭坛正下方有非空且带灵魂的诅咒之笼」。场上有灵魂图腾时它**恒为 true**，`/setblock …[lit=false]` 压不住（下一 tick 就回 true）。这正是历史 B1.3 三次 `STILL_LIT` 的原因，不是状态未写回。
> 2. **占用中的祭坛无法用 `setblock air` / `fill air` 移除**：实测回执「无法放置方块」/「没有方块被填充」；第二次右键取回激活物、槽位变空后，同一命令立即可用。因此「先拆方块再清实体」的旧三连在这版构建上不可靠，历史 B1.3 的 `ABORT_ALTAR_NOT_GONE` 属**判据缺陷**，不是 C-1 功能缺陷。该行为单列在附录 J.3 待复核。
>
> 其余同前：`currentTime` 只在 `writeNetwork`（只有 Jade/客户端能读），`/data get block … currentTime` 读不到；读 blockstate 要用 `/execute if block 100 10 100 goety:dark_altar_end_stone[lit=true]`（`if block` 要写全方块 id）。

> 中止要在截图后 **2 秒内**做完。**C-1 这条 `the_end_ritual.json` 是 `goety:craft` 型仪式（产出 `halo_of_the_end`，`duration=100`、`soulCost=1000`），不会召唤亚波伦**；「同一存档只允许 1 只 Boss」的硬约束仍然有效，但它约束的是 A 段/A.5 与召唤类仪式，不是本条。仪式跑完仍会消耗 7 件基座材料 + 5000 灵魂并产出物品，所以本轮仍要求中止。

**判据（每次都要写清）**：

| 观察项 | 怎么判 | 含义 |
|---|---|---|
| `inventory.Items[0]` 是 `ascension_halo`，且出现 `BlockShakingEntity` | 见上面「启动证据」 | 仪式**已启动** |
| 火焰 + 黑色粒子（TOTEM_EFFECT） | 客户端画面 | 启动后的表现，仅供旁证（`lit=true` 但**没有**火焰 = 没在跑） |
| 槽位仍为空、无实体、屏幕无变化 | — | **静默失败** |
| 底部 action bar 有红/灰字 | `info.goety_revelation.ritual.the_end.dimension` / `.the_end.seals` | 移植端显式拦下（维度/封印） |
| 启动后槽位在 2 s 内自己变空 | 复测 `inventory` | 被 `Ritual.isValid`/灵魂不足/牺牲条件判负，走了 `stopRitual(false)` |


### B.4 测试矩阵（同一祭坛增删，不重搭）

| # | 用例 | 改动命令（在当前基线上） | 应然（RF 4.9） | 实然（`9c51ed87`，2026-12-24 复跑） | 截图 |
|---|---|---|---|---|---|
| B1 | 基线：4/8/16 + 4 框 + Y=10 | 无 | **通过** | **PASS**：启动，槽 0 有 `ascension_halo`、`currentTime` 到 40 | `B1_c1_baseline_pass.png` |
| B1.3 | 双右键中止（基线） | 第 1 步再右键取回 + 清虚影；第 2 步 `setblock air` | 中止成功 | **PASS**：两次右键间隔 1281 ms；同 tick `AUTO_DETECT`+kill；随后 `AUTO_ALTAR_REMOVED`；`B13_NO_CRAFTED_5S` | `B1_3_auto_right_validated.png`、`B1_3_no_crafted_5s.png` |
| B2 | Y=11 | `/setblock 100 11 100 goety:dark_altar_end_stone[lit=false]`<br>`/setblock 100 10 100 goety:cursed_cage`<br>`/setblock 100 9 100 minecraft:end_stone` | **静默失败**（`getY()>10 → false`） | **PASS（静默拒绝）**：两次尝试后 `Items: []`、无虚影、无产物、无提示 | `B2_result.png` |
| B2r | 还原到 Y=10 | `/setblock 100 11 100 minecraft:air`<br>`/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]`<br>`/setblock 100 9 100 goety:cursed_cage` | 通过 | 由 B3 用例顺带完成（B3 前恢复原状） | — |
| B3 | end_rod 3 | `/setblock 103 10 96 minecraft:air` | **静默失败** | **PASS（静默拒绝）**：空槽、无 `AUTO_DETECT`、无虚影/产物、无提示 | `B3_result.png` |
| B4 | end_rod 4 | `/setblock 103 10 96 minecraft:end_rod` | 通过 | **PASS**：03:45:31.250 `AUTO_DETECT`+kill → 槽 0 光环 → 间隔 **1533 ms** → `AUTO_ALTAR_REMOVED` | `B4_result.png` |
| B5 | purpur 7 | `/setblock 94 10 95 minecraft:air` | **静默失败** | **PASS（静默拒绝）**：空槽、无虚影/产物、无提示 | `B5_result.png` |
| B6 | purpur 8 | `/setblock 94 10 95 minecraft:purpur_block` | 通过 | **PASS**：间隔 **1242 ms**，`AUTO_ALTAR_REMOVED` | `B6_result.png` |
| B7 | bricks 15 | `/setblock 103 10 92 minecraft:air` | **静默失败** | **PASS（静默拒绝）**：空槽、无虚影/产物、无提示 | `B7_result.png` |
| B8 | bricks 16 | `/setblock 103 10 92 minecraft:end_stone_bricks` | 通过 | **PASS**：间隔 **1320 ms**，`AUTO_ALTAR_REMOVED` | `B8_result.png` |
| B9 | 展示框 3 | `/kill @e[type=minecraft:item_frame,distance=..20]` 后重放 3 个框（或清空其中一个的 `Item`） | **静默失败** | **PASS（拒绝 + 提示）**：空槽、无虚影/产物；action bar 显示「祭坛附近需要陈列四件封印物品。」 | `B9_result.png`、`B9_seals_prompt_cua.jpg` |
| B10 | 展示框 4 | 补回第 4 个框 | 通过 | **PASS**：04:01:01.150 `AUTO_DETECT`+kill → 间隔 **1371 ms** → `AUTO_ALTAR_REMOVED`（04:01:02.551） | `B10_result.png` |

- 每次测完都执行 B.3 的**双右键中止**（右键取回 → 清虚影 → 空槽后 `setblock air` + 四条校验），再改下一个条件。
- 上表「应然」列已由被测 jar 字节码核对（附录 I）：**Y 与三类计数失败都是静默的（没有 action bar、也不会生成抖动虚影）**，只有四封印失败会弹 `…the_end.seals`。本轮实跑与之一致。
- **每次成功启动后必须在 2 秒内中止**；本轮四个正向用例的中止间隔为 1533 / 1242 / 1320 / 1371 ms（B1.3 为 1281 ms），全部 < 2 s。
- **每组开始前必须重新右键把 `ascension_halo` 放回**：双右键中止会把激活物还给玩家（不掉在地上），不用 `/give`；`/setblock …[lit=false]` 压不住 `lit`（见 B.3）。
- B9 最快做法：`/data merge entity @e[type=minecraft:item_frame,limit=1,sort=nearest] {Item:{id:"minecraft:air",count:0}}`（或直接 `/kill` 最近的一个框），只留 3 个有效封印。
- **Y 用例的额外注意**：Y=11 时诅咒之笼要在 `100 10 100`（祭坛正下方），原来的 `100 9 100` 换成 `minecraft:end_stone`，否则会变成「囚笼不贴祭坛」的另一种失败，归因不清。
- 若 B1 就没启动，先排查：`/goety research get @s`、`/data get block 100 9 100`（读 `item.components."minecraft:custom_data".Souls`，**不是**顶层 `Souls`）、7 个基座是否都有物品（`inventory.Items`）、4 个框的 id 是否与 `.dat` 一致、是否在末地。**B1 不过时后续全部作废**。

### B.5 预期结论怎么落（`9c51ed87` 构建）

- B1 通过、B2/B3/B5/B7/B9 全部静默失败 → C-1 验收通过，五条临界限都生效。
- B2/B3/B5/B7 任一条「通过（启动）」→ **C-1 回归**：说明 Y 守卫或某一类方块计数在该构建没生效。记录：用例号、`/data get block 100 10 100 inventory`（看槽位是否有激活物）、`/execute if entity @e[type=goety_revelation:block_shaking_entity]` 输出、当时三类方块的实际数量（逐一点数）、截图。**不要再用 `lit` 做记录字段**（它是「笼子有效」而不是「仪式在跑」）。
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
| `B1_c1_baseline_pass.png` | 基线启动（槽位有激活物 / 抖动虚影 / 火焰粒子） |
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
5. 本清单的 B 段只对 `9c51ed87…`（17,731,475 B，SHA-256 `9c51ed87…b49983`）有效；用 `4e75c02a…` 或更早构建跑，五个失败用例会全部通过，属构建版本不符，不算回归。该 jar 已反编译核对，四条判定齐备（附录 I）。

---

## H. `lit` 的真实语义（2026-12-24 字节码定论，B1.3 误判的根因）

**结论：`lit` 不是「仪式正在运行」，而是「祭坛正下方有一个非空且带灵魂的诅咒之笼」。** 因此 `lit=true` 在本清单的场地上是**常态**，永远不能用来判「仪式已启动」或「仪式已中止」。

取证对象与方式（均为只读静态分析，未改代码、未构建、未开游戏）：

| 侧 | 来源 | 取证点 |
|---|---|---|
| 移植依赖 | Goety **3.2.3**（1.21.1 NeoForge，`Implementation-Title: GoetyPort1211Neoforge`，2026-11-17 构建；本地 Gradle 缓存 `curse.maven/goety-586095/9668015`） | `DarkAltarBlockEntity#tick` 尾部；`#stopRitual(boolean)`；`#clearRitual`；`#removeItem(LivingEntity)`；`#checkCage`；`DarkAltarBlock#useItemOn/onRemove` |
| 原作 | Goety **2.5.60.6**（1.20.1 Forge，`Implementation-Title: Goety 2.0 - 1.20.1`，2026-11-07 构建） | 同名类同名方法，逐条对照 |

关键字节码（`javap -p -c`，偏移量为方法内偏移）：

1. `DarkAltarBlockEntity.tick()` 开头 `0: checkCage() → istore_1`；**末尾 1036–1065 执行** `level.setBlock(pos, getBlockState().setValue(DarkAltarBlock.LIT, <istore_1>), 3)`，是方法里唯一一处 `LIT` 写入。会跳过这次写回的只有 7 处提前 `return`：`level == null`、`remainingAdditionalIngredients == null`、`Ritual.isPending`、`Ritual.isValid` 失败（先 `stopRitual(false)`）、牺牲未满足、灵魂不足以扣费（`info.goety.ritual.noSouls.fail` + `stopRitual(false)`）、附魔经验不足（`info.goety.ritual.noXP.fail` + `stopRitual(false)`）。**没有一处 `return` 会把 `LIT` 写成 false。**
2. `checkCage()`：取 `pos.below()` 的方块，必须是 `goety:cursed_cage` 且 BE 为 `CursedCageBlockEntity`，且 **`getItem()` 非空 且 `getSouls() > 0`** 才返回 true。
3. `stopRitual(boolean)`：只做 `Ritual.finish/interrupt` + `clearRitual()` + `setChanged()` + `markNetworkDirty()`，**全方法没有一次 `setBlock`/`LIT` 写入**。
4. `clearRitual()`：把 `currentRitualRecipe/currentRitualRecipeId/castingPlayer(Id)/currentTime/sacrificeProvided/structureTime/experienceTaken/findStructurePos/structureSearchFailed` 归零，**不碰 blockstate**。
5. `removeItem(LivingEntity)`（右键取出激活物）：把槽 0 的物品塞回玩家/掉落，然后**直接** `clearRitual()`（注意：它**不**调 `Ritual.interrupt`，走的是「静默清空」路径）。
6. `DarkAltarBlock.onRemove`（祭坛被破坏/替换）：BE 是 `DarkAltarBlockEntity` 时调 `stopRitual(false)`，服务端再 `dropInventoryItems` 把槽内激活物掉出来。
7. `DarkAltarBlock.useItemOn`：**槽 0 非空就先 `removeItem(player)` 并返回 SUCCESS**（这是「取回物品」中止路径）；槽 0 为空且手上有物才走 `activate()`；空手 + 蹲下只切 `showArea`。
8. `activate()` 在偏移 189 调 `RitualRequirements.getProperStructure(craftType, player, be, pos, level)`，那里才分发到 `IRitualType#getRequirement` —— **`getRequirement` 只在右键激活时跑一次，不在 `tick` 里跑**，所以移植侧在 `getRequirement` 里 `spawnAt` 的 `BlockShakingEntity`（3×3×3 去重、寿命 120 tick）不会每 tick 增殖。
9. **1.20.1 2.5.60.6 的上述 1–8 条与 3.2.3 逐条同构**（`tick` 尾部同样是 `1058–1087` 写 `LIT = checkCage()`；`stopRitual`、`clearRitual`、`removeItem`、`onRemove`、`useItemOn` 行为一致）。

由此可解释 B1.3 的全部现象，且**不是移植回归**：

- `/setblock … air` 之后重新 `setblock dark_altar_end_stone[lit=false]`：新 BE 在下一次 `tick`（≤50 ms）就会把 `LIT` 重算成 `checkCage()`；此时笼子里的 `totem_of_souls` 还在、`Souls` 仍 >0 → **`lit` 必然回到 true**。三次重试结果一致是确定性的，不是「状态没写回」。
- 同时 `currentTime=0`、槽位空、火焰消失：这三条恰好证明仪式**确实已停止**（`stopRitual`/`clearRitual` 生效；火焰粒子只在 `currentRitualRecipe != null` 分支里发）。
- 「杀死 `BlockShakingEntity`」对仪式**没有任何作用**：它是纯装饰实体（端口 `BlockShakingEntity` 与祭坛状态零耦合），只影响画面。

**遗留（不在本轮范围）**：

- `DarkAltarBlockEntityMixin` 只给 `stopRitual` 的 12 个调用点补发 `StopRitualEvent`，`removeItem`→`clearRitual` 这条「取回物品中止」路径**不会**发事件；原作 RF 4.9 是否同样漏发待 1.20.1 侧确认。
- 本仓快照（单提交 `a8a390d`）的 `TheEndRitualType` 只实现「维度 + 四封印」，**没有** Y≤10 守卫与三类方块计数；但**被测 jar `9c51ed87` 里有**（附录 I）。也就是说仓库源码快照与被测二进制不同步 —— 复跑时以 jar 字节码为准（附录 I），并提醒维护方把这两段判定回灌进仓库。

---

## I. 被测 jar `9c51ed87` 的 C-1 判定核对（2026-12-24，只读反编译）

被测二进制：`/home/trae/handoff/b1-abort-20261224/goety-revelation-0.1.0-9c51ed87.jar`
= 17,731,475 B，SHA-256 `9c51ed8710672db6588de5f822354d1dc4f13c90b2c8b570189e1891cbb49983`（与 `builds-20261222/` 原件同大小同哈希）。核对方式：`javap -p -c com/goetyrevelation/ritual/TheEndRitualType.class`，偏移为 `getRequirement(RitualBlockEntity, Player, BlockPos, Level)` 方法内偏移。

| 判定 | 是否在 jar 内 | 字节码证据 | 失败时表现 |
|---|---|---|---|
| 维度 = 末地 | 有 | `0–26`：`level.dimension() != Level.END` → action bar `info.goety_revelation.ritual.the_end.dimension`，`return false` | 有提示 |
| **Y ≤ 10** | **有** | `27–37`：`pos.getY()`、`bipush 10`、`if_icmple 38`，否则 `iconst_0 / ireturn` | **静默**（无提示、无实体） |
| **`end_rod` ≥ 4** | **有** | `38–164` 计数循环；`167–170`：`endRod < 4 → 187 (return false)` | **静默** |
| **`purpur_block` ≥ 8** | **有** | `173–177`：`purpur < 8 → 187 (return false)` | **静默** |
| **`end_stone_bricks` ≥ 16** | **有** | `180–184`：`bricks < 16 → 187 (return false)`（≥16 才跳 189） | **静默** |
| **四个展示框** | **有** | `189–331`：`boolean[4] found`，`AABB.ofSize(atCenterOf(pos), 2*Ritual.range()+1, …, …)` 内 `getEntitiesOfClass(ItemFrame)`，逐框用 `ItemStack.is(PuzzleContext.get(i))` 置位；`343–381` 任一 `false` → action bar `info.goety_revelation.ritual.the_end.seals`，`return false` | 有提示 |
| 通过后生成抖动虚影 | 有 | `384–397`：`BlockShakingEntity.spawnAt(level, pos, level.getBlockState(pos), 120)`，`return true` | — |

计数范围：`BlockPos.betweenClosed(pos.offset(-r,-r,-r), pos.offset(r,r,r))`，`r = Ritual.range()` = 配置项 `ritualRange`（Goety 3.2.3 `MainConfig`：`defineInRange("ritualRange", 8, 1, Integer.MAX_VALUE)`，注释写明 *Default: 8*）→ 默认 **17×17×17 = ±8**，与清单 G.4 一致；改配置会同时改这里和展示框 AABB。

判定顺序很重要（决定的正是 B 段的失败表现）：**维度 → Y → 三类计数 → 四封印 → 生成虚影**。所以 B2/B3/B5/B7 应「无提示、无实体、槽位不进物品」，只有 B9 会弹 `…the_end.seals`。

祭坛方块与 `lit` 的准确写法（Goety 3.2.3 资源核对）：

- 方块 id：`goety:dark_altar_end_stone`（祭坛有 10 个贴面变体 `dark_altar` / `_blackstone` / `_crypt_stone` / `_deepslate` / `_end_stone` / `_highrock` / `_marble` / `_nether_brick` / `_ominous_stone` / `_prismarine`，**都复用同一个 `DarkAltarBlock` 类与同一套 BE**，所以 C-1 判定与 `lit` 语义与选哪个变体无关）。
- 该方块的 blockstate JSON 只有 `lit=true` / `lit=false` 两个变体键；方块类另有 `waterlogged`、`occupied` 两个属性，但模型/判定都不依赖它们。
- 写法：`/execute if block 100 10 100 goety:dark_altar_end_stone[lit=true]`；放置时 `[lit=false]` 只是初始值，下一次 `tick` 就会按 `checkCage()` 重写（见附录 H）。

jar 内 `data/goety_revelation/recipe/the_end_ritual.json` 实测字段：

| 字段 | 值 |
|---|---|
| `type` / `ritual_type` | `goety:ritual` / `goety:craft` |
| `craftType` | `the_end`（→ 本类） |
| `soulCost` | **1000**（祭坛每 20 tick 扣一次，`duration=100` → 共 **5000**） |
| `duration` | **100** tick |
| `activation_item` | `goety_revelation:ascension_halo` |
| `research` | `forbidden` |
| `entity_to_sacrifice` | tag `goety_revelation:player` |
| `ingredients` | 7 项（`dimensional_will` / `the_needle` / `eternal_watch` / `mystery_fragment` ×4 变体） |
| `result` | **`goety_revelation:halo_of_the_end`**（craft 型，产物品，不召唤 Boss） |

---

## J. B 段复跑结果与中止流程定稿（2026-12-24 03:13–04:10）

### J.1 结果：B1.3 + B2–B10 共 10/10 PASS

| 用例 | 结果 | 关键读数 |
|---|---|---|
| B1.3 | **PASS** | 03:37:22.052 `AUTO_DETECT` + 同 tick kill；03:37:23.103 槽 0 = 光环；两次右键间隔 **1281 ms**；03:37:23.449 `AUTO_ALTAR_REMOVED`；`B13_NO_CRAFTED_5S` |
| B2 | PASS（静默拒绝） | `B2_ALTAR_Y11`、`B2_CAGE_Y10`；两次尝试后 `Items: []`、`B2_NO_SHAKE_OK`、`B2_ALTAR_PRESENT`、`B2_NO_CRAFTED`；无提示 |
| B3 | PASS（静默拒绝） | `B3_ROD3`；`Items: []`、`NEG_NO_SHAKE_OK`、`NEG_ALTAR_PRESENT`、`NEG_NO_CRAFTED` |
| B4 | PASS（启动并中止） | 03:45:31.250 → 03:45:32.416 槽 0 光环 → 间隔 **1533 ms** → 03:45:32.650 `AUTO_ALTAR_REMOVED` |
| B5 | PASS（静默拒绝） | `B5_PURPUR7`；空槽、无 `AUTO_DETECT`、无虚影/产物 |
| B6 | PASS（启动并中止） | 03:49:05.349 → 03:49:06.402 槽 0 光环 → 间隔 **1242 ms** → 03:49:06.600 `AUTO_ALTAR_REMOVED` |
| B7 | PASS（静默拒绝） | `B7_BRICKS15`；空槽、无 `AUTO_DETECT`、无虚影/产物 |
| B8 | PASS（启动并中止） | 03:52:44.200 → 03:52:45.306 槽 0 光环 → 间隔 **1320 ms** → 03:52:45.599 `AUTO_ALTAR_REMOVED` |
| B9 | PASS（拒绝 + 提示） | `B9_SEALS3`；空槽、无虚影/产物；action bar「祭坛附近需要陈列四件封印物品。」（`B9_seals_prompt_cua.jpg`） |
| B10 | PASS（启动并中止） | 04:01:01.150 → 04:01:02.265 槽 0 光环 → 间隔 **1371 ms** → 04:01:02.551 `AUTO_ALTAR_REMOVED` |

**C-1 闸门关闭。** 四条负向门槛（Y、端杆、紫珀、砖）均静默拒绝，与附录 I 的字节码一致；四封印缺少时既拒绝又提示；四个恢复对照都真实启动，且第二次右键全部 < 2 s。

### J.2 定稿的正式中止流程（双右键）

1. 首次右键启动 → `/data get block 100 10 100 inventory` 确认槽 0 是 `ascension_halo`；
2. **第二次右键**取回激活物（`removeItem` → `clearRitual`，仪式即刻停止，激活物回到玩家背包，不掉落）；
3. `/kill @e[type=goety_revelation:block_shaking_entity]`（检测命令块可在同 tick 自动完成）；
4. 槽位确认空后 `/setblock 100 10 100 minecraft:air`（自动化回执 `AUTO_ALTAR_REMOVED`）；
5. 校验 `ABORT_ALTAR_GONE` / 无 `ABORT_SHAKE_REMAINS` / 无 `ABORT_CRAFTED_BAD`（≥5 s 后）。

自动化实现要点：命令块检测 `goety_revelation:block_shaking_entity` 后同 tick `kill` 并置 `#seen=1`，再以「`#seen=1` 且祭坛槽位无 `Items[0]`」为条件执行 `setblock air`——这样**不会在启动前的天然空槽阶段误拆祭坛**。

### J.3 单列：占用中的祭坛无法用 `setblock air` / `fill air` 移除

- **实测回执**：占用时 `/setblock 100 10 100 minecraft:air` → 「无法放置方块」（02:56:10.583）；`/fill 100 10 100 100 10 100 minecraft:air replace` → 「没有方块被填充」（03:03:42.068）。
- **对照**：第二次右键取回激活物、槽位变空后，同一坐标的 `setblock air` 立即成功（03:37:23.449 `AUTO_ALTAR_REMOVED`；收场 `ALTAR_AIR_NOW`）。
- **性质**：作为**中止路径约束**记录，**不**归因为 C-1 门槛缺陷；它使历史 B1.3 的 `ABORT_ALTAR_GONE` 判据失效（判据本身依赖「先拆方块」）。
- **未复核**：本轮没有反编译定位「为什么占用态拒绝替换」；且「没有方块被填充」在 vanilla 语义下等价于「该位置已是空气」，与「祭坛仍在」存在张力。下一轮可用 `/execute if block 100 10 100 goety:dark_altar_end_stone run say HERE` 先确认现场、再单发 `setblock`，并在 1.20.1 侧同法复现，判断是 Goety 行为还是命令/坐标装置问题。

### J.4 遗留

1. **源码与 jar 不同步**：仓库 `TheEndRitualType.java` 缺 Y≤10 与三类计数，被测 jar 里齐全（附录 I）。本轮未改源码、未构建。
2. **中止流程改动只落在文档**（本文件、`docs/单存档验收-AI执行版.md`、`docs/单存档验收-运行记录-B段-20261224.md`），实现代码与自动化脚本未动。
3. **J.3 的机制未定位**（见上）。
4. **A 段未重跑**；B 段场地清理见运行记录。




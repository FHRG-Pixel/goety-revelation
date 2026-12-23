# 单存档验收（AI 执行版）：cosmic / noise + C-1

- 版本：2026-12-22；**2026-12-24 修订 B1.2/B1.3/B2.3 的启动判据与中止流程**（弃用 `lit` 判据与「占用中 setblock」中止，改双右键流程；原因见 B1.3 说明）
- 目标构建：`9c51ed87…` / **17,731,475 B** / SHA-256 `9c51ed8710672db6588de5f822354d1dc4f13c90b2c8b570189e1891cbb49983`
- 执行环境：本机 1.21.1 测试实例，存档 `apollyon_ref`
- 语义：**PASS 只由本文给出的命令回执或像素阈值判定**。无法机器判定的项一律进 §7「仅人眼」，不计 PASS。
- 失败即停：任一步 FAIL 立即中止后续步骤，跳到 §6 输出汇总与 §6.3 清理。

---

## 0. 构建校验（不通过则终止，不执行任何用例）

**S0.1 取 jar 路径与大小**

```
# Windows PowerShell
Get-Item "$env:APPDATA\.minecraft\mods\goety-revelation-*.jar" | Select-Object Name,Length
# Linux/macOS
stat -c '%n %s' ~/.minecraft/mods/goety-revelation-*.jar 2>/dev/null || ls -l ~/.minecraft/mods/goety-revelation-*.jar
```

- 期望回执：文件名含 `goety-revelation-0.1.0`；`Length` / 第二列 = **17731475**
- PASS：`17731475`
- FAIL：大小不符 → 记录实际值，**终止全部用例**

**S0.2 取 SHA-256**

```
# Windows
Get-FileHash "<上一步的完整路径>" -Algorithm SHA256
# Linux/macOS
sha256sum "<上一步的完整路径>"
```

- 期望回执：64 位十六进制，前 8 位 = **9c51ed87**
- PASS：前缀 `9c51ed87`
- FAIL：前缀不符 → 记录完整哈希，终止全部用例（哪怕大小相同）

**S0.3 记录基线**

```
# 仅存档，不改内容
cp -r ~/.minecraft/saves/apollyon_ref ~/.minecraft/saves/apollyon_ref.bak_ai
```

- 期望回执：目录存在，退出码 0（Windows 用资源管理器复制）
- PASS：`apollyon_ref.bak_ai` 存在
- FAIL：备份失败 → 终止（不允许在无备份状态下改 `.dat` 或跑 B 段）

---

## 1. 通用约定

1. **回执采集**：保持 `/gamerule sendCommandFeedback true`；所有判定基于聊天栏文本，匹配时用**子串包含**，大小写敏感。
2. **读数步骤**：每条 `/data get` 的期望字符串都在步骤里写死；实际输出需粘进证据文件。
3. **注入限次**：每种输入注入方式（真实鼠标 / 键盘注入 / 合成事件）最多尝试 **2 次**；两次都无效果 → 记 `ENV_FAIL`。
4. **环境熔断**：连续 **2 次** `ENV_FAIL`（窗口无响应、注入不生效、游戏崩溃）立即停止；整个验收最多允许重启游戏 **1 次**。
5. **证据落盘**：`evidence/<用例ID>_<时间戳>.{png,txt}`，`txt` 存当步所有命令输出原文。
6. **坐标约定**：末地锚点固定为 `100 10 100`，B 段所有相对坐标都以此为基准（不要改锚点，改了就重跑 B0）。
7. **禁止**：不得在 B 段某用例启动成功后继续放行 → 见 B.4 的 2 秒中止。

---

## 2. A 段：cosmic / noise

### A0 前置

```
/gamemode creative
/gamerule doMobSpawning false
/gamerule doFireTick false
/time set noon
/weather clear
```

- 期望回执：每条返回 `Gamerule … set to …` 或无错误文本
- PASS：5 条均无 `Unknown` / `Incorrect argument` / `error`
- FAIL：任一条报错 → `ENV_FAIL`，按 §1.3 重试上限处理

### A1 确认亚波伦存在

```
/data get entity @e[type=goety:apostle,limit=1] isApollyon
```

- 期望回执（任一）：`has the following entity data: 1b` / `has the following entity data: 0b`
- PASS-1b：`1b` → 跳到 A3
- PASS-0b：`0b` → 执行 A2
- FAIL：`No entity was found` → 记录 `NO_APOLLYON`，跳到 §5「替代路径」，A 段其余照跑

### A2 补标记（仅在 A1 = 0b 时执行）

```
/data merge entity @e[type=goety:apostle,limit=1] {isApollyon:true,deathPerformance:-1}
```

- 期望回执：`Modified entity data of Apostle`（或 `Modified entity`）
- PASS：回执含 `Modified`
- FAIL：`No entity was found` / `Unable to modify` → 终止 A 段

**A2.1 复核**

```
/data get entity @e[type=goety:apostle,limit=1] isApollyon
/data get entity @e[type=goety:apostle,limit=1] deathPerformance
```

- 期望回执：`… 1b`、`… -1`（若实体本就没有该键，会回 `… does not have …`，记 `NO_TAG` 但继续）
- PASS：`1b | -1` 或 `1b | NO_TAG`
- FAIL：仍为 `0b` → 离开 128 格再回来重测一次（计入 A2 的 2 次上限）；再失败 → 终止 A 段

### A3 血条可显示性（命令优先，不依赖截图）

```
/attribute @e[type=goety:apostle,limit=1] minecraft:generic.max_health get
/data get entity @e[type=goety:apostle,limit=1] Health
```

- 期望回执：`… is 560.0`（或 `560.0` 数值）；`… 560.0f`
- PASS：max_health 在 `[556.0, 564.0]` 且 `Health` 在 `[556.0f, 564.0f]`
- FAIL：max_health 仍在 `[96,104]`（Goety 默认 100）→ merge 未生效，回 A2 重试一次；再失败 → 终止 A 段
- 说明：血条绘制条件在客户端是 `isApollyon()==true` 且 `mob instanceof Apostle`，A1/A2.1 已给命令级证明；**本步不再要求截图**

### A4 站位

```
/execute at @e[type=goety:apostle,limit=1] run tp @s ~ ~ ~8
```

- 期望回执：`Teleported <玩家> to …`
- PASS：回执含 `Teleported`
- FAIL：`No entity was found` → 终止 A 段

### A5 cosmic：两张截图（t0 / t+3s）

```
# 截图 1 后等待 3 秒再截图 2（外部自动化执行，游戏内命令仅为对齐时间）
/time query gametime
```

- 证据：`evidence/A5_cosmic_t0.png`、`evidence/A6_cosmic_t3.png`
- 判定（脚本见 §8.1，输入两张图）：
  - `meanAbsDiff`：血条区域（x∈[0.40W,0.60W]，y∈[0.00H,0.08H]）逐像素通道差均值
  - `frac8`：该区域 `maxΔ≥8` 的像素占比
  - `shift`：亮像素（亮度 > 区域均值+12）质心位移（px）
- PASS：`meanAbsDiff ≥ 1.0` **或** `frac8 ≥ 0.003` **或** `shift ≥ 1.5`
- FAIL：`meanAbsDiff < 0.3` 且 `frac8 == 0` 且 `shift < 0.5` → 记 `COSMIC_STATIC`，仍继续 A7（后续用例不依赖 cosmic）
- 证据文件：`evidence/A5_cosmic_metrics.txt`（三个数值原文）

### A6 二阶段：从「低于 50%」到 setup 启动

> **旧判据已作废**：原 A6「打到 280 后立即读 `secondPhase = 1b`」**无效**，不要再执行。
> 原因（Goety 3.2.3 字节码）：`secondPhase` 只在 setup **结束、血量回满**时才置 `1b`；阶段**入口**是 `settingSecondPhase = 1b`。setup 期间实体**免伤**（`Apostle#hurt` 在 `isSettingUpSecond()` 时直接 `return false`），每 5 tick 回 `1/64` 最大血 —— 560 血从 50% 回满约 **8 秒（160 tick）**。因此「280 时读 `secondPhase`」必然读到 `0b`，且此时就去截血条只能拍到星点自流动。

**禁止事项（安全）**：不得用 `/data merge ... {deathPerformance:N}`（N>0）做「挡阶段/暂停演出」实验。主世界 merge 任何 >0 值会在下一 tick 走 `DeathPerformance.tick → finish()` → `setHealth(0)` + `die()`，实体**真死并被移除**（`/data get` 随即变成 `No entity was found`）；只有下界才会进入 560 tick 演出。

**创造模式注记**：创造空手攻击是 `ApollyonEvents` 的特判（直接 `setHealth(max(1, health*0.5))`），且创造玩家是否被 `NearestAttackableTargetGoal` 选中**未核实**。A6/A7 统一使用**生存模式**，不使用创造左键。

#### F0 模式与初始状态

```
/gamemode survival
/data get entity @e[type=goety:apostle,limit=1] Health
/data get entity @e[type=goety:apostle,limit=1] isApollyon
```

- 期望回执：模式切换成功；`… 560.0f`；`… 1b`
- PASS：`Health ∈ [556.0f, 566.0f]` **且** `isApollyon = 1b`
- FAIL：`isApollyon = 0b` → 执行
  `/data merge entity @e[type=goety:apostle,limit=1] {isApollyon:true,deathPerformance:-1}`
  并复核到 `1b`、`Health ∈ [556,566]`；复核仍失败 → 终止 A 段

#### F1 把血打到 200–265（不要贴 280）

```
/execute store result score <玩家> hp run data get entity @e[type=goety:apostle,limit=1] Health
/execute if score <玩家> hp matches 266.. run damage @e[type=goety:apostle,limit=1] 20 minecraft:magic by @s
/data get entity @e[type=goety:apostle,limit=1] Health
```

- 期望回执：最后一轮 `Health` 落在 `200.0f`–`265.0f`
- PASS：`∈ [200.0f, 265.0f]`（**必须严格 < 280**）
- FAIL：`> 265` → 再循环一次（每次循环前必须重读 score）；`< 200` → 停止打血，按现值继续 P1；若 `≤ 0` 或实体消失 → 重载存档，A 段重来

#### P1 setup 是否启动（1 秒内读）

```
/data get entity @e[type=goety:apostle,limit=1] settingSecondPhase
```

- 期望回执：`has the following entity data: 1b`
- PASS：`1b` → 进入 P2
- FAIL：`0b` 或 `does not have` → 依次排查并各重试 1 次：
  1. 是否仍在创造：`/gamemode survival` 后重打；
  2. 是否用了 `by @s`：必须带，裸 `/damage` 不写「被玩家攻击」，`HurtByTargetGoal` 可能拿不到目标；
  3. 是否 16 格内且可见：`mustSee = true`，传送到 8 格内并确认无遮挡；
  4. 血是否真的 < 50%：重读 `Health`。
  四条仍不满足 → `PHASE_NOT_STARTED`，A 段 FAIL

#### P2 免疫自证（证明 setup 真的在跑）

```
/damage @e[type=goety:apostle,limit=1] 5 minecraft:magic
/data get entity @e[type=goety:apostle,limit=1] Health
```

- 期望回执：Health 与 P1 时**完全相同**
- PASS：两次差值 `= 0.0`（setup 期间 `hurt` 被拦）
- FAIL：血量下降 → setup 未生效，回 P1 判 FAIL

#### P3 翻转（每 0.5 s 读一次，最多 15 s）

```
/data get entity @e[type=goety:apostle,limit=1] secondPhase
/data get entity @e[type=goety:apostle,limit=1] Health
/data get entity @e[type=goety:apostle,limit=1] settingSecondPhase
```

- 期望回执（**同一轮**三条同时满足）：`1b` / `≥ 559.0f` / `0b`
- PASS：同一轮出现该组合；记录耗时（理论 `(max-hp)/(0.015625*max)*5` tick，560 血从 260 起约 150 tick ≈ 7.5 s）
- FAIL：15 s 内未出现 → `SETUP_STALLED`，同轮追加 `/attribute @e[...] minecraft:generic.max_health get`，把三项读数与 `max_health` 一起入证；A 段 FAIL

### A7 溶解（noise）：在翻转那一帧起连拍

- **起点**：P3 首次读到 `secondPhase = 1b` 的那一帧（溶解由 `BossBarApollyonMixin` 在该帧置 `dissolveStart`，持续 `REVELATION_DISSOLVE_MS = 1200` ms）
- **禁止**：在血打到 280 后立刻连拍 —— 那时 setup 刚开始，血条仍是旧行，只能拍到星点自流动（历史复跑 `pairMax = 1.28` 就是这个原因）
- 证据：`evidence/A7_dissolve_0.png` … `_3.png`（间隔约 0.2 s，覆盖 1.2 s 窗口）+ `evidence/A7_phase2.png`（翻转后 1.3 s 再截）
- 判定（脚本见 §8.2）：
  - `pairMax`：相邻两帧血条区域 `meanAbsDiff` 的最大值
  - `tailDiff`：最后一帧与 `A7_phase2.png` 的 `meanAbsDiff`
  - `brightDrop`：A7 首帧与 `A7_phase2.png` 的血条区域平均亮度降幅
- PASS：`pairMax ≥ 2.0` **且** `tailDiff ≤ 0.8`
- FAIL：`pairMax < 1.0` → `NOISE_STATIC`（大概率拍在翻转前，检查是否由 P3 触发截图）；`tailDiff > 1.5` → `DISSOLVE_NOT_SETTLED`（继续后续步骤，汇总记 FAIL）

### A8 清除（必须，做完才能进 B 段）

```
/kill @e[type=goety:apostle]
/kill @e[type=goety_revelation:block_shaking_entity]
/execute if entity @e[type=goety:apostle] run say STILL_ALIVE
```

- 期望回执：两条 `Killed …`；第三条**无输出**
- PASS：无 `STILL_ALIVE`
- FAIL：出现 `STILL_ALIVE` → 再 `/kill` 一次；仍存活 → 终止全部用例（违反「1 只 Boss」约束）

---

## 3. B 段：C-1 临界（末地）

> **Y ≤ 10 是硬前置（2026-12-22 已定决策：保留 Y 守卫、搬祭坛，不改代码）**
>
> - `TheEndRitualType.getRequirement` 的 `pos` 指**祭坛方块坐标**：`DarkAltarBlock.useItemOn` → `DarkAltarBlockEntity.activate(level, pos, …)` 直接传入（不是囚笼、不是基座、不是玩家位置）。
> - 判据是 `pos.getY() > 10 → return false`（RF 4.9 字节码），因此**主岛 y≈60 的祭坛必被静默拒绝**（聊天栏无任何提示）。
> - 此前「主岛 y≈60 的祭坛也能触发」的假设：**已否定**。
> - 1.20.1 主岛对照仍未做，属**可选项**，不阻塞本清单。
> - **避坑：笼子不是灵魂容器**。`/data merge block … {Souls:…}` 对 `goety:cursed_cage` 无效（`CursedCageBlockEntity` 只持久化 `item`）；`checkCage()` 要求笼内 `item` 非空且 `getSouls() > 0`，灵魂只来自物品（`goety:totem_of_souls` 的 `custom_data.Souls`，或 `goety:soul_transfer` 绑定的玩家 SE）。

### B 段前置：搬建检查清单（B0 / B0.1 完成后逐条确认，再右键）

1. 祭坛方块 **Y ≤ 10**（B0 用 `100 10 100`，正好卡在上限）。
2. `goety:cursed_cage` 在祭坛**正下方** `(X, Y-1, Z)`，且**笼内必须插有物品**（灵魂图腾 `goety:totem_of_souls`，`custom_data.Souls ≥ 5000`，建议 10000）。**笼子不是灵魂容器，`/data merge block … {Souls:…}` 对笼子无效**（`CursedCageBlockEntity` 只持久化 `item`，灵魂从物品 `custom_data.Souls` 读）。
3. 以祭坛为中心 ±8（17×17×17）内：`minecraft:end_rod ≥ 4`、`minecraft:purpur_block ≥ 8`、`minecraft:end_stone_bricks ≥ 16`。
4. 4 个物品展示框各放 1 件谜题物品，内容与存档 `goety_revelation_the_end_puzzle.dat` 的 `Puzzle1..Puzzle4` 一致。
5. 玩家已解锁 `forbidden` 研究（`/goety research add @s forbidden`）。
6. 主手持有 `goety_revelation:ascension_halo`，7 件材料已放上 7 个基座（B0.1）。
7. **右键语义（按 Goety 3.2.3 字节码）**：`activate` 里 `heldStack == ItemStack.EMPTY` 才走 `removeItem()`，即**空手右键祭坛才是取出**；另外 `checkCage()` 为 false 时也会 `removeItem()` 清空祭坛槽并**静默 `return true`（无任何提示）**。所以「右键没反应且槽被清空」= 笼子不达标，不是残留物问题。

### B0 搭场（一次性）

```
/execute in minecraft:the_end run tp @s 100 12 100
/fill 88 9 88 112 9 112 minecraft:end_stone
/setblock 100 9 100 goety:cursed_cage
/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]
/data merge block 100 9 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}
/data get block 100 9 100
/setblock 102 10 100 goety:pedestal
/setblock 98 10 100 goety:pedestal
/setblock 100 10 102 goety:pedestal
/setblock 100 10 98 goety:pedestal
/setblock 102 10 102 goety:pedestal
/setblock 98 10 98 goety:pedestal
/setblock 102 10 98 goety:pedestal
/setblock 103 10 96 minecraft:end_rod
/setblock 104 10 96 minecraft:end_rod
/setblock 105 10 96 minecraft:end_rod
/setblock 106 10 96 minecraft:end_rod
/setblock 97 10 96 minecraft:purpur_block
/setblock 96 10 96 minecraft:purpur_block
/setblock 95 10 96 minecraft:purpur_block
/setblock 94 10 96 minecraft:purpur_block
/setblock 97 10 95 minecraft:purpur_block
/setblock 96 10 95 minecraft:purpur_block
/setblock 95 10 95 minecraft:purpur_block
/setblock 94 10 95 minecraft:purpur_block
/fill 103 10 95 106 10 95 minecraft:end_stone_bricks
/fill 103 10 94 106 10 94 minecraft:end_stone_bricks
/fill 103 10 93 106 10 93 minecraft:end_stone_bricks
/fill 103 10 92 106 10 92 minecraft:end_stone_bricks
/setblock 104 10 100 minecraft:stone
/setblock  96 10 100 minecraft:stone
/setblock 100 10 104 minecraft:stone
/setblock 100 10  96 minecraft:stone
/summon minecraft:item_frame 105 10 100 {Facing:4b,Item:{id:"<SEAL1>",count:1}}
/summon minecraft:item_frame  95 10 100 {Facing:5b,Item:{id:"<SEAL2>",count:1}}
/summon minecraft:item_frame 100 10 105 {Facing:3b,Item:{id:"<SEAL3>",count:1}}
/summon minecraft:item_frame 100 10  95 {Facing:2b,Item:{id:"<SEAL4>",count:1}}
/goety research add @s forbidden
/give @s goety_revelation:ascension_halo
```

- `<SEAL1..4>`：从 `<实例>/saves/apollyon_ref/data/goety_revelation_the_end_puzzle.dat` 的 `Puzzle1..Puzzle4` 读取，逐字替换（不改存档字段）
- 期望回执：所有 `setblock` 返回 `Changed the block …`；4 条 `summon` 返回 `Summoned new Item Frame`；`give` 返回 `Given …`
- **笼子复核（必须）**：最后那条 `/data get block 100 9 100` 应读到 `item:{id:"goety:totem_of_souls",…,custom_data:{Souls:10000,"Max Souls":10000}}`。若只见 `item:{}` 或没有 `Souls`，说明图腾没写进去 —— **`/data merge block … {Souls:…}` 对笼子永远无效**（`CursedCageBlockEntity` 只持久化 `item`，灵魂来自物品的 `custom_data.Souls`）。
- PASS：无 `Incorrect argument` / `Unknown block` / `Failed`，且笼内读到图腾
- FAIL：任一条失败 → 记录行号与报错，终止 B 段

### B0.1 材料放置（人工一键不可省略）

手持 7 件材料逐个右键 7 个基座（`dimensional_will`、`the_needle`、`eternal_watch`、`mystery_fragment` 变体 0–3）：

- 期望回执：每次基座上方出现物品（无命令回执）
- PASS：`/data get block 102 10 100` 等 7 条能读到非空 `Item`/`storedItem`

```
/data get block 102 10 100
/data get block 98 10 100
/data get block 100 10 102
/data get block 100 10 98
/data get block 102 10 102
/data get block 98 10 98
/data get block 102 10 98
```

- PASS：7 条输出**都含** `id:`
- FAIL：任一条为 `{}` 或无 `id:` → 补放该基座，最多 2 次

### B0.2 结构自检（机器可判定）

```
/execute if block 103 10 96 minecraft:end_rod run say C_ENDROD_1
/execute if block 106 10 96 minecraft:end_rod run say C_ENDROD_2
/execute if block 94 10 96 minecraft:purpur_block run say C_PURPUR_1
/execute if block 94 10 95 minecraft:purpur_block run say C_PURPUR_2
/execute if block 103 10 92 minecraft:end_stone_bricks run say C_BRICK_1
/execute if block 106 10 92 minecraft:end_stone_bricks run say C_BRICK_2
/execute if block 100 10 100 goety:dark_altar_end_stone run say C_ALTAR
/execute if entity @e[type=minecraft:item_frame,x=100,y=10,z=100,distance=..8] run say C_FRAMES
```

- 期望回执：出现 8 个标记 `C_*`（`C_FRAMES` 出现一次即可，不代表数量）
- PASS：8 个标记齐
- FAIL：缺哪个就重放对应块（最多 2 次）；仍缺 → 终止 B 段

### B1 基线（期望启动）

**B1.1 触发**（手持 `ascension_halo`，站在 `100 10 104`，朝北看向祭坛，注入右键 1 次）

```
/tp @s 100 10 104 180 15
```

- PASS（注入成功）：无命令回执要求；进入 B1.2 立即轮询

**B1.2 2 秒内轮询启动标志**（以下两条连续执行 3 次，间隔约 0.5 s）

```
/data get block 100 10 100 inventory
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say C1_SHAKE
```

- 期望回执：`inventory` 的 `Items[0]` 为 `goety_revelation:ascension_halo`，或出现 `C1_SHAKE`
- PASS：槽 0 有激活物 或 `C1_SHAKE` 出现
- FAIL：3 轮全部无输出 / 槽位始终为空 → 记 `C1_NOT_STARTED`（对基线而言是 FAIL），跳到 B.4 检查并终止 B 段（基线不过则后续用例作废）
- **不要再用 `lit=true` 判启动**：`lit` = 「祭坛正下方有非空且带灵魂的诅咒之笼」，有灵魂图腾时恒为 true，与仪式在不在跑无关（2026-12-24 字节码定论，见 `单存档验收-cosmic-noise-C1.md` 附录 H）。

**B1.3 中止（2 秒内，必须）— 2026-12-24 起改双右键流程**

第 1 步：再右键祭坛一次，取回激活物（`DarkAltarBlock#useItemOn` 见槽 0 非空就 `removeItem` → `clearRitual`，仪式立即停止，且**不**会掉落物品）

```
/kill @e[type=goety_revelation:block_shaking_entity]
/data get block 100 10 100 inventory
```

第 2 步：确认槽位已空后再移除祭坛（空槽时 `setblock` 必定可用；占用时会被拒，见下）

```
/execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:ascension_halo"}}] run say NOTE_CATALYST_ON_PLAYER
/setblock 100 10 100 minecraft:air
/execute if block 100 10 100 minecraft:air run say ABORT_ALTAR_GONE
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say ABORT_SHAKE_REMAINS
/execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:halo_of_the_end"}}] run say ABORT_CRAFTED_BAD
```

- PASS：`ABORT_ALTAR_GONE` 出现；无 `ABORT_SHAKE_REMAINS`；5 s 后仍无 `ABORT_CRAFTED_BAD`
- FAIL：`setblock` 回执「无法放置方块」/`fill` 回执「没有方块被填充」→ 说明槽位没清空，回到第 1 步**再右键一次**（不要重复硬拆）
- **旧判据已失效（2026-12-24 实测）**：① `…[lit=false]` 读不回 false，是 `lit` 语义问题而非状态未写回；② **占用中的祭坛无法被 `setblock air` / `fill air` 移除**（回执「无法放置方块」「没有方块被填充」），取回激活物后才可用。因此「先 setblock 再 kill」的旧三连在这版构建上不可靠，只能作历史记录。
- 若两次右键都取不回激活物（`inventory` 仍有物品），记 `SAFETY_VIOLATION` 并按 §6.3 清场后终止。

### B2 Y=11（期望静默失败）

**B2.1 改高度**

```
/setblock 100 11 100 goety:dark_altar_end_stone[lit=false]
/setblock 100 10 100 goety:cursed_cage
/setblock 100 9 100 minecraft:end_stone
/data merge block 100 10 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}
/tp @s 100 11 104 180 15
```

- 期望回执：三条 `Changed the block` + 一条 `Modified block data`（写图腾）；无 `Incorrect argument`
- PASS：无报错
- FAIL：报错 → 按 §1.3 重试一次

**B2.2 触发 + 2 秒轮询**（同 B1.1/B1.2，比较对象换成新祭坛坐标 `100 11 100`）

```
/execute if entity @e[type=goety_revelation:block_shaking_entity] run say C2_SHAKE
/data get block 100 11 100 inventory
```

- 期望回执：`inventory` 里没有 `Items[0]`；无 `C2_SHAKE`
- PASS（静默失败）：槽位始终为空、无 `C2_SHAKE`
- FAIL（C-1 回归）：出现 `C2_SHAKE` 或槽 0 出现 `ascension_halo` → 立刻执行 B2.3 中止，并记 `C1_REGRESSION_Y`

**B2.3 中止 + 复位**（负向用例没启动成功，槽位本来就是空的，`setblock` 可直接用）

```
/data get block 100 11 100 inventory
/setblock 100 11 100 minecraft:air
/kill @e[type=goety_revelation:block_shaking_entity]
/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]
/setblock 100 9 100 goety:cursed_cage
/data merge block 100 9 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}
/data get block 100 9 100
```

- PASS：`inventory` 无 `Items[0]`（未启动）且 `/execute if block 100 9 100 goety:cursed_cage run say RST` 输出 `RST`
- **不要用 `lit=false` 判复位**：只要笼内有灵魂图腾，下一次 `tick` 就会把 `lit` 写回 true（附录 H）。
- 若这里 `setblock` 反而回执「无法放置方块」，说明该用例其实启动成功了 → 按 FAIL（C-1 回归）处理，并改走 B1.3 的双右键中止。

### B3 end_rod 3（期望静默失败）

```
/setblock 103 10 96 minecraft:air
/tp @s 100 10 104 180 15
```

- 触发 + 轮询：同 B2.2（坐标回到 `100 10 100`，标记改为 `C3_START` / `C3_SHAKE`）
- PASS：6 条全空
- FAIL：出现标记 → 立即 B1.3 中止，记 `C1_REGRESSION_ENDROD`

**B4 恢复 end_rod 4（期望启动）**

```
/setblock 103 10 96 minecraft:end_rod
```

- 触发 + 轮询（标记 `C4_START` / `C4_SHAKE`）
- PASS：出现任一标记 → 立刻 B1.3 中止
- FAIL：全空 → `C1_FALSE_NEGATIVE`（门槛算错或结构不符），终止 B 段

### B5 purpur 7（期望静默失败）

```
/setblock 94 10 95 minecraft:air
```

- 触发 + 轮询（`C5_START` / `C5_SHAKE`）
- PASS：全空；FAIL：出现标记 → 中止 + `C1_REGRESSION_PURPUR`

**B6 恢复 purpur 8（期望启动）**

```
/setblock 94 10 95 minecraft:purpur_block
```

- 触发 + 轮询（`C6_START` / `C6_SHAKE`）
- PASS：出现标记 → 中止；FAIL：全空 → `C1_FALSE_NEGATIVE`，终止 B 段

### B7 bricks 15（期望静默失败）

```
/setblock 103 10 92 minecraft:air
```

- 触发 + 轮询（`C7_START` / `C7_SHAKE`）
- PASS：全空；FAIL：出现标记 → 中止 + `C1_REGRESSION_BRICK`

**B8 恢复 bricks 16（期望启动）**

```
/setblock 103 10 92 minecraft:end_stone_bricks
```

- 触发 + 轮询（`C8_START` / `C8_SHAKE`）
- PASS：出现标记 → 中止；FAIL：全空 → `C1_FALSE_NEGATIVE`，终止 B 段

### B9 展示框 3（期望静默失败）

```
/kill @e[type=minecraft:item_frame,distance=..8,limit=1]
/tp @s 100 10 104 180 15
```

- 触发 + 轮询（`C9_START` / `C9_SHAKE`）
- PASS：全空 **且** 聊天栏出现含 `the_end.seals` 的文本（若实例未显示提示，只要求全空）
- FAIL：出现标记 → 中止 + `C1_REGRESSION_SEALS`

**B10 补回第 4 个框（期望启动）**

```
/summon minecraft:item_frame 100 10 95 {Facing:2b,Item:{id:"<SEAL4>",count:1}}
/tp @s 100 10 104 180 15
```

- 触发 + 轮询（`C10_START` / `C10_SHAKE`）
- PASS：出现标记 → 中止；FAIL：全空 → `C1_FALSE_NEGATIVE`，终止 B 段

### B.4 基线不过时的排查顺序（只做一次）

```
/data get block 100 9 100
/data get block 100 10 100
/goety research get @s
/execute if entity @e[type=minecraft:item_frame,x=100,y=10,z=100,distance=..8] run say FRAMES_OK
```

- PASS：笼内读到 `goety:totem_of_souls` 且 `custom_data.Souls ≥ 5000`、祭坛槽位为空（`inventory.Items` 无 `Items[0]`）、研究含 `forbidden`、`FRAMES_OK`
- **不要用 `lit` 做前置判据**：有灵魂图腾时它本来就是 true（附录 H）
- FAIL：逐项补齐后重跑 B1 一次；仍不过 → 终止，按 `ENV_FAIL` 上报

---

## 4. 全局约束（写进执行日志）

1. 同一存档同一时刻最多 1 只 Boss；A8 未通过不得进 B 段。
2. 每个 B 用例**成功启动后 2 秒内必须完成双右键中止**（第 1 步右键取回激活物 + 清虚影，第 2 步空槽后 `setblock air`）；超时未完成 = `SAFETY_VIOLATION`，立即停止全部用例。旧版「setblock air 先拆」三连已废用（占用祭坛拆不掉、`lit` 也不反映仪式状态）。
3. 每种注入方式最多 2 次；连续 2 次 `ENV_FAIL` 停止；重启游戏最多 1 次。

---

## 5. 替代路径（A1 返回 `No entity was found`）

```
/summon goety:apostle 100 70 100
/data merge entity @e[type=goety:apostle,limit=1] {isApollyon:true,deathPerformance:-1}
/attribute @e[type=goety:apostle,limit=1] minecraft:generic.max_health get
```

- 期望回执：`Summoned new Apostle`；`Modified entity`；`… is 560.0`
- PASS：三步依次满足
- FAIL：max_health 仍 `100` → 离开 128 格回来重试一次；仍失败 → 记 `ENV_FAIL`，A 段终止
- 台账必须标注 `APOLLYON_SOURCE=SUMMON`（不是存档继承），并在汇总的备注列写明

---

## 6. 汇总输出

### 6.1 固定格式（每个用例一行，`|` 分隔，字段顺序不可变）

```
ID|CMD|READING|RESULT|EVIDENCE
A1|/data get entity @e[type=goety:apostle,limit=1] isApollyon|has the following entity data: 1b|PASS|evidence/A1_20261222_101500.txt
A5|screenshot t0 vs t+3s|meanAbsDiff=0.42 frac8=0.000 shift=0.00|FAIL|evidence/A5_cosmic_metrics.txt
B2|/data get block 100 11 100 inventory|has the following block data: {…, inventory: {Size: 1, Items: []}}|PASS|evidence/B2_20261222_103000.txt
```

- `READING` 必须是原始输出或脚本算出的数值，不允许写「正常」「无异常」
- `RESULT` 只允许 `PASS` / `FAIL` / `SKIP` / `ENV_FAIL`
- `EVIDENCE` 必填；无文件的步骤写 `inline`
- 末尾追加一行总判：

```
SUMMARY|total=18 pass=17 fail=1 skip=0 env_fail=0|BUILD=9c51ed87|VERDICT=FAIL(cosmic_static)
```

### 6.2 仅人眼（单列，不计 PASS）

| ID | 现象 | 为什么要人眼 |
|---|---|---|
| H1 | 血条星点是否「像原作」 | 只验证了帧间差异，未验证形状/密度 |
| H2 | 溶解是否「像噪点撕裂」而非纯渐变 | 像素差达标不等于形态一致 |
| H3 | 二阶段血条配色 | 命令只能读 `secondPhase`，不能读配色 |

### 6.3 清理

```
/kill @e[type=goety:apostle]
/kill @e[type=goety_revelation:block_shaking_entity]
/kill @e[type=minecraft:item_frame]
/fill 88 10 88 112 12 112 minecraft:air
/fill 88 9 88 112 9 112 minecraft:air
/gamerule doMobSpawning true
/gamerule doFireTick true
/gamemode survival
```

- PASS：`/execute if entity @e[type=goety:apostle] run say LEFTOVER` 无输出，且 `/data get block 100 10 100` 为 `minecraft:air`
- FAIL：有残留 → 记录坐标/实体，再清一次

---

## 7. 无法机器判定（不进 PASS 统计）

1. 血条/溶解的**形态**是否与原作一致（只有帧间差异与亮度阈值）。
2. 音效、粒子、镜头手感。
3. C-1 失败时玩家是否「看得出原因」（action bar 文案内容只做记录，不作判定依据）。

---

## 8. 判定脚本（可直接跑，纯标准库）

### 8.1 cosmic（A5）

```python
# usage: python3 cosmic.py A5_t0.png A5_t3.png
import sys, zlib, struct
def png(p):
    d = open(p,'rb').read(); i=8; w=h=None; idat=b''; ct=None
    while i < len(d):
        ln = struct.unpack('>I', d[i:i+4])[0]; typ = d[i+4:i+8]; data = d[i+8:i+8+ln]; i += 12+ln
        if typ==b'IHDR': w,h,bd,ct = struct.unpack('>IIBB', data[:10])
        elif typ==b'IDAT': idat += data
    raw = zlib.decompress(idat); ch = 4 if ct==6 else 3
    stride = w*ch; out=[]; prev=bytearray(stride); pos=0
    for y in range(h):
        f = raw[pos]; pos+=1; line=bytearray(raw[pos:pos+stride]); pos+=stride
        bpp=ch
        for x in range(stride):
            a = line[x-bpp] if x>=bpp else 0; b = prev[x]; c = prev[x-bpp] if x>=bpp else 0
            if f==1: line[x]=(line[x]+a)&255
            elif f==2: line[x]=(line[x]+b)&255
            elif f==3: line[x]=(line[x]+(a+b)//2)&255
            elif f==4:
                pp=a+b-c; pa=abs(pp-a); pb=abs(pp-b); pc=abs(pp-c)
                pr = a if (pa<=pb and pa<=pc) else (b if pb<=pc else c)
                line[x]=(line[x]+pr)&255
        out.append(line); prev=line
    return w,h,ch,out
def region(img):
    w,h,ch,rows = img
    x0,x1 = int(w*0.40), int(w*0.60); y0,y1 = 0, int(h*0.08)
    px=[]
    for y in range(y0,y1):
        r=rows[y]
        for x in range(x0,x1):
            o=x*ch; px.append((r[o],r[o+1],r[o+2]))
    return px
a,b = png(sys.argv[1]), png(sys.argv[2])
pa,pb = region(a), region(b)
n=len(pa)
mean = sum(abs(pa[i][k]-pb[i][k]) for i in range(n) for k in range(3))/(3*n)
frac8 = sum(1 for i in range(n) if max(abs(pa[i][k]-pb[i][k]) for k in range(3))>=8)/n
def centroid(px):
    m = sum((p[0]*299+p[1]*587+p[2]*114)/1000 for p in px)/len(px)
    tot=sx=sy=0; i=0
    w = 240  # 区域宽（0.2W，见 x0/x1）
    for idx,p in enumerate(px):
        l=(p[0]*299+p[1]*587+p[2]*114)/1000
        if l > m+12:
            tot+=1; sx+=idx%w; sy+=idx//w
    return (sx/tot, sy/tot) if tot else (0,0)
c1,c2 = centroid(pa), centroid(pb)
shift = ((c1[0]-c2[0])**2+(c1[1]-c2[1])**2)**0.5
print(f"meanAbsDiff={mean:.2f} frac8={frac8:.4f} shift={shift:.2f}")
print("PASS" if (mean>=1.0 or frac8>=0.003 or shift>=1.5) else "FAIL")
```

- PASS 行必须是脚本打印的 `PASS`；`FAIL` 时把三个数值抄进汇总的 `READING`

### 8.2 溶解（A7）

```python
# usage: python3 dissolve.py A7_dissolve_0.png A7_dissolve_1.png A7_dissolve_2.png A7_dissolve_3.png A7_phase2.png
# 复用 8.1 的 png()/region()，计算：
#   pairMax   = 相邻帧血条区域 meanAbsDiff 最大值
#   tailDiff  = 最后一帧与 phase2 的 meanAbsDiff
#   brightDrop= (首帧均值亮度 - phase2 均值亮度) / 首帧均值亮度
# 输出一行：pairMax=<f> tailDiff=<f> brightDrop=<f> 然后 PASS/FAIL
# PASS 条件：pairMax>=2.0 and tailDiff<=0.8
```

- 阈值不可自行放宽；脚本输出 `PASS` 才算 PASS

---

## 9. 执行顺序与中止点

```
S0.1 → S0.2 → S0.3 → A0 → A1 →(0b? A2/A2.1) → A3 → A4 → A5
     → A6(F0 → F1 → P1 → P2 → P3) → A7 → A8
     → B0 → B0.1 → B0.2 → B1 → B1.3 → B2 → B2.3 → B3 → B4 → B5 → B6 → B7 → B8 → B9 → B10
     → §6 汇总 → §6.3 清理
```

- 任一步 FAIL：不再执行后续步骤；直接跳 §6，并在 `VERDICT` 写明第一个 FAIL 的 ID
- `SKIP` 只允许 A2/A2.1（A1 已为 `1b`）与 §5 替代路径

# 单存档验收执行记录（2026-12-22）

构建：goety-revelation-0.1.0.jar / 17731475 B / 9C51ED8710672DB6588DE5F822354D1DC4F13C90B2C8B570189E1891CBB49983 / 1740 条目
实例：C:\Users\1\Desktop\.minecraft\versions\测试（1.21.1 + NeoForge 21.1.268）
存档：saves\apollyon_ref（已按 S0.3 备份到 apollyon_ref.bak_ai，80 文件 / 17328358 B）
证据目录：C:\Users\1\revelation-acceptance\evidence

## 逐项

S0.1 PASS  长度 17731475（期望 17731475）
S0.2 PASS  前缀 9C51ED87（期望 9c51ed87）
S0.3 PASS  apollyon_ref.bak_ai 存在
A0   PASS  doMobSpawning/doFireTick/sendCommandFeedback=false/false/true、time=6000、weather clear；playerGameType=1（创造）[callback 中 gamemode 行已滚出，另由 A1_batch 的 playerGameType=1 复核]
A1   PASS  "亚玻伦·黑夜之影 拥有以下实体数据: 1b"（APOLLYON_SOURCE=存档内实体，由 2026-12-20 会话手工 summon 播种）
A2   SKIP  A1 已为 1b
A2.1 SKIP  A1 已为 1b
A3   PASS  max_health=560.0（两次一致）；Health=560.0f
A4   PASS  "已将 wrqe 传送至 88.567998, -60.000000, 75.502296"
A5   PASS  meanAbsDiff=2.28 frac8=0.0385 shift=0.20（阈值 mean>=1.0 或 frac8>=0.003）
A6   FAIL  左键注入 2 次无效（Health 保持 560.0f）；改用 /damage 20 magic：14 次 → 356.0f，再 4 次 → 176.0f，超出 [270,290]
A6.1 SKIP  按「失败即停」未执行（实测血条已进二阶段：标题变「女巫之王 / 冷酷寒冬」）
A7   SKIP  按「失败即停」未执行；附参考帧 fade_shots\A7_*.png（10 帧）、fade_shots\DIS_*.png（12 帧）
A8   SKIP  未执行；§6.3 清理已执行成功
B0–B10 SKIP 按「失败即停」未执行

## 关键观察
1. 新构建 9c51ed87 不再触发 cosmic 血条崩溃：A5 全程无异常退出，血条正常绘制且星点帧间有运动（meanAbsDiff=2.28）。
2. 一阶段标题「亚玻伦·黑夜之影」，过半后变为「亚玻伦·女巫之王 / 冷酷寒冬」，配色由亮红转粉白。
3. /damage 命令不遵守攻击冷却，单条命令可结算多段，导致血量越过 280 目标带；这是 A6 失败的直接原因，不是血条或阶段逻辑问题。
4. 清理后：血条消失、gamerule 还原、gamemode 回 survival、无 LEFTOVER。

## 汇总（§6.1）
```
S0.1|Get-Item Length|17731475|PASS|evidence/S0_20261222_163227.txt
S0.2|Get-FileHash SHA256|9C51ED8710672DB6588DE5F822354D1DC4F13C90B2C8B570189E1891CBB49983|PASS|evidence/S0_20261222_163227.txt
S0.3|robocopy saves/apollyon_ref -> apollyon_ref.bak_ai|files=80 bytes=17328358|PASS|inline
A0A|5 条前置命令|doMobSpawning false / doFireTick false / time 6000 / weather clear / gamemode=1|PASS|evidence/A0_20261222.png
A1|/data get entity @e[type=goety:apostle,limit=1] isApollyon|has the following entity data: 1b|PASS|evidence/A1_20261222.png
A2|/data merge entity ... {isApollyon:true,deathPerformance:-1}|(skipped: A1=1b)|SKIP|inline
A2.1|isApollyon + deathPerformance 复核|(skipped: A1=1b)|SKIP|inline
A3|/attribute ... max_health get; /data get entity ... Health|560.0 / 560.0f|PASS|evidence/A3_20261222.png, A3b_20261222.png
A4|/execute at @e[...] run tp @s ~ ~ ~8|Teleported to 88.567998, -60.000000, 75.502296|PASS|evidence/A4_20261222.png
A5|screenshot t0 vs t+3s|meanAbsDiff=2.28 frac8=0.0385 shift=0.20|PASS|evidence/A5_cosmic_metrics.txt
A6|创造空手左键 x2 -> /damage 20 magic x18|Health=176.0f（期望 270-290）|FAIL|evidence/A6_after_punch.png, A6_punch2.png, A6_health_after.png, A6_health_280.png
SUMMARY|total=11 pass=8 fail=1 skip=2 env_fail=0|BUILD=9c51ed87|VERDICT=FAIL(A6_health_out_of_band)
```

## §6.2 仅人眼（未计入）
- H1 cosmic 星点形状/密度是否像原作：evidence/A5_cosmic_t0.png、A6_cosmic_t3.png
- H2 溶解形态：fade_shots\A7_*.png、DIS_*.png（未做阈值计算）
- H3 二阶段配色：evidence/A6_health_280.png、A7_phase2.png

---

# 复跑（A6–A8，按「一次左键 + 轮询到 280 即停」改法）

前置：`robocopy apollyon_ref.bak_ai -> apollyon_ref /MIR` 还原到 560 血、一阶段、isApollyon=1b（R_state.png）。

## 方法
- 左键注入：PostMessage LBUTTON ×3、mouse_event LEFTDOWN/UP ×1，Health 均保持 560.0f → 注入无效（ENV_FAIL，两法各用完限次）
- 改用「条件伤害 + 分数轮询」：
  `/execute store result score wrqe hp run data get entity @e[...] Health`
  `/execute if score wrqe hp matches 291.. run damage @e[type=goety:apostle,limit=1] 20 minecraft:magic`
  循环 12 轮后停在 288.0f（其余伤害来自周边生物），未越带

## 结果
A6   PASS   Health=288.0f（[270,290]），证据 R6_step12.png；方法偏差：伤害由命令注入而非左键
A6.1 FAIL   secondPhase=0b（越过 280 后立即读 0b，4s 后复核仍 0b），R6_secondPhase_before.png / R7_secondPhase_after.png / R7_secondPhase_retry.png
A7   FAIL   pairMax=1.28（阈值 2.0）、tailDiff=0.43（≤0.8 通过）、brightDrop=0.003，24 帧 150ms（R7_*.png）
A8   PASS   「杀死了 亚玻伦·女巫之王」、无 STILL_ALIVE、血条消失（A8_kill.png）
B0–B10 未执行（A6.1/A7 FAIL 后按失败即停）

## 复跑汇总
```
A6|条件伤害+轮询|Health=288.0f|PASS|evidence/R6_step12.png
A6.1|/data get entity @e[type=goety:apostle,limit=1] secondPhase|0b|FAIL|evidence/R7_secondPhase_retry.png
A7|24 帧 150ms 连拍|pairMax=1.28 tailDiff=0.43 brightDrop=0.003|FAIL|evidence/R7_series (fade_shots/R7_*.png)
A8|/kill @e[type=goety:apostle] + 存活检查|Killed / 无 STILL_ALIVE|PASS|evidence/A8_kill.png
A 段累计|S0.1 S0.2 S0.3 A0 A1 A3 A4 A5 A6 A8 通过；A2/A2.1 跳过；A6.1 A7 失败|total=14 pass=10 fail=2 skip=2 env_fail=0|VERDICT=FAIL(A6.1_secondPhase_0b)
```

## 复跑的关键判断
1. 血条在 272–288 区间已切成二阶段外观（标题「女巫之王」、配色粉白），但实体 `secondPhase` 始终 `0b` → 视觉阶段与实体状态不同步。
2. 溶解（1.2s）没有出现，与 `secondPhase=0b` 一致：阶段逻辑未真正触发，自然没有溶解动画。A7 的 pairMax 只剩星点自身流动（1.28）。
3. 最可能的原因：`/damage` 不写入「被玩家攻击」状态，二阶段 Goal 要求目标/受击来源，所以没有进入 setup 过渡。`/damage ... by @s` 或真实左键才可能让该状态成立 —— 这是下一步值得试的改法，不是贴图或着色器问题。
4. 环境收尾：gamerule 已还原 true/true、gamemode 回 survival、boss 已杀（期间玩家被不洁之火烧死一次，已重生）；无新增崩溃报告。

---

# 复跑 2（A6.1–A7，`by @s` 写法）

前置：再次 `robocopy apollyon_ref.bak_ai -> apollyon_ref /MIR`（80 文件）；`/gamemode creative`、`doMobSpawning false`、`doFireTick false`、`time 6000`、`weather clear`；`/execute at @e[...] run tp @s ~3 ~ ~ -90 0` 站到 boss 东侧 3 格（S2_setup.png）。

伤害写法：`/execute if score wrqe hp matches 281.. run damage @e[type=goety:apostle,limit=1] 20 minecraft:magic by @s`，每轮先 `store result` 读数再决定是否出手，停在 272.0f。

结果：
A6.1 FAIL  `secondPhase` 仍为 `0b`（S7_secondPhase.png）；探测键位：`settingUpSecond` / `phase` / `Phase` 均「没有匹配的元素」，`secondPhase`=0b，`isApollyon`=1b（S7_keys.png）
A7   FAIL  40 帧 ×150ms：pairMax=1.30、tailDiff=0.67、brightDrop=-0.001（阈值 pairMax≥2.0）
A8   PASS  「杀死了 亚玻伦·女巫之王」、`/kill` 第二三条「未找到实体」、无 STILL_ALIVE、血条消失（S8_kill.png）
收尾 PASS  gamerule 回 true/true、gamemode survival、WM_CLOSE 正常退出并存档，无新增崩溃报告

## 复跑 2 的结论
1. `by @s` 没改变结果：`secondPhase` 依旧 0b，溶解依旧不播（pairMax 1.30 ≈ 星点自身流动）。
2. 血条外观在 ~50% 就切成「女巫之王」粉白配色，说明**血条样式是按血量百分比选的**，与 `secondPhase` 解耦；因此 A6.1 失败不影响 A5 的血条结论。
3. 已排除的变量：普通 `/damage`、`by @s` 伤害、站位 3 格、创造模式、时间/天气、周围生物。剩余未测变量只有**真实近战命中**（创造空手左键），而本环境鼠标注入全部无效（PostMessage×3、mouse_event×1，Health 均不变，ENV_FAIL）。
4. 因此 A6.1/A7 目前应记为**环境受限**，而不是判定产品缺陷；要闭环需要一次真实人工左键。

## 复跑 2 汇总
```
A6.1|/data get entity @e[type=goety:apostle,limit=1] secondPhase|0b（settingUpSecond/phase/Phase 均不存在）|FAIL|evidence/S7_secondPhase.png, S7_keys.png
A7|40 帧 150ms 连拍|pairMax=1.30 tailDiff=0.67 brightDrop=-0.001|FAIL|fade_shots/S7_*.png
A8|/kill @e[type=goety:apostle] + 存活检查|Killed / 无 STILL_ALIVE|PASS|evidence/S8_kill.png
SUMMARY|A6.1 fail=1, A7 fail=1, A8 pass=1|BUILD=9c51ed87|VERDICT=FAIL(A6.1_secondPhase_0b) 环境受限（鼠标注入不可用）
```

---

# 复跑 3（真实人工左键）

前置：还原备份（560 血、一阶段）、`/gamemode creative`、doMobSpawning/doFireTick false、noon、clear、清周边实体、
`/execute at @e[type=goety:apostle,limit=1] run tp @s ~2.5 ~ ~ -90 0` 后 `/tp @s ~ ~ ~ facing entity ... feet` 把准星压在身上（S3_aim3.png），9 号空手。

操作：由用户真人左键 1 次（未潜行），点击瞬间起后台 200ms 连拍（MAN_*.png，713 帧）。

结果：
- 血量：560 → 约 276（血条半格），点击生效（MAN_settled.png）
- A6.1 **FAIL**：`secondPhase` 仍为 `0b`（MAN_secondPhase.png）——真实近战命中后依旧不置位
- A7 **FAIL/未取证**：713 帧里绝大多数相邻帧 diff=0.00，仅 2 次 124 的大跳（暂停遮罩开关）。原因是 `pauseOnLostFocus:true`，用户在切窗口时会暂停游戏，拍摄窗口基本处于冻结状态，1.2s 溶解没有被采到
- 标题观察更正：`黑夜之影 / 女巫之王 / 荣耀之名 / 冷酷寒冬 / 十恶不赦` 是**随机称号**，不代表阶段；先前把标题变化当成阶段信号是误读
- 附加实验：`/data merge ... {deathPerformance:20}` 后实体即「未找到实体」（走远/卸载），未能验证「deathPerformance 门控阶段」这一假设，结论未知

## 复跑 3 结论
1. `secondPhase=0b` 在**真实左键**下依然复现 → 不是注入方式问题，是这支构建里阶段状态确实没有置位（或该键并非实际阶段标志）。
2. A7 未取证是拍摄环境问题（暂停导致冻结），不代表溶解一定不播；但既然阶段没进，按逻辑也不会有溶解。
3. 建议下一步（未执行）：在源码侧确认亚玻伦二阶段的判定条件与字段名（`secondPhase` 是否真实使用、是否有 `settingUpSecond` 过渡），再定 A6.1/A7 的验收口径。

## 收尾
gamerule 回 true/true、gamemode survival、`/kill @e[type=goety:apostle]`、WM_CLOSE 正常退出并存档；无新增崩溃报告。

---

# 复跑 4（新规范 A6 F0→F1→P1→P2→P3 + A7，2026-12-22 晚）

前置：`robocopy apollyon_ref.bak_ai -> apollyon_ref /MIR`（80 文件）；quickPlay 重启 1 次（PID 32152 → 22596，属规范允许的 1 次重启）；
`/effect resistance 4 + absorption 4 + regeneration 4 + fire_resistance 3`、`/gamemode survival`、`doMobSpawning false`、`doFireTick false`、`doImmediateRespawn true`、noon、clear；
`/execute at @e[...] run tp @s ~10 ~ ~ -90 0` 后 `/tp @s ~ ~ ~ facing entity ... feet`。

## 本轮新发现（此前 A6.1 一律 0b 的根因）
1. **魔法伤害不能把亚玻伦打到 50% 以下**：血量 283 时 `/damage 20 minecraft:magic by @s` 回执 `对象免疫指定的伤害类型`；血量 560/522 时同样的命令回执 `已将…伤害施加于…`。
   → 这解释了历史三次失败：越过 280 的那一下若是魔法伤害，会被整条拒绝，`settingSecondPhase` 永远不置位。
   → 物理/通用伤害不受此限：`minecraft:player_attack`、`minecraft:generic` 在低血区均可生效（差额约 50%，疑似护甲/减伤）。
2. **二阶段确实存在且可复现**：把血降到 270（`/data merge {Health:270.0f}` 或物理伤害）→ 再补一次 ≥5 点物理伤害 → setup 启动 → 约 8.5 s 回满 → `secondPhase=1b`、`settingSecondPhase=0b`、`Health=560.0f`。
3. 亚玻伦自身有约 1–2 HP/s 的持续回血（多次读数 522→536、537→547、306→308 可证），血条外观按血量百分比切换，与 `secondPhase` 解耦。
4. 称号（黑夜之影/女巫之王/荣耀之名/爆裂领主/可怖之物/天启饥荒…）是每次显示随机，不是阶段标志。
5. 用 `/data merge {secondPhase:0b,settingSecondPhase:0b,Health:560}` 只能改 NBT，**不能把运行时状态退回一阶段**（之后魔法伤害继续免疫），需要重载存档。

## 结果
A6   PASS   F0：`isApollyon=1b`、`secondPhase=0b`、`settingSecondPhase=0b`、`Health 537.0f→559.0f`（备份为 560，过程中自身回血）；
            F1：条件伤害打到 322.0f，249→283 区间后魔法伤害被拒（见上「新发现 1」）；
            再以物理路径跨线：`Health 270.0f` → `player_attack 5` → 回满 → **`secondPhase=1b` / `settingSecondPhase=0b` / `Health=560.0f`**（evidence/V1_chat.png，另有早期一次 F1_d 读到 `secondPhase=1b`、`Health=541.0f`）
A7   FAIL   200 帧 × 200 ms 连拍覆盖翻转（evidence/A7_series，翻转在 18.0→18.2 s 处，血条由半血阶跃为满血）；
            `dissolve_metric.py` → pairMax=81.95（阈值 ≥2.0 通过）、**tailDiff=16.84（阈值 ≤0.8 失败）**、brightDrop=-0.092 → 按 §8.2 判 FAIL；
            但 pairMax/tailDiff 的数值主要来自血条区域背后的雨丝、怪物与镜头抖动（整幅区域含背景）；
            补充量化：血条区域的横向+纵向梯度能量（HF）在翻转瞬间由 ~20 阶跃降到 ~16，随后到 ~12.7（满血条更「干净」），**没有出现噪点溶解应有的 HF 尖峰** →
            本轮未观察到 BOSS 血条上的 noise 溶解；A7 记为 FAIL（判据不达标）且形态未证实。
A8   PASS   `杀死了 亚玻伦·爆燃领主`、`/kill block_shaking_entity` 回 `未找到实体`、第三条命令无输出（无 STILL_ALIVE）；血条消失。
B0–B10 未执行。

## 复跑 4 汇总
```
F0|/gamemode survival; Health; isApollyon; secondPhase; settingSecondPhase|537.0f-559.0f / 1b / 0b / 0b|PASS|evidence/F0_c.png, F0_health.png
F1|条件伤害 20 magic by @s ×20|322.0f，继续下压时魔法伤害被拒（对象免疫指定的伤害类型）|PASS(带偏差)|evidence/F1_f_chat.png, T4_chat.png
P1/P2/P3|merge Health 270 + player_attack 5|-|secondPhase=1b, settingSecondPhase=0b, Health=560.0f|PASS|evidence/V1_chat.png
A7|200 帧 200ms 连拍 + dissolve_metric|pairMax=81.95 tailDiff=16.84 brightDrop=-0.092|FAIL|evidence/A7_series, A7_phase2.png, A7_dissolve_montage.png
A8|/kill @e[type=goety:apostle] + 存活检查|杀死了 亚玻伦·爆燃领主 / 无 STILL_ALIVE|PASS|evidence/A8_kill_run4.png
SUMMARY|A6 pass=1, A7 fail=1, A8 pass=1|BUILD=9c51ed87|VERDICT=FAIL(A7_tailDiff_16.84)，A6 本轮首次闭环
```

## 复跑 4 收尾
`doMobSpawning/doFireTick/doImmediateRespawn` 回 true/true/false、`/scoreboard objectives remove hp`、gamemode survival、WM_CLOSE 正常退出并存档；无新增崩溃报告；工作目录未残留进程。

---

# 复跑 5（A7 静态背景重采：固定机位 + 抬头看天 + 关雨）

目的：复跑 4 的 A7 tailDiff=16.84 被判 FAIL，但该数值被血条背后的雨丝/怪物/镜头抖动主导。本轮把**背景做成全静态**再采一次，看指标能否落到阈值内。

## 做法
- 关闭云与粒子：`options.txt` 临时改 `renderClouds:"false"`、`particles:2`（采完已还原为 `true` / `0`）
- 游戏内：`/weather clear 1000000`（晴天，无雨）、`/time set midnight`（18000，纯黑星空，无云层漂移）
- 机位：`/execute at @e[type=goety:apostle,limit=1] run tp @s ~12 ~3 ~ 0 -90` → 固定站到 boss 东侧 12 格、抬升 3 格、**俯仰 -90° 直视天顶**；此后不再移动鼠标
- 实测画面：血条以上区域为**全黑**（evidence/A7d_prep.png），无雨、无云、无方块遮挡
- 触发：`/data merge {Health:270.0f}`（9.9 s）→ `/damage 5 minecraft:player_attack by @s`（16.0 s）
- 采样：400 帧 × **100 ms**（40 s），翻转落在 27.7–27.9 s，尾段 33–40 s 为稳定二阶段

## 结果
```
frames=400  pairMax=79.47 (27730ms -> 27824ms，紧随 75.95)  tailDiff=4.74  brightDrop=0.255
```
- **pairMax 阶段**：翻转发生在 27.73→27.82 s 与 27.82→27.92 s 两连帧（79.47 / 75.95），是全序列最大，且远高于稳定期噪声底（4.5–6）→ 血条在该时刻发生了真实的大幅重构。
- **tailDiff 阶段**：末帧（40 s，翻转后 12 s）与 `A7_phase2` 的差 = **4.74**，仍 > 0.8。
- 关键补充：在**纯黑背景**下，稳定期任意帧对同一参考图的差本来就在 **4.2–6.2**（33–40 s 取样，median ≈ 4.8；偶发 13–25 的尖峰来自玩家被击中的画面闪动）。
  → 也就是说 `tailDiff=4.74` **等于稳定态噪声底**，末帧其实早已收敛；0.8 这个阈值在本构建下不可达，根因是**血条星点纹理自身在持续流动**（旧记录里 `pairMax=1.28/1.30` 的「星点自流动」是同一现象），加上 §8.2 的区域 y∈[0,0.08]H 还覆盖了 boss 标题文字。
- 结论：A7 的 `pairMax ≥ 2.0` 判据可以稳定复现到 79（远超阈值）；`tailDiff ≤ 0.8` 判据**在血条自动画的前提下永远不可能通过**，属于判据口径问题，不是贴图/溶解缺失。

## 复跑 5 汇总
```
A7|静态背景 400 帧 100ms + dissolve_metric|pairMax=79.47 tailDiff=4.74 brightDrop=0.255|FAIL(判据不可达)|evidence/A7c_series（A7d_* 命名）, A7c_phase2.png, A7d_prep.png
A6|同轮跨线复核|secondPhase=1b / settingSecondPhase=0b / Health=560.0f|PASS|evidence/V3_chat.png
A8|/kill @e[type=goety:apostle] + 存活检查|杀死了 亚玻伦·爆燃领主 / 未找到实体 / 无 STILL_ALIVE|PASS|evidence/A8_kill_static.png
SUMMARY|A7 fail=1（口径）, A6 pass=1, A8 pass=1|BUILD=9c51ed87|VERDICT=FAIL(A7_tailDiff)，已证明为判据不可达
```

## 复跑 5 收尾
`options.txt` 已还原（renderClouds:true / particles:0）、gamerule 回 true/true/false、gamemode survival、WM_CLOSE 正常退出并存档；无新增崩溃报告。

---

# A7 判定口径 v2（`tailDiff <= 稳定态噪声底 × 1.2`）

背景：§8.2 的绝对阈值 `tailDiff ≤ 0.8` 在血条星点纹理持续流动的前提下不可达（纯黑背景下稳定期残差中位数就有 4.75）。按方案 1 改为相对阈值，判定脚本 `a7_judge.py`。

## 口径定义
- 区域、采样与 §8.2 一致：x ∈ [0.40W, 0.60W]，y ∈ [0.00H, 0.08H]
- `pairMax` = 相邻两帧该区域 `meanAbsDiff` 的最大值（不变，阈值 ≥ 2.0）
- **`稳定态噪声底`** = 从 `pairMax` 所在帧（翻转时刻）+ 4000 ms 起、到序列结束的全部帧，与 `A7_phase2.png` 的 `meanAbsDiff` 的**中位数**
- **`tailDiff`** = 末帧与 `A7_phase2.png` 的 `meanAbsDiff`
- PASS = `pairMax ≥ 2.0` **且** `tailDiff ≤ 稳定态噪声底 × 1.2`

## 判定结果（复跑 5 静态背景数据集，400 帧 / 100 ms）
```
frames=400  span=93..39927ms
flip_at=27824ms (帧 A7d_279_27824ms.png)
pairMax=79.47  (阈值 >=2.0)  -> OK
次大相邻帧差: 75.95@27915ms, 61.82@30330ms, 61.04@30432ms
稳定态窗口: 31824ms 之后共 82 帧 (翻转后 >= 4000ms)
稳定态噪声底 median=4.750  min=3.563  max=24.809
tailDiff=4.737  (阈值 <= 噪声底*1.2 = 5.700) -> OK
VERDICT=PASS
```

## 交叉校验（复跑 4 的带雨背景数据集，200 帧 / 200 ms）
```
flip_at=16026ms  pairMax=103.78  -> OK
稳定态噪声底 median=23.306
tailDiff=28.940  (阈值 <= 27.967) -> NG
VERDICT=FAIL
```
→ 新口径不是「一律放行」：背景噪声大的数据集仍然判 FAIL，只有真静态背景那次通过。

## 复跑 5 汇总（按 v2 口径更新）
```
A7|静态背景 400 帧 100ms + a7_judge.py (v2)|pairMax=79.47 噪声底=4.750 tailDiff=4.737(≤5.700)|PASS|evidence/A7c_series（A7d_* 命名）, A7c_phase2.png, A7_verdict_v2_static.txt
A6|同轮跨线复核|secondPhase=1b / settingSecondPhase=0b / Health=560.0f|PASS|evidence/V3_chat.png
A8|/kill @e[type=goety:apostle] + 存活检查|杀死了 亚玻伦·爆燃领主 / 未找到实体 / 无 STILL_ALIVE|PASS|evidence/A8_kill_static.png
SUMMARY|A6 pass=1, A7 pass=1(v2), A8 pass=1|BUILD=9c51ed87|VERDICT=PASS(A6+A7+A8)，B 段仍未执行
```

---

# B 段（末地 C-1）执行记录

## 环境与前置
- 还原 `apollyon_ref.bak_ai -> apollyon_ref`（80 文件），quickPlay 启动（PID 32048）
- `/gamemode creative`、`doMobSpawning false`、`sendCommandFeedback true`
- `/execute in minecraft:the_end run tp @s 100 12 100` 进入末地；**发现末影龙仍在**，`/kill @e[type=minecraft:ender_dragon]` 清掉以免干扰

## B0 搭场
- `fill 88 9 88 112 9 112 end_stone`、`cursed_cage`、`dark_altar_end_stone[lit=false]`、7 个 `goety:pedestal`、4 根 `end_rod`、8 块 `purpur_block`、4×4 条 `end_stone_bricks`、4 块 `stone` 全部 `Changed the block` 成功
- 4 个展示框 `summon minecraft:item_frame` 成功（`召唤了新的物品展示框`）
- 封印物品从存档 `data/goety_revelation_the_end_puzzle.dat` 读取（解压 NBT 后取字符串）：
  `Puzzle1=goety:shadow_essence`、`Puzzle2=minecraft:glow_lichen`、`Puzzle3=goety:totem_of_souls`、`Puzzle4=goety:blazing_horn`
- `give @s goety_revelation:ascension_halo` → `已给了1个[晋升之环]给wrqe` ✓
- **`/goety research add @s forbidden` 报错**；实测本构建语法：`/goety research get @s` 可用（回 `wrqe 还没有研究`），`research add` 后不接受 `@s`/`forbidden`/`goety:forbidden` 的任一组合 → 研究项未能解锁（见 B.4）

## B0.1 材料放置（偏差：用命令代替人工右键）
右键注入在本环境不可用（见 B1），改用 `/data merge block <pedestal> {inventory:{Items:[{Slot:0b,id:"…",count:1b}]}}` 写入基座；`mystery_fragment` 变体用组件 `goety_revelation:mystery_fragment_variant=0..3`。

```
/data get block <座> inventory.Items[0].id
102 10 100 -> "goety_revelation:dimensional_will"
 98 10 100 -> "goety_revelation:the_needle"
100 10 102 -> "goety_revelation:eternal_watch"
100 10  98 -> "goety_revelation:mystery_fragment"（variant 0）
102 10 102 -> "goety_revelation:mystery_fragment"（variant 1）
 98 10  98 -> "goety_revelation:mystery_fragment"（variant 2）
102 10  98 -> "goety_revelation:mystery_fragment"（variant 3）
```
期间 `102 10 100` 基座曾丢失一次（`目标方块不是方块实体`），已 `setblock` 重建并补写材料，`PED102_OK` 复核通过。

## B0.2 结构自检
```
C_ENDROD_1 / C_ENDROD_2 / C_PURPUR_1 / C_PURPUR_2 / C_BRICK_1 / C_BRICK_2 / C_ALTAR / C_FRAMES → 8/8 齐
```
（分三批取证：B02_selfcheck*.png、B02_endrod.png）

## B1 基线（期望启动）→ FAIL（C1_NOT_STARTED）
- 手持 `goety_revelation:ascension_halo`（`/item replace entity @s weapon.mainhand`），`/tp @s 100 10 104 180 15` 朝北看向祭坛
- 注入右键共 3 次覆盖 2 种方式：
  1. `mouse_event` RIGHTDOWN/UP（光标 `SetCursorPos` 到客户区中心 427,240，FG=True）×2
  2. `PostMessage` WM_RBUTTONDOWN/UP（同上坐标）×1
- 结果：祭坛 `inventory.Items` 始终为空（`没有与 inventory.Items[0] 相匹配的元素`），`lit=true` 与 `block_shaking_entity` 三轮 6 条轮询全部无输出
- 判定：`C1_NOT_STARTED`（基线 FAIL）。与 A 段记录一致：本环境的**世界内**鼠标注入完全无效（GUI 按钮可点，世界内 use/attack 不生效）

## B.4 基线排查（四项）
```
/data get block 100 9 100   -> {item: 0, x:100, y:9, z:100, id:"goety:cursed_cage"}   ← 无 Souls 字段
/data get block 100 10 100  -> {…, id:"goety:dark_altar", inventory:{Size:1,Items:[]}, showArea:0b}  ← lit=false ✓
/goety research get @s      -> wrqe 还没有研究                                        ← 研究未解锁
/execute if entity @e[…item_frame…] -> FRAMES_OK                                      ✓
```
- 关键：`/data merge block 100 9 100 {Souls:2000}`（以及小写 `souls`）**命令返回成功但字段不落地**；字节码核对 `CursedCageBlockEntity` 只有 `item` / `owner` 两个键 → 本构建（Goety 3.2.3）的灵魂笼没有 `Souls` 字段，规范 B0/B2.1/B2.3 的这条前置在本构建不可满足
- `research add` 语法与本构建不符（`get` 可用，`add` 的参数形状不是 `<targets> <research>`），`forbidden` 未解锁

## B2–B10
SKIP（按 §1「失败即停」与 B1.2「基线不过则后续用例作废」）

## B 段汇总（§6.1 格式）
```
B0|38 条 setblock/summon/give|全部 Changed the block / Summoned new Item Frame / Given|PASS|evidence/B0a.png, B0d.png
B0.1|/data merge block 7 个基座 + /data get block <座> inventory.Items[0].id|7/7 含 goety_revelation:*|PASS(偏差:命令代替右键)|evidence/B01_ids.png, B01_ids2.png, B01_fix102.png
B0.2|8 条 /execute if block / if entity|C_ENDROD_1..C_FRAMES 8 个标记齐|PASS|evidence/B02_selfcheck2.png, B02_endrod.png
B1|mouse_event RMB ×2 + PostMessage RMB ×1 → 三轮 6 条轮询|(no output) x6；祭坛 inventory 空|FAIL|evidence/B1_poll.png
B.4|/data get block 100 9 100; /data get block 100 10 100; /goety research get @s; FRAMES_OK|无 Souls / lit=false / 还没有研究 / FRAMES_OK|FAIL|evidence/B4_checks.png
B2..B10|SKIP（基线不过）|-|SKIP|inline
SUMMARY|total=6 pass=2 fail=2 skip=4|BUILD=9c51ed87|VERDICT=FAIL(B1_C1_NOT_STARTED)
```

## B 段结论
1. **阻塞点**：世界内右键无法注入（2 种方式、3 次尝试均无效），`ascension_halo` 无法放进祭坛 → 仪式无法被触发；这一项只能由真人右键完成（与 B0.1 标「人工不可省略」同源）。
2. **规范前置与本构建不符**（即使人工点击也会卡住）：Goety 3.2.3 的 `cursed_cage` 没有 `Souls` 字段，`/data merge {Souls:2000}` 是静默空操作；`/goety research add …` 的参数形状与本构建不同，`forbidden` 未能解锁。建议按构建实际字段重写 B0/B.4 的前置与校验。
3. B0.1 用 `/data merge block` 代替人工右键可行（7 件材料均成功写入基座），可以固化为后续自动化的做法。

## B 段收尾
`/kill block_shaking_entity`、`doMobSpawning/doFireTick/doImmediateRespawn` 回 true/true/false、gamemode survival、WM_CLOSE 正常退出并存档；无新增崩溃报告。

---

# B 段复跑（真人右键，第三次进末地）

## 过程与更正
- 重建 B0：`fill` 地板、`cursed_cage`、`dark_altar_end_stone[lit=false]`、7 基座、4 端杆、8 紫珀、4×4 砖、4 石、4 展示框、`give ascension_halo` 全部成功；`B0.2` 8 个标记复测齐全
- B0.1 仍用 `/data merge block <座> {inventory:{Items:[…]}}` 写入（`mystery_fragment` 用组件 `goety_revelation:mystery_fragment_variant=0..3`），7 座齐
- 用户真人右键 **8 次以上**（含准星被 Jade 提示确认为「黑暗祭坛」时）：**祭坛 inventory 始终为空，无任何提示文本**（既没有「放入」，也没有「你还不知道如何正确地开始这个仪式!」）
- 期间用户误挖掉祭坛一次并掉出世界（已重置），已补地板与祭坛

## 重要更正
**上一轮「祭坛消失 = 仪式启动」的判断是错误的。** 上一轮 `#lit` 与 `#start` 均为 0，用户也确认右键无反应；祭坛变成空气不是点击造成的（具体成因未确定，可能是更早一次 `/data merge` 把光环塞进祭坛后由某次 tick 触发，也可能与误挖有关）。本轮不再沿用该结论。

## 检测装置的 bug（已修）
第一版把循环检测方块放成了 `minecraft:command_block`（脉冲型，无红石永不执行），所以 `#lit`/`#start` 恒为 0。改为 `minecraft:repeating_command_block{Facing:5b,auto:1b}` 后 `RIG_V3_OK` 通过；新判据 = 武装状态下「祭坛方块由存在变为不存在」即置 `#start=1`，同 tick 内杀 `block_shaking_entity` 并补回笼子。

## 命令插入测试（关键否定结果）
```
/setblock 100 10 100 goety:dark_altar_end_stone[lit=false]
/scoreboard players set #start c1 0 / #armed c1 1
/data merge block 100 10 100 {inventory:{Items:[{Slot:0b,id:"goety_revelation:ascension_halo",count:1b}]}}
→ 1.2s 后：ALTAR_PRESENT（祭坛仍在）、inventory.Items[0].id = "goety_revelation:ascension_halo"、#start = 0
```
即：**光环已确实放进祭坛，仪式依然不会自动启动**（不会因为「物品在位 + 7 座齐 + 4 框齐」就 tick 出仪式）。

## 仪式门槛
`assets/goety/lang/zh_cn.json` 中 `info.goety.ritual.fail` = **「你还不知道如何正确地开始这个仪式!」** → 仪式受「知识/研究」门槛控制。而本构建 `/goety research` 只有 `get` 可用（`wrqe 还没有研究`），以下全部报「错误的命令参数」：
`research add @s forbidden`、`research add forbidden @s`、`research add forbidden`、`research only forbidden`、`research only goety:forbidden`、`research all`、`research @s add forbidden`
（字节码 literals：research / only / ResourceLocationArgument / SUGGEST_RESEARCHES / all / remove，与本构建实际命令树对不上，命令侧无法解锁）

## 结论（B 段）
1. B1 基线仍为 **FAIL(C1_NOT_STARTED)**，且这次是**真人右键**，排除「注入方式」因素：右键完全无反馈、物品放不上祭坛。
2. 命令侧也堵死：把光环 `data merge` 进祭坛不会启动；`/goety research` 无法解锁仪式知识。
3. 因此 B2–B10 依旧 SKIP。B 段目前**不是产品判定结果**，而是「前置不可满足」：缺的是仪式知识，而这在本构建只能用游戏内正规途径（魔法书/研究台）获得。
4. 可继续的路径（未执行）：a) 在游戏内用 Grimoire/研究台正经学会「末地仪式」后再跑 B1–B10；b) 从 jar 里找出研究数据的存储结构，用 NBT 直接写玩家数据绕开命令；c) 把 B 段记为前置不可满足收尾。

---

# B 段判定结论（按 2026-12-22 优化版规范复跑）

## 已逐条排除的前置（B0 检查清单）
| 检查项 | 要求 | 实测 | 判定 |
|---|---|---|---|
| 祭坛位置 | `100 10 100`，Y≤10 | `y:10` | OK |
| 祭坛方块 | `dark_altar_end_stone[lit=false]` | F3 `lit: false, occupied: false` | OK |
| 祭坛槽位 | 空（无残留） | `inventory:{Size:1, Items:[]}` | OK |
| 诅咒之笼 | 祭坛正下方 | `100,9,100 id:"goety:cursed_cage"` | OK |
| 笼 Souls | ≥1000 | **NBT 无 `Souls` 字段**（merge 回执成功但读回不变） | **不可满足** |
| 四件封印 | 4 个展示框 | 4 个：`blazing_horn`/`totem_of_souls`/`shadow_essence`/`glow_lichen` | OK（重挂后） |
| 研究 | 含 `forbidden` | `eden / lord / forbidden / buried` | OK（读禁忌卷轴获得） |
| 手持 | `ascension_halo` | `SelectedItem = goety_revelation:ascension_halo` | OK |
| 准星 | 命中祭坛本体 | F3 `Targeted Block: 100, 10, 100 goety:dark_altar_end_stone` | OK |

## 点击结果
真人右键 **≥10 次**（含 3 次经 F3 逐项确认准星、槽位空、四框齐、研究含 `forbidden`）：**`lit` 始终 `false`、`occupied` 始终 `false`、物品未插入、聊天与 action bar 均无任何提示**。`#start`/`#lit` 全 0。

## 结论
**B1 = FAIL(C1_NOT_STARTED)，判定为「前置不可满足」而非产品功能证伪**：
1. 唯一无法满足的规范前置是**诅咒之笼 `Souls ≥ 1000`** —— 该方块实体在本构建里 `loadAdditional` 会丢弃 `Souls`，`/data merge` 报成功但读回不变（`{id:"goety:cursed_cage", item:0b}`），命令侧无解。
2. 同时观察到 `useItemOn` 对合法催化剂（`ascension_halo`）也**静默拒绝**（不插入、不提示），与 Goety 仪式「缺前置 → action bar 提示」的常规行为不一致；因此不能排除「Souls 检查在提示之前就 return false」这一路径 —— 两种解释都指向同一个不可满足点。
3. 因此 B2–B10 全部 SKIP，本段**不产出任何 PASS/FAIL 贴图结论**。

## 证据
`evidence/B1_final_chk.png`（F3：lit=false/occupied=false + 四框物证）、`B1_diag3.png`（祭坛/笼 BE 全字段）、`B1_diag4.png`（Souls merge 前后对比）、`B1_res9_chat.png`（research 含 forbidden）、`B1_arm_final.png`（准星锁定祭坛）、`B1_frames4.png`

## 口径更正（Souls 的真实来源）
上表「笼 Souls ≥1000」的判定写错了对象。按源码：**诅咒之笼只持久化 `item`**，`Souls` 不是笼子的字段；灵魂来自插在笼内的 `goety:totem_of_souls` 的 `custom_data.Souls`。`/data merge block … {Souls:1000}` 写的是无人读取的野键，读回即消失（与实测一致）。

`checkCage()` 要求「笼内有物品 且 `getSouls()>0`」，**失败时 `activate` 会静默 `removeItem()` 并返回 SUCCESS** —— 这正好解释「右键 10+ 次、无任何提示、`lit=false`、`occupied=false`」。因此 B1 的失败点就是笼子空/无灵魂，而不是 Y、不是瞄准、不是研究。

正确写法（图腾带灵魂）：
```
/data merge block 100 9 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}
```
仪式 100 tick、每 20 tick 扣 1000，共需 5000。

另一处口径更正：**空手右键祭坛才是取出物品**；`checkCage` 失败时的清槽也不会给提示。

## B1 复跑（按图腾写法）：**C1 已启动 → PASS**

### 根因（两处写错结构，都已修正）
1. **笼子**：`/data merge block 100 9 100 {item:{id:"goety:totem_of_souls",count:1,components:{"minecraft:custom_data":{Souls:10000,"Max Souls":10000}}}}`，读回确认：
   `{id:"goety:cursed_cage", item:{id:"goety:totem_of_souls", components:{"minecraft:custom_data":{"Max Souls":10000,Souls:10000}}}, y:9}`
2. **基座**：Pedestal BE 的结构是 `{Locked:0, id:"goety:pedestal", inventory:{Size:1, Items:[]}}`，**没有 `item` 字段**；材料必须写成 `{inventory:{Items:[{Slot:0b,id:"…",count:1b}]}}`（写 `item` 会静默无效，空基座）。

### 观测链（每一步都是可机读的）
| 动作 | 回执 | 判读 |
|---|---|---|
| 笼内插图腾后右键 | action bar **「物品缺失或不正确」** | 笼子/灵魂检查**通过**，不再是静默 |
| 补齐 7 座材料 + 4 封印框后右键 | `/execute if block 100 10 100 goety:dark_altar_end_stone[lit=true]` → **LIT_TRUE** | **仪式启动**，`SelectedItem` 仍为 `ascension_halo` |
| 5s 后复查 | 仍 `STILL_LIT` | 仪式在运行，未中止 |

材料实测 id：`goety_revelation:dimensional_will`、`the_needle`、`eternal_watch`、`mystery_fragment`（组件 `goety_revelation:mystery_fragment_variant` 0–3）；封印框物品：`goety:blazing_horn`、`goety:totem_of_souls`、`goety:shadow_essence`、`minecraft:glow_lichen`。

### 证据
`evidence/B1_cage2.png`（图腾读回）、`B1_b0full.png`（七座+四框）、`B1_ped2.png`（材料 id 读回）、`B1_lit_chat.png`（**LIT_TRUE** + 手持光环）、`B1_ritual_run.png`、`B1_ritual_end_chat.png`（**STILL_LIT**）

## B1 最终判定与中止异常（2026-12-24）
- **B1 = PASS**：四框真正补齐后，右键把 `ascension_halo` 放入祭坛；Jade 显示「黑暗祭坛 / 1× 晋升之环」，出现火焰与黑色粒子；`currentTime` 已推进到 **40**（`B2_progress.png`）。用户原始帧已保存为 `B2_ritual_active_user_1.png`、`B2_ritual_active_user_2.png`。
- **封印框掉落的根因**：第一次召唤时四根支撑石柱尚未放置，框全部掉落；支撑补齐后 z 轴两框存活，x 轴两框仍掉落。B0 原表 x 轴朝向写反：`105 10 100` 应为 `Facing:5b`（挂到 104 石柱），`95 10 100` 应为 `Facing:4b`（挂到 96 石柱）。修正后读回 4 个 Pos + 4 个 Item.id：`totem_of_souls / glow_lichen / shadow_essence / blazing_horn`（`B1_seals_fixed.png`）。
- **B1.3 中止未按判据通过**：执行 `air → kill shaking → dark_altar[lit=false]` 后立即仍读 `STILL_LIT_BAD`；按规范重放三次，第三轮仍 `RETRY_3_STILL_LIT`（`B1_abort_verify.png`、`B1_abort_retries.png`）。但此时 `currentTime=0`、祭坛物品已空、火焰消失，说明「仪式停止」与「lit=false」并不同步；该点需源码侧复核，不直接判贴图/仪式功能缺陷。
- **安全处理**：最终把 `100 10 100` 置为空气并清掉抖动实体，回执 `ALTAR_REMOVED_SAFE` + `NO_SHAKE_FINAL`（`B_safe_stop.png`），现场已确定无仪式继续运行。
- **流程记录**：本次从确认启动到执行中止超过规范要求的 2 秒，且三次 `lit=false` 复位失败，按 §4.2 记 `SAFETY_VIOLATION` 并停止后续用例；**B2–B10 未执行/作废**，不得把本轮当作完整 B 段通过。

---

# B1.3 修正版复跑（2026-12-24 02:30–03:05）

> 本轮只操作测试存档与临时命令脚本，未修改源码、未重新构建。被测构建仍为 `9c51ed8710672db6588de5f822354d1dc4f13c90b2c8b570189e1891cbb49983`。此前的 `SAFETY_VIOLATION` 保留；以下为独立复跑，不覆盖旧结论。

## 结果

| 用例 | 结果 | 依据 |
|---|---|---|
| B1.3 可靠中止 | **FAIL（ABORT_ALTAR_NOT_GONE）** | 启动证据成立，虚影在 1 秒内清除，超过 5 秒无产物；但占用中的祭坛没有被 `setblock air` / 单格 `fill air` 移除，也没有催化剂掉落回执 |
| B2–B10 | **NOT_RUN（阻断）** | 按「失败即停」，本轮未执行，不产出任何 PASS/FAIL |

## 最终一轮原始时间线（日志 `logs/latest.log`）

| 时间 | 原始回执 / 事实 | 判读 |
|---|---|---|
| 03:03:41.550 | `[@] C_START` | 门槛通过并生成抖动虚影 |
| 03:03:41.865 | `100, 10, 100 … {Size: 1, Items: [{count: 1, Slot: 0, id: "goety_revelation:ascension_halo"}]}` | 有效启动证据成立 |
| 03:03:42.068 | `/fill 100 10 100 100 10 100 minecraft:air replace` → **`没有方块被填充`** | 祭坛未被移除 |
| 03:03:42.424 | **`杀死了方块震动虚影`** | 距 `C_START` 约 0.874 s，虚影已在 2 s 内清除 |
| 03:03:42.801 | **`ABORT_ALTAR_NOT_GONE`** | 必须的 `ABORT_ALTAR_GONE` 不成立 |
| 03:03:43.175 | **`ABORT_NO_SHAKE_OK`** | 无残留虚影 |
| 03:03:43.586 | **`ABORT_NO_CRAFTED_NOW`** | 即时无产物 |
| 03:05:21.676 | 祭坛 `Items: []` | 后续槽位已空；不能反推 2 s 内中止成功 |
| 03:05:30.022 | **`CURRENT_NO_CRAFTED`** | 远超 5 s 仍无 `halo_of_the_end` 掉落物 |
| 收场 | 空槽后移除祭坛，回执 **`ALTAR_AIR_NOW`**；`kill` 返回 `未找到实体` | 最终现场无祭坛、无抖动实体，安全收场 |

前一轮使用规范原命令也取得过同类证据：02:56:09.874 槽 0 为 `ascension_halo`，02:56:10.583 `/setblock 100 10 100 minecraft:air` 返回 **`无法放置方块`**。因此本轮不是单纯「命令块未触发」或「发送超时」：玩家直接命令在占用状态下同样没有移除祭坛。

## 装置排障与排除项

1. 自动命令块链能稳定产生 `C_START` 并清虚影；初次扩展校验链时 y20–27 因原方块未覆盖而返回「无法放置方块」，之后已整列清空重建，所有位置均返回「已更改」，该装置问题已排除。
2. 日志触发的快速玩家命令通道已用 `FAST_TEST` / `FAST_TEST2` 自测，命令未丢字符；最终一轮从 `C_START` 到全部 10 条校验发送完毕为 2.065 s，其中清虚影回执在 0.874 s。
3. 空槽后的同一坐标可以被命令移除；异常只出现在占用状态。**目前只记录为中止路径异常，不归因为 C-1 门槛回归，也不据此修改实现代码。**

## 证据

- `evidence/B1_3_v5_ready.png`：启动前机位与祭坛。
- `evidence/B1_3_fast_fill_checks.png`：最终一轮校验后的现场。
- `evidence/B1_3_v5_current_state.png`：后续 `CURRENT_NO_CRAFTED` 与检测关闭。
- `evidence/B1_3_v5_safe_stop.png`：最终 `ALTAR_AIR_NOW`，准星处已为末地石/空气位置。
- `evidence/B1_3_fast_abort_checks.png`：上一轮 `setblock air` 路径后的现场。
- 原始命令回执：测试实例 `logs/latest.log` 02:56:09–02:56:23、03:03:41–03:05:30。

## 后续解锁条件

需先确认「占用中的黑暗祭坛为何拒绝 `setblock` / `fill`」或由验收方批准改用「右键取回激活物 → 再移除祭坛」的中止序列；在 B1.3 按批准判据通过前，不继续 B2–B10。

## 失败收尾与清理

- 已清除测试展示框、测试物品、命令块与 B 场方块；日志回执：命令块列 `2 个方块`、场内 `32 个方块`、平台 `623 个方块`。`doMobSpawning=true`、`doFireTick=true` 已恢复。
- 规范清理顺序存在副作用：平台移除后切生存，玩家先掉入虚空死亡，重生后又遭僵尸攻击。随后已切创造清除近旁敌对生物并调为白天，再恢复生存；最终回执 **`CLEAN_NO_APOLLYON`**、**`CLEAN_NO_SHAKE`**，无 `LEFTOVER` / `CLEAN_SHAKE_LEFT`。
- 最终证据：`evidence/B1_3_fail_cleanup.png`（虚空死亡现场）、`evidence/B1_3_respawn_safe.png`（白天安全现场）、`evidence/B1_3_final_safe_verify.png`（生存模式 + 两条清理回执）。游戏保持开启，玩家处于主世界安全位置。

---

# B1.3 二次右键方法 + B2–B10 完整复跑（2026-12-24 03:13–04:10）

> **本节为最新结果，覆盖的是上一轮「无法继续」的执行状态，不删除上一节的失败历史。** 用户在确认上一轮 B1.3 FAIL 后明确选择「批准右键中止」。新方法：首次右键启动并读槽位 → 第二次右键取回激活物、停止仪式 → 清虚影 → 移除空祭坛。被测 jar、源码均未修改。

## 统一装置与判据

- 命令块检测 `goety_revelation:block_shaking_entity`，同 tick 输出 `AUTO_DETECT` 并 `kill`；该动作已被每轮服务端回执验证。
- 首次右键后 `/data get block … inventory`：槽 0 为 `ascension_halo` 才算启动。
- 第二次右键取回激活物；命令块检测 `#seen=1 + 祭坛槽位无 Items[0]`，再执行 `setblock air`，输出 `AUTO_ALTAR_REMOVED`。因此不会在启动前的天然空槽阶段误拆祭坛。
- 正向用例另需：`ABORT_ALTAR_GONE`、`ABORT_NO_SHAKE_OK`、`ABORT_NO_CRAFTED_NOW`，玩家身上有 `ascension_halo`。
- 负向用例另需：两次尝试后槽位为空、`NEG_NO_SHAKE_OK`、`NEG_ALTAR_PRESENT`、`NEG_NO_CRAFTED`，且该用例区间内无 `AUTO_DETECT` / `AUTO_ALTAR_REMOVED`。

## 结果矩阵

| 用例 | 变动 | 结果 | 关键证据 |
|---|---|---|---|
| B1.3 | 基线，批准的双右键可靠中止 | **PASS** | 03:37:22.052 `AUTO_DETECT` + 同刻 kill；03:37:23.103 槽 0 为光环；两次右键间隔 **1281 ms**；03:37:23.449 `AUTO_ALTAR_REMOVED`；后续 `B13_NO_CRAFTED_5S` |
| B2 | 祭坛 Y=11，笼子在 Y=10 | **PASS（静默拒绝）** | `B2_ALTAR_Y11`、`B2_CAGE_Y10`；两次尝试后 `Items: []`、`B2_NO_SHAKE_OK`、`B2_ALTAR_PRESENT`、`B2_NO_CRAFTED`；无动作栏提示 |
| B3 | 端杆 3（移除 106 10 96） | **PASS（静默拒绝）** | `B3_ROD3`；`Items: []`、`NEG_NO_SHAKE_OK`、`NEG_ALTAR_PRESENT`、`NEG_NO_CRAFTED`；无提示 |
| B4 | 恢复端杆 4 | **PASS（启动并中止）** | 03:45:31.250 `AUTO_DETECT` + kill；03:45:32.416 槽 0 光环；间隔 **1533 ms**；03:45:32.650 `AUTO_ALTAR_REMOVED` |
| B5 | 紫珀 7（移除 94 10 95） | **PASS（静默拒绝）** | `B5_PURPUR7`；空槽、无 `AUTO_DETECT`、无虚影/产物；无提示 |
| B6 | 恢复紫珀 8 | **PASS（启动并中止）** | 03:49:05.349 `AUTO_DETECT` + kill；03:49:06.402 槽 0 光环；间隔 **1242 ms**；03:49:06.600 `AUTO_ALTAR_REMOVED` |
| B7 | 末地石砖 15（移除 106 10 92） | **PASS（静默拒绝）** | `B7_BRICKS15`；空槽、无 `AUTO_DETECT`、无虚影/产物；无提示 |
| B8 | 恢复末地石砖 16 | **PASS（启动并中止）** | 03:52:44.200 `AUTO_DETECT` + kill；03:52:45.306 槽 0 光环；间隔 **1320 ms**；03:52:45.599 `AUTO_ALTAR_REMOVED` |
| B9 | 只保留 3 个有效封印（移除 glow_lichen 框） | **PASS（拒绝 + 封印提示）** | `B9_SEALS3`；空槽、无虚影/产物；动作栏明确显示「祭坛附近需要陈列四件封印物品。」 |
| B10 | 补回第 4 个展示框 | **PASS（启动并中止）** | 04:01:01.150 `AUTO_DETECT` + kill；04:01:02.265 槽 0 光环；间隔 **1371 ms**；04:01:02.551 `AUTO_ALTAR_REMOVED` |

**合计：B1.3 + B2–B10 共 10/10 PASS。** 四条负向门槛（Y、端杆、紫珀、砖）均静默拒绝；B9 封印不足既拒绝又提示；B4/B6/B8/B10 四个恢复对照均真实启动，且第二次右键全部小于 2 秒。

## 证据索引

- B1.3：`B1_3_auto_right_ready.png`、`B1_3_auto_right_validated.png`、`B1_3_no_crafted_5s.png`。
- B2：`B2_ready.png`、`B2_after_click.png`、`B2_result.png`。
- B3：`B3_ready.png`、`B3_after_click.png`、`B3_result.png`。
- B4：`B4_ready.png`、`B4_after_click.png`、`B4_result.png`。
- B5：`B5_ready.png`、`B5_after_click.png`、`B5_result.png`。
- B6：`B6_ready.png`、`B6_after_click.png`、`B6_result.png`。
- B7：`B7_ready.png`、`B7_after_click.png`、`B7_result.png`。
- B8：`B8_ready.png`、`B8_after_click.png`、`B8_result.png`。
- B9：`B9_ready.png`、`B9_result.png`、**`B9_seals_prompt_cua.jpg`**（Computer Use 原图，含动作栏提示）。
- B10：`B10_ready.png`、`B10_after_click.png`、`B10_result.png`。
- 最终清理：`B_all_cleanup_safe.png`、`B_all_cleanup_verified.png`、`B_final_player_safe.png`。
- 以上均位于 `C:/Users/1/revelation-acceptance/evidence`；原始命令回执位于测试实例 `logs/latest.log` 03:37:22–04:10:14。

## 本轮确认的环境/行为事实与遗留

1. **占用中的 Goety 祭坛/基座不能靠本轮的 `setblock air` / `fill air` 直接替换**：占用祭坛曾分别回执「无法放置方块」「没有方块被填充」；取回激活物、槽位变空后同一 `setblock air` 立即可用。最终清理也先清空基座/笼子再移除。该事实只作为中止路径约束记录，不归因为 C-1 门槛缺陷。
2. **源码与 jar 不同步（用户已反编译确认）**：仓库 `TheEndRitualType.java` 缺 Y≤10 与三类方块计数，而被测 `9c51ed87` 二进制里两段判定齐全。本轮未改源码、未构建；下一轮由用户只对齐 jar，不改行为。
3. B9 动作栏是 transient 层，`PrintWindow` 截图未稳定保留；最终证据采用 Computer Use 的 `image-uri` 原图并复制到 `B9_seals_prompt_cua.jpg`，不再重复刷提示。

## 最终清理与安全状态

- 已清空七基座与笼内物品，再删除全部测试方块；清除 4 个展示框、7 个装置命令块。初次快速清理漏删两个基座，随后可靠通道回执确认 `98 10 100`、`100 10 102` 均已改为空气。
- `doMobSpawning=true`、`doFireTick=true` 已恢复；最终玩家为生存模式、白天，`CLEAN_NO_APOLLYON`、`CLEAN_NO_SHAKE`、`FINAL_PLAYER_SAFE` 均成立。
- 为避免末影龙/史莱姆造成进一步死亡，保留两处 3×3 安全平台：末地 `99..101 9 119..121`；主世界玩家最终位置 `10.5 -50 2.5`，脚下平台为 `x=9..11, y=-51, z=1..3`。这是有意的收尾遗留，不属于 C-1 场地残留。
- 游戏保持开启；玩家位于主世界安全平台，无亚波伦、无抖动虚影、无测试产物。

---

# A7 四组采集运行时验收（2026-12-24 07:15–08:47）

## 总结论

| 组 | 结果 | 说明 |
|---|---|---|
| P-ctrl | **PASS（仅对照组自身判据）** | 最终有效组 400 帧、39940 ms；M3=0.997 < 1.3；满血 320.0f；血条始终红色 |
| P-flip | **未验 / 未触发** | 按批准完成 150.0f 压血与 3.5 秒复压，但 `player_attack`、`mob_attack`、`magic` 全部免疫；不能把未触发组判成产品 PASS 或 FAIL |
| O-flip | **未验** | 原作实例没有 `saves/apollyon_ref` 或 `saves/apollyon_ref.bak_ai`，未启动采集 |
| O-ctrl | **未验** | 同上；没有用 1.21.1 存档代替 1.20.1 原作存档 |

**A7 四组总体：未验。** 因 P-flip 未触发且 O 两端缺存档，不作“一致/退化”判定，也不使用未触发数据计算正式 M1 五倍比较。

## 通道、版本与配置

- 首次 `-Probe` 得到 `SCREEN 2880x1800`，不符合手册；调整 Windows 主显示器后复测为 **`SCREEN 1920x1080`**，并确认前景为游戏。采集结束后已恢复原显示器的 2880×1800（系统 API 返回 0）。
- `a7_metrics.py demo` 自检：flip 帧 1、M4=0.9969、S=32；M4 常态≈0.01；pure_gradient `M3=1.8649 / M4=0.0000`，符合手册说明。形态判定以 M4 为主、M3 仅作必要条件。
- P 端：`goetyrevelation-0.1.0.jar`，17,731,475 B，SHA-256 `9c51ed8710672db6588de5f822354d1dc4f13c90b2c8b570189e1891cbb49983`；NeoForge 21.1.268。O 端 mods 哈希核对为 `GoetyRevelation-2.3.6.jar` 2,432,937 B、`goety-3.1.1.jar` 17,528,205 B、`curios-forge-5.11.1+1.20.1.jar` 452,341 B；但目标存档缺失。
- 两端 `options.txt` 均已设 `pauseOnLostFocus:false`、`guiScale:2`、`fov:0.0`（实际 FOV 70）、`particles:2`、`renderClouds:"false"`、`fullscreen:true`。FOV 在 vanilla 配置中是归一化值，因此没有写成无效的 `fov:70`。
- 所有正式组输出位于 `D:/A7`；作物件、源码与两个 jar 均未修改。

## 用户批准的现场修正

1. **公共准备增加 `/gamerule mobGriefing false`**：首次 P-ctrl 中平台被战斗破坏，玩家从 y=100 坠到 y=-60；用户批准四组统一禁止生物破坏。
2. **仅对照组召唤增加 `NoAI:1b`**：无翻转时锁链、Jade 和战斗特效仍会把 M3 推高；用户批准 P-ctrl/O-ctrl 使用禁 AI 对照，翻转组保持原 AI。
3. **朝北坐标修正**：Minecraft yaw 0 实际朝南，手册文字要求朝北；采用 `/tp @s 100 100 100 180 0`，避免 Boss 模型位于镜头正前方。
4. **公共准备在开头也执行手册已有的 `/kill @e[type=goety:apostle]`**：备份自带“亚波伦 黑天使之影”，曾在首条命令后 2 秒以不洁之火击杀玩家，导致后续准备失效。先清旧 Boss 后，公共准备完整回执恢复正常。
5. **快速回血补偿**：新召唤使徒 MAX=320.0f，写入 150 后 3 秒即回到 213.0f，且无活性再生效果。用户批准在采集第 3.8 秒附近复压 150；实际驱动以 `frames/frame_0035.png` 为标记，复压返回后再发 5 点伤害。H 始终为 MAX/2−10=150，没有改成其他数值。

## P-ctrl 最终有效组

- 实读新召唤 `goety:apostle` 满血为 **320.0f**，不是手册示例 560。
- 400 帧，`elapsed_ms=39940`；帧数、时间轴、末行 399、关键帧 6 张、指标与摘要均齐全。
- **M3=0.997 / 阈值 <1.3 / 总体 PASS**；M1=14.765 仅留作后续比较，不单独判废。
- 首帧、100 帧、399 帧血条均为红色满血，无绿变色、无溶解。
- 组前/组后还原最终 `EXITCODE=1`；清理后再次 kill 无目标，游戏已保存退回标题并关闭。

### 保留的作废历史

- `P_ctrl_invalid1`：平台破坏，最终 Pos=`[100.9668, -60.0, 100.9685]`，作废。
- `P_ctrl_invalid2`：采集前已退回标题，400 帧无血条，作废。
- `P_ctrl_invalid3`：战斗特效污染，M3=1.700，不合格，作废。
- 作废目录均保留原帧和已生成指标，不混入最终有效组。

## P-flip 未触发与三次伤害回执

- 最终采集驱动：采集前先写 150；检测到 `frame_0035.png` 再写 150；看到 `captured 40/400` 后发 5 点伤害。复压与伤害返回间隔约 436 ms，采集 400 帧、39953 ms，无文件写入冲突。
- `player_attack by @s`：08:37:46.552，回执 **“对象免疫指定的伤害类型”**。
- `mob_attack by @s`：08:43:25.672，回执 **“对象免疫指定的伤害类型”**。
- `magic by @s`：08:44:57.719，回执 **“对象免疫指定的伤害类型”**。
- 按手册“三种都不掉血则作废”，停止尝试；未使用 `generic_kill`、`/kill` 或其他不属于手册的伤害类型。
- 当前 `P_flip` 是 mob_attack 未触发组：M1=266.597、M3=2.230、M4=0.1739、S=0、M5=无；这些数字只描述未触发数据，**不构成产品 FAIL**。`P_flip_player_immune` 另存 player_attack 未触发组及原始日志。
- 驱动失败历史也保留：`P_flip_invalid1`（误用不存在的 38/400 文本标记）、`P_flip_invalid2`（读取 CSV 与 Add-Content 冲突）。最终改用帧文件存在性 `Test-Path`，离线 2 秒采集测试通过后不再读写冲突。

## 最终状态与未验边界

- P-flip 组后还原 `EXITCODE=1`；亚玻伦已清理，游戏保存退回标题并退出。
- `D:/A7/P_ctrl`、`P_flip`、`O_flip`、`O_ctrl` 均有 note；P 两端有原始帧、capture.csv、metrics、summary 与 6 张关键帧，O 两端只有未验说明，没有伪造帧或指标。
- **后续若继续，必须先补回原作 1.20.1 的 apollyon_ref/备份，并提供能被目标实际接受的伤害触发通道；否则四组 M1 对比与一致/退化结论继续保持未验。**




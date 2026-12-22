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




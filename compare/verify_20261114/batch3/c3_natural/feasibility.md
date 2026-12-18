C3 自然链路可行性核查（只读）
================================================================
日期：2026-11-14　存档：e2e_survival　实例：1.21.1-NeoForge_21.1.265
约束：不 /give、不 /setblock、不注入 NBT；仅 /locate、/data get 等只读命令；材料需真实采集/击杀/开箱/合成。
当前状态：上一轮 C3 已 /clear，玩家背包为空；难度 peaceful、doMobSpawning=false、时间为白天
（这三项是上一轮为防死亡设置的，本轮必须恢复，否则刷怪笼不工作、无法收集灵魂）。

----------------------------------------------------------------
一、材料树与自然来源（逐项）
----------------------------------------------------------------
A. 祭坛本体
   dark_altar_stone = 2 magic_emerald + 2 #goety:full_stone_craft（石头）+ 1 pedestal_stone
   pedestal_stone  = 2 #goety:slab_stone_craft（石台阶）+ 1 #goety:full_stone_craft
   → 石头/台阶：挖石头 + 工作台，无门槛。
   → magic_emerald：**只能经 Cursed Infuser 转化**（emerald → magic_emerald，60 tick）。
   → emerald 自然来源：山地绿宝石矿（需铁镐）；或村庄交易；或 Goety 结构箱
     （graveyard_loot / ruined_monastery_loot / sorcerous_keep_loot 等 13 张表含 minecraft:emerald）。
   → 共需 2 个 emerald（祭坛 2 magic_emerald）。

B. Cursed Infuser（诅咒注入器）——**核心门槛**
   配方：4 lapis + 1 coal_block + 2 stone_bricks + 1 cauldron（7 铁）。
   机制（手册 intro/cursed_infuser.json）：必须**放在刷怪笼正上方**，从刷怪笼吸取能量注入上方物品；
   不需要玩家灵魂、不需要笼子。
   → 需要“任意刷怪笼”。自然来源：
     - 原版地牢（monster_room）：世界生成的低层洞穴特征，**不是可 /locate 的结构**，
       只能靠探洞随机遇到（风险最高的一项）。
     - Goety 结构（可 /locate）：`goety:crypt`、`goety:graveyard`、`goety:ruined_monastery`、
       `goety:dark_manor`、`goety:sorcerous_keep`、`goety:spider_den` 等，内部按结构 NBT 布置刷怪笼
       （crypt/陵墓类通常有）；是否每座都有需实机确认。
   → 折中：不强求搬走刷怪笼（搬走需精准采集+钻石镐），
     直接在结构现场把注入器放上去完成 2 次 emerald 注入，再把注入器拆回。

C. 诅咒笼 cursed_cage
   cursed_bars = 6 cursed_ingot → 16 bars；cage = 8 bars（即 3 cursed_ingot）。
   cursed_ingot 配方（工作台）：1 iron + 1 gold + 2 #goety:cursed_ingot_craft
     （骨/火药/线/腐肉任二）+ 1 #goety:totems（图腾）
     产出 2 个/次 → 至少 2 次 = 4 个（消耗 4 个图腾）。
   → 铁、金：挖矿；骨/火药/线/腐肉：骷髅/苦力怕/蜘蛛/僵尸掉落（夜间或结构内）。
   → **4 个图腾**是本路线最贵的一项，见 D。

D. 图腾（#goety:totems = totem_of_roots 或 totem_of_souls）
   totem_of_roots（便宜）= 2 lapis + 4 stick + **1 ectoplasm**
   totem_of_souls（贵）= 3 magic_emerald + 6 gold + 2 lapis + 1 soul_lantern
     （soul_lantern → soul_torch → 灵魂沙/土，需下界；或结构箱直接开出 soul_torch）
   → 选 totem_of_roots，需要 ectoplasm。
   ectoplasm 自然来源（22 张表）：
     - 结构箱：crypt_loot / crypt_urn / graveyard_treasure / ruined_monastery_crypt /
       sorcerous_keep_loot / dark_manor_clutter / 以及**原版 simple_dungeon 箱注入**；
       crypt_loot 实测权重量级：5-10 次 roll，ectoplasm 权重 5/58 ≈ 8.6%/roll，
       单箱期望 0.4–0.9 个；同一 crypt 有多个箱/瓮。
     - 生物：wraith / border_wraith / muck_wraith / reaper 等 Goety 亡灵。
   → 图腾总需求：4（cursed_ingot）+ 1（empty_focus）+ 1（放入笼内） = **6 个**
     → 6 ectoplasm + 12 lapis + 24 stick。

E. empty_focus = 4 amethyst_shard + 1 #goety:totems → 4 个
   amethyst 自然来源：紫水晶洞（挖）或结构箱（crypt_loot 权重 3/58，1–9 个）。

F. 笼内图腾需带魂（soulCost 1）：把图腾带在身上击杀怪物收集灵魂即可（需恢复难度/刷怪）。

G. 仪式材料（4 个基座）
   minecart（5 铁）、oak_boat（5 木板）、leather（牛）、feather（鸡）。
H. 结构（必须手工合成/采集摆放）
   15 ladders（35 stick）、15 rails（6 铁 + 1 stick → 16 根）、1 carved_pumpkin（南瓜 + 剪刀 2 铁）。
   南瓜自然来源：平原/针叶林地面、村庄农田、林地府邸；本存档附近为平原/森林，需 /locate 村庄或实地找。

I. 工具与耗材（估算）
   铁 ≈ 25–30（镐 3、斧 3、锹 1、剑 2、剪刀 2、桶 3、炼药锅 7、矿车 5、铁轨 6、打火石 1）
   煤 ≈ 20+（coal_block + 火把 + 熔炼）、木 ≈ 2–3 组、石头 ≈ 1 组、金 2、青金石 16
   （4 注入器 + 12 图腾）。

----------------------------------------------------------------
二、是否可达（结论）
----------------------------------------------------------------
**没有必须末地/远古城市/下界的硬门槛**：
- 便宜的 totem_of_roots 完全绕开下界（soul_lantern 线路）；
- 全部材料都能在主世界通过挖矿/砍树/击杀/结构箱获得；
- 唯一不可 /locate 的是原版地牢，但有可 /locate 的 Goety 结构作为刷怪笼来源。

**主要风险（按严重度）**
R1 刷怪笼来源：若最近的可定位结构内没有刷怪笼，则退化为探洞找原版地牢（随机、可能很久）。
R2 ectoplasm ×6：依赖结构箱 RNG，预计需 2–5 座 crypt/墓地，往返与开箱耗时最长。
R3 emerald ×2：结构箱可能不够，需山地矿或村庄交易（额外远征）。
R4 南瓜与紫水晶：位置随机，可能各需一次远征。
R5 赶路方式：按约束只能步行/乘船（不许 /tp），单程 1000 格 ≈ 8–15 分钟；多结构往返会显著拉长。
R6 危险：需恢复 normal 难度与刷怪，洞穴/结构内战斗有死亡风险（上一轮已死 3 次）。

**预估**（自动化操作，含赶路）：顺利 2.5–4 小时；若 R1/R2 不顺，5 小时以上。

----------------------------------------------------------------
三、建议路线（最省时顺序）
----------------------------------------------------------------
P0 恢复环境（非给物）：/difficulty normal、/gamerule doMobSpawning true；保留白天开始。
P1 基础（~30–40 min）：砍树→木镐/石镐→挖石/煤/铁→熔炼；合成工作台、熔炉、炼药锅、剪刀、桶、
   矿车、铁轨、梯子、船；备份一套“注入器材料”（4 lapis+9 coal+2 石砖+炼药锅）。
P2 结构远征（~60–120 min）：/locate structure goety:crypt（备选 graveyard/ruined_monastery），
   步行前往；搜箱取 6 ectoplasm、4 amethyst、2 emerald、soul_torch/lapis 视情况；
   在结构内找刷怪笼，现场放 Infuser，注入 2 emerald → 2 magic_emerald，拆回 Infuser。
P3 补缺（~30–60 min）：按缺口定向找 emerald（山地/村庄）、南瓜（村庄农田）、lapis、金、皮革/羽毛。
P4 合成（~20 min）：6 totem_of_roots → 4 cursed_ingot（2 次）→ 8 cursed_bars → cage；
   dark_altar_stone；4 pedestal；1 empty_focus；15 ladders/15 rails/1 carved pumpkin。
P5 灵魂与仪式（~15 min）：带 totem 击杀若干怪收集 ≥1 魂 → 放入 cage；按上一轮坐标/新址搭祭坛，
   负向（缺 1 材料）+ 正向（Souls −1、产物 ×2）复验。
P6 收尾：拆除/记录、清场、退出、jar 复核、证据落盘、三份文档 C3 条目更新。

----------------------------------------------------------------
四、需要你确认的两点（执行口径）
----------------------------------------------------------------
Q1 赶路：严格按“只读命令”就只能步行（耗时按上文）。是否允许**仅往返已定位结构时用 /tp**
   （不用于取物/跳关），以显著压缩时间？如不允许，我按步行执行并在证据里记录里程。
Q2 若 P2 在最近 3 座可定位结构内都找不到刷怪笼：是否允许改为“探洞找原版地牢”继续（最慢），
   还是就地停下报「刷怪笼不可达」？

----------------------------------------------------------------
五、执行前已知的偏离/说明
----------------------------------------------------------------
- 必须恢复 difficulty=normal、doMobSpawning=true（上一轮为 peaceful/false），否则刷怪笼与灵魂收集不成立；
  这属于环境恢复，不涉及给物。
- 允许的只读命令：/locate、/data get、/execute if block/entity 判定、/tp 仅按 Q1 决定、截图。
- 不修改模组代码与数据；jar 跑前跑后各核一次（16,261,687 B / 9D038C43D2E3B3F253F3A55E5155C5CA6BCC2ACE）。
- 证据目录：_compare/verify_20261114/batch3/c3_natural/

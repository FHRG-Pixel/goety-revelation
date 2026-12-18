# 整体收尾清单（A/B/C 组 + shader 15 工单）

说明：面谈里"实机验证"指在客户端/服务端实际运行并观察到现象并留有日志或截图；"仅静态与编译验证"指代码/资源能编译、能加载、JSON 引用能闭合，但没有游戏内现象证据；"未验证"指完全没有运行时证据。

## 1. A 组核心机制

| 项 | 状态 | 证据等级 | 已知风险 / 遗留 |
|---|---|---|---|
| A1 Tetra 条件与贴图 | 已完成 | 实机验证（客户端装 Tetra 6.13.0-port + mutil，工作台内真实点选合成） | 15 个 Tetra 数据文件的 `forge:mod_loaded`→`neoforge:mod_loaded`、14 处 modid 修正、13 个原作资源（9 png + 4 mcmeta）均已迁入。客户端实测：`tetra:basic_workbench` 里把 `tetra:modular_sword` 放进工具槽 → 点 Blade → 选 **Short blade** 图纸 → 材料槽放 `goety:jade` → Craft，模块名变为 **Jade shortblade**（`sword/short_blade_material: short_blade/gr_jade`）；再点 Hilt → **Wrap hilt** → 放 `goety:gale_fabric` → Craft。成品 tooltip 出现协同数值：**Spell Cooldown Reduce +0.25 / Spell Power Multiplier +0.2 / Wind Power +1.5 / Attack Damage +10% / Speed +100%**，说明 `sword/gr_jade` 协同被识别。玉与风之织物图标、名称均正常，无紫黑缺失贴图，日志无我方材料相关的条件解析/资源缺失报错（唯一缺失模型是 Tetra 自带的 `tetra:item/shootable_dummy`）。`apocalyptium` 与 `goety_unholy_blood` 已按 port 体系降级闭环（详见下方两则补记）。证据截图见 `docs/a1-client-test/a1-01..09-*.png` |
| A2 自定义属性 | 已完成 | 实机验证（Magic Bolt 伤害 + 冷却附件 + 满减免行为） | 26 个属性（15 通用 + 11 学派强度）已注册并接入 `GoetyModAttributesMixin`。实测：Magic Bolt 打僵尸默认 **28.0**（重复 3 次一致），`spell_power=100` 时 **128.0**（正好 +100）；冷却读灵魂能量附件，`spell_cooldown=-5` 时 **`TotalTime:140`**（20×7），满减免 `spell_cooldown=2` 时**无冷却条目**；行为侧 705ms 两连点只生效 1 次（55 伤害）、1158ms 生效 2 次（110 伤害），满减免下 705ms 生效 2 次（111 伤害）。数值与冷却两项均已闭环。证据：实机 `/attribute` 与伤害/冷却读数（本次记录，未留存截图） |
| A3 标签 | 已完成 | 实机验证（5 个标签全部 A 级：标签判定 + 完整仪式 + 真实施法） | 5 个标签全部有消费方，无"无消费方"项：`goety_revelation:block/pickaxe_blocks`、`minecraft:needs_stone_tool`、`goety:shade_blocks` 为 A 级（实机挖掘/战利品链路命中）；`goety:shade_stone`（`GraveGolemMold.checkShadeStone/removeBlocks`）A 级：在 (40,-60,60) 搭满 2 层结构、21 个 shade 位全部用 `goety_revelation:runestone_engraved_table`，先用 `minecraft:dirt` 替换一个 shade 位作负控 → 右键 `goety:animation_core` 显示「无效的仪式!」且无实体、结构不变；恢复 runestone 后再右键 → 生成 `goety:grave_golem`，命令逐点校验 shade→空气、grave soil→`goety:dark_dirt`、soul sand→`minecraft:sand`、skull pile→空气、石砖保留；`goety:tunnel_blacklist`（`TunnelSpell.rightBlock/blockResult/createHole`）A 级：`goety:void_staff` + `goety:tunnel_focus` 对 x=399 石墙施放，x=399..404 变 `goety:hole`，x=405 的 runestone 整面未被挖穿并阻断推进，x=406 普通石保留。证据 `_a3_tagcheck3.png`、`_a3_spawn_check.png`、`_a3_loot_check.png`、`_a3_loot_counts2.png`、`_a3_golem_01_built_negctrl.png`、`_a3_golem_03_negctrl_click.png`、`_a3_golem_05_success_settled.png`、`_a3_golem_07_checks2.png`、`_a3_tunnel_08_cast3.png`、`_a3_tunnel_10_static.png`、`_a3_tunnel_11_shortcheck.png` |
| A4 仪式类型 | 已完成 | 实机验证（te_magic / simple / master_forge 三个自定义仪式均实际触发成功） | 三个自定义类型已注册，master_forge 结构门槛对齐为锻造台/铁砧/符文雕刻台/熔岩锅各 1。实机修复记录：te_magic 触发时因 `CraftItemRitualMixin` 中 `recipe.getId()` 恒为 null 抛 NPE，已修根因；simple 的产物落点偏移已修正；master_forge 一开始失败的原因是激活物拿错了，换成正确激活物后触发成功。证据：te_magic / simple / master_forge 三次实机触发记录（本节；未留存截图） |
| A5 酿酒与容量 | 已完成 | 实机验证（真实投料/酿造链路 + 容量第 6 级）；witherstormmod 配方：数据层闭环 + 缺 mod 启动验证 | 用两个 Mixin 扩展 Goety 3.2.1 硬编码容量；新版容量链只到第 5 级，原作第 7 级被适配到第 6 级，存在上限差异。真实投料链路已跑通：第 6 级容量判定原先误写成 `mode == IDLE`，导致状态被判 FAILED，改为 `BREWING` 后容量 **16→24** 正常；完整酿造可取出 **`goety:brew`**。witherstormmod 配方结论见下方「A5 结论」：**能绕开**——配方由 Goety 酿造大锅直接消费 `goety:brewing` 数据，与 Patchouli 书页无关；根级 `neoforge:conditions` 在解码前判定，不装 mod 时整条跳过且 `latest.log` 无解析错误。仅原作运行期注入的图鉴展示页未迁（展示层，不影响酿造） |
| A6 护甲逐件属性与套装加成 | 已完成（属性层，实机读数逐项对齐） | 实机验证（天启 / 幽魂暗法师 / 蜘蛛暗法师逐件 `/attribute` 读数） | 天启每件灵魂亲和/回流 +8.25%（四件 1.33）；幽魂暗法师每件 +0.35 法强、+0.15 倍率、+10% 吟唱、+10% 冷却（四件 1.4 / 1.6 / 1.55 / 1.4），蜘蛛暗法师四件 1.4 / 1.6 / 1.4 / 1.4、靴子步高 +1.0；套装修正为原作值（幽魂/幽魂暗法师 +3.5 攻击、两暗法师 +10% 攻击、幽魂暗法师额外 +15% 吟唱），旧“天启整套 +10% 攻击/法强”属移植自加已删。**遗留**：天启灵魂效率仅属性层，移植版无消费路径。实现见 [ArmorEvents.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/event/ArmorEvents.java#L459-L506)，详见差异报告第五节。证据 `_a3_armor_08_spectre_crop2.png`、`_a3_armor_09_spider_crop.png` |
| A7 单次耐久损耗上限 20 | 已完成 | 实机验证（三类护甲 + 普通护甲对照 + 裸装对照） | 按原作语义改为**护甲单次耐久损耗 ≤ 20、按件生效**：原作 `IDamageLimitItem#getUseDamageLimit` 由 EndingLibrary `ItemStackMixin` 在 `ItemStack#hurt` 头部 `@ModifyVariable(argsOnly=true)` 夹到 `min(limit, amount)`，语言键 `tooltip.endinglib.itemLimitDamage`“单次耐久损耗限制 %d”。1.21.1 用 [ItemStackHurtMixin.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/mixin/ItemStackHurtMixin.java) 在 4 参 `hurtAndBreak` 的 `index=1` 夹取，仅限 `APOCALYPTIUM`/`SPECTRE_DARKMAGE`/`SPIDER_DARKMAGE` 材质；旧玩家受击夹取已删除。实测（临时关 `soulRepair` 排除灵魂修复）：天启四件各 0→**20**、幽魂暗法师头盔与蜘蛛暗法师胸甲各 0→**20**；对照钻石胸甲 0→**250**（原值 1000/4）、裸装 Health 1024→24（正好 1000）。注意 `minecraft:generic` 带 `BYPASSES_ARMOR` 不触发耐久，验证需用 `mob_attack`。详见差异报告第五节第 2 小节。证据：三件护甲 durability 0→20 与钻石胸甲 0→250 对照读数（本次记录，未留存截图） |
| A8 怪异斧连锁伐木与 3 项独立行为 | 已完成 | 实机验证（Shift/非 Shift、16 格小树、64 格上限、非原木对照、交互距离、吸经验球） | 原作 `EerieAxeItem#mine` → `TreeKillerServerTask`（EndingLibrary `ServerTaskManager`）；1.21.1 改为自建分帧任务 [TreeKillerTask.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/server/TreeKillerTask.java) + [EerieAxeEvents.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/event/EerieAxeEvents.java)（`ServerTickEvent.Post`）。17 邻域（水平 8 + 上一层 9）BFS、32 阶段、每 2 tick 一批，与原作一致。**耐久已确认保持每格 1 点**（原作 `mineLog` 的 `hurtAndBreak(1)`，实测 16 格→`damage:16`、65 格→`damage:65`），不采纳清单原写“每 2 格 1 点”。**64 格硬上限为移植新增的防御性限制**（原作该项只用于特效计数），已知代价：超大丛林树/巨型蘑菇可能砍不完，剩余部分可再次 Shift 砍。实测：Shift 16 格小树清空（`/fill ... air replace` 返回 0）；7×7×7 立方共移除 65 格、剩余 278；非 Shift 只破单块；木板/石头不连带；斧挖石头 `damage` +2（普通 1 + 非斧自伤 1）；持斧 `block_interaction_range` 7.5、换非斧 4.5；9.5 格外经验球 3→13、对照 13→13。关键修复：覆盖 `mineBlock` 必须调 `super.mineBlock(...)`，否则 1.21.1 手动挖方块不掉耐久。+3 交互距离 / 非斧自伤 / 吸经验球判为独立 feature，未塞进连锁任务。详见差异报告第六节 |
| A9 Better Combat `weapon_attributes` | 已完成（含装 BC 实机验证） | 注册表核对 + 攻击判定对照 + 姿势截图 + 启动日志无告警 | 补入 `data/goety_revelation/weapon_attributes/spectre_whip.json`、`venomous_spider_whip.json`（均 `{"parent":"bettercombat:scythe"}`）、`valettein.json`（`{"parent":"bettercombat:sword"}`）。**装 BC 2.4.0 + Cloth Config 15.0.140（PlayerAnimator 2.0.4 复用）后实测**：启动 0 ERROR、无缺失依赖/解析错误/注册冲突；注册表 91 条中三件全部命中（whips → scythe / two_handed / range_bonus 0.5 / 150° 横扫，valettein → sword / 120°），且本模组只有这 3 条。判定对照（±65° 三只尸壳）：`spectre_whip` 三只全中、`valettein` 只中正面一只；第一人称姿势分别为双手镰刀与单手剑。非 Shift 与未装 BC 时无告警（两实例实测）。最终环境：BC **保留在 `1.21.1-NeoForge_21.1.265`**，`1.21.1-NeoForge-1.0` 未装；验证用 registry logging 已改回 `false`。详见差异报告第六节 |
| A10 蜘蛛护甲攀爬开关 | 已完成 | 实机验证（默认可爬 / 关闭后不可爬 / 再按恢复 / 未穿套装无副作用 / 重登与换维度后保持） | 原作 `IModeToggleItem#toggleMode`（`SpiderArmor#toggleMode` 切 capability `ARMOR_CLIMBING_MODE`，默认 true），快捷键 `ModKeyMappings.ACTIVE_ARMOR_SKILL` 默认 **GLFW 78 = N**，动作栏提示 `message.goety_revelation.armor.climbing_mode` + `true/false`。移植版：键位 `key.goetyrevelation.armor_skill`（默认 N，理由见下）、空 payload `toggle_spider_climb`、服务端 `SpiderClimbHandler` 写玩家持久数据 `SpiderClimbingEnabled`（缺省 true），关闭时立即移除 `goety:climbing`；`ArmorEvents` 只在**服务端**且开关开启时补效果。**只有穿齐 `SPIDER` 或 `SPIDER_DARKMAGE` 套装才响应，未穿时静默（不提示、不写状态）**。**2026-11-10 定稿：键位保持 N、未穿戴保持静默，两项均不再改动。**实测：开启贴墙按 W 从 y=-59 升至 -54.2；按 N 关闭后同样操作保持 -59；再按 N 恢复可爬；未穿齐套装按 N 状态不变且无动作栏提示；重登与下界往返后开关状态保持。修复的关键问题：`PlayerTickEvent` 两端都执行，客户端持久数据恒空 → 客户端自行补效果绕过开关，已改为仅服务端加效果。详见差异报告第七节 |

### A1 补记：apocalyptium `requiredTools.hammer_dig` 降级（2026-11-09）

- **原作数值是 9**。本次把 `data/tetra/materials/metal/goety_revelation_apocalyptium_ingot.json` 的 `requiredTools.hammer_dig` 改为**数字 6**，这是**为适配 port 做的降级**，不是原作数值。
- 为什么不能保留 9 或用命名 tier：
  - 该 port 的 tier 由 Java 注册表提供 7 个（`minecraft:wood/stone/iron/diamond/gold/netherite` + `tetra:maxed_forge_hammer`）；`data/tetra/tiers/*.json` 只是名字白名单，且 `DataManager` 构造 `DataStore(..., "tetra", "tiers", ...)` 把命名空间硬编码为 `tetra`，`mutil` 的 `DataStore.prepare` 又用 `namespace.equals` 过滤 → **我方命名空间下的 tier 文件根本不会加载**，所以"新增一条 apocalyptium 专属 tier"或"自定义 tier 文件"这两条路在本 port 都不成立。
  - 按命名 tier 改（`"tetra:maxed_forge_hammer"`）实测解析为 **7**，而本 port 纯原版材料可达的最高锤等级是 **6**（双铁锤头双锤）。7 不可达 → 需求图标红色、Craft 灰（证据 `a1-apoc-01-string-maxed-forge-hammer-req7-red.png`）。
  - 也试过 `"minecraft:netherite"`（字符串风格），GUI 需求位显示为未解析的 **"?"**，Craft 不可用，故放弃。
  - 结论：本 port 没有"等级 6"的命名 tier，只能用数字 6 表达"可达上限"。
- **实机验证（真实 Craft，不是只出现在列表）**：干净双铁锤头双锤（hammer_dig=6）→ 工作台显示需求 **6 绿色**、Craft 可点（`a1-apoc-02-numeric6-green-craft-enabled.png`）→ 点击 Craft 后手柄变为 **apocalyptium handle**、耐久 400/483（`a1-apoc-03-crafted-apocalyptium-handle.png`）。方块 NBT 证据：`"double/basic_handle_material": "basic_handle/goety_revelation_apocalyptium_ingot"`，`minecraft:max_damage: 483`。
- **风格**：项目内其它材料的 `requiredTools` 普遍用字符串命名 tier（如 `gr_pale_steel_ingot` 的 `"minecraft:gold"`），但该 port 的可达上限 6 没有对应命名 tier，只能退回数字；此处是 port 适配差异，不是风格失误。
- **对其它材料的影响**：本次只改这一个 JSON，tier 表与其它材料数据未动；实机同一次会话内 7→红 / 6→绿的判定切换正常，需求判定逻辑本身未受影响。
- **同类遗留（已闭环）**：`data/tetra/materials/fuller/goety_unholy_blood.json` 原作同为超限数值（`hammer_dig: 8`），已按同一思路降级为 6 并实机 Craft 成功，见下方「A1 补记 2」。
- 另注：`basic_hammer` 的锤头白名单不含 apocalyptium 所需的开槽方式，本次验证用的载体是手柄（`double/basic_handle`）；锤头模块的多方块模块 key 需带槽位后缀（`double/basic_hammer_left/_right`），`double/basic_hammer` 在 `/tetra module` 里会静默失败。

### A1 补记 2：goety_unholy_blood `requiredTools.hammer_dig` 降级（2026-11-09）

- **原作数值是 8**。本次把 `data/tetra/materials/fuller/goety_unholy_blood.json` 的 `requiredTools.hammer_dig` 改为**数字 6**（`src/main/resources` 源文件与 `build/resources` 镜像同步修改），这是**为适配 port 做的降级**，不是原作数值。
- **为什么落到 6**：与本项目已确认的结论一致 —— 该 port 里纯原版材料能做出的最高锤是 **6**（双铁锤头双锤）；命名 tier 里没有对应 6 的项，字符串 `tetra:maxed_forge_hammer` 解析为 7 不可达，`minecraft:netherite` 在 GUI 需求位显示未解析的 "?"。因此按实际可达上限取数字 6，不照抄原作的 8。
- **实机验证（真实 Craft，不是只出现在列表）**：工作台工具槽放 `tetra:modular_sword`（Iron blade + Wooden hilt），Fuller → **Reinforce fuller** → 材料槽放入 16×`goety:unholy_blood`（工作台 `inv.Items` 槽 1）。面板显示需求 **6 绿色**、Craft 可点（`a1-unholy-01-req6-green-material-in-slot.png`、局部放大 `a1-unholy-02-req6-green-crop.png`），真实点击 Craft 后合成完成（`a1-unholy-03-crafted-module-nbt.png`）。
- **方块 NBT 证据**（`/data get block 100 -60 102 inv.Items`）：剑上出现 `"sword/unholy_blood_fuller": "sword/unholy_blood_fuller"` 与 `"sword/unholy_blood_fuller_material": "goety/goety_unholy_blood"`，`minecraft:max_damage` 由 **231 → 910**（+679，与模块 variant 的 `durability: 679` 吻合，说明 variant 被正确解析并生效）；材料槽 1 的 16 个血瓶被消耗，槽 2/3 的 16 个未动。
- **为什么面板上的 6 一定来自材料文件**：`schematics/sword/reinforced_fuller.json` 中该 outcome 自带的 `requiredTools.hammer_dig` 是 `0`，面板显示的 6 只能由材料提供；改动前该材料为 8，本 port 无法满足。
- **回归（其它材料的需求判定未受影响）**：全材料树中 `hammer_dig` 为数字的仍只有 `apocalyptium`（6）与本文件（6），其余材料保持 `minecraft:wood/stone/gold` 等字符串 tier 未动（本次仅改这一个 JSON）；客户端启动日志 `Loaded 109 materials`，无数据加载/解析报错；同一图纸仍显示 **"2 sources"**，通用 outcome（wood/metal/bone/forged_beam）未被影响。
- 另注：`modules/sword/unholy_blood_fuller.json` 的 variant key 写作 `goety/unholy_blood`，与图纸写入的 `goety/goety_unholy_blood` 字面不同，但实测耐久增益正确应用（+679），属既有命名差异，不影响本次判定，本轮未改动。

### A5 结论：witherstormmod 酿造配方 —— 能绕开（2026-11-09）

- **结论**：能绕开。配方本体是一条 `goety:brewing` 数据（`data/goety_revelation/recipe/brewing/wither_sickness.json`），由 Goety 的酿造大锅直接消费，**不经过 Patchouli**：
  - `BrewCauldronBlockEntity#insertItem` 用 `RecipeManager` 以 `recipe.input.test(stack)` 匹配原料，取 `capacityExtra`/`soulCost`；
  - `BrewCauldronBlockEntity#getBrew` 在完成时把 `recipe.output`（`witherstormmod:wither_sickness`）作为 `MobEffectInstance`、`recipe.duration` 作为时长写入成品；
  - 两处都不查图鉴页面。
- **条件安全**：NeoForge 1.21.1 的 `RecipeManager` 使用 `Recipe.CONDITIONAL_CODEC` + `ConditionalOps`，根级 `neoforge:conditions` 在解码前判定；不装 witherstormmod 时整条配方被跳过，不会因 `witherstormmod:tainted_dust` 不存在而报错。当前 `1.21.1-NeoForge_21.1.265` 实例未装该 mod，`latest.log` 无 `wither_sickness`/`tainted_dust` 相关解析错误（已实测"不装不报错"）。
- **语义等价**：字段与原作 `data/goety_revelation/goety_brew/brew/gr_brew_plugin_cracker_wither_strom.json` 一致（`tainted_dust` / `wither_sickness` / `soulCost` 10 / `capacityExtra` 10 / `duration` 12000）。
- **未迁部分（展示层）**：原作在运行期把该 catalyst 注入 Goety 图鉴 `brewing/catalysts.json` 的催化剂页；本 port 的该页为静态副本，未包含 witherstorm 条目。补它需要 Patchouli 运行期注入 + `BrewEffects` 注册，且必须在 witherstormmod 的 MobEffect 存在时执行；不影响酿造功能。
- **实机验证所需条件**：`witherstormmod` 的 1.21.1 NeoForge 构建（需注册 `witherstormmod:tainted_dust` 物品与 `witherstormmod:wither_sickness` MobEffect）。公开渠道目前不存在：Cracker's Wither Storm Mod 最新 `witherstormmod-1.20.1-4.2.1-all.jar` 仅 1.20.1 Forge（2024-08），需社区移植或自行移植后才能跑"装 mod"分支。

### A10 补记：蜘蛛护甲攀爬开关（2026-11-09）

- **原作口径**：`SpiderArmor#toggleMode` 切换 capability `ARMOR_CLIMBING_MODE`（默认 true）；`ModKeyMappings.ACTIVE_ARMOR_SKILL` 默认 **GLFW 78（N）**，在按键释放时扫描背包任意 `IModeToggleItem` 并发送 `C2SItemToggleModePacket`；服务端按注册 id 取物品调用 `toggleMode`，**不检查是否穿戴**。攀爬判定为 `ForgeHooksMixin#isLivingOnLadder`：`horizontalCollision && armorClimbing` 即视为梯子。
- **移植实现**：
  - 键位 `key.goetyrevelation.armor_skill`，默认 **N**。选择理由：原作默认值就是 GLFW 78 = N，1.21.1 原版与现有模组未占用（时间停止已用 V，避免冲突），保留原作手感最好。
  - 网络：空 payload `goetyrevelation:toggle_spider_climb`（`StreamCodec.unit` + `playToServer`），客户端 `ClientTickEvent.Post` 里 `consumeClick` 后 `sendToServer`。
  - 服务端处理 [SpiderClimbHandler.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/server/SpiderClimbHandler.java)：状态写入玩家持久数据 `SpiderClimbingEnabled`（缺省 true，随玩家 NBT 保存，重登/换维度保持）；关闭时立即 `removeEffect(GoetyEffects.CLIMBING)`；动作栏提示沿用原作键 `message.goety_revelation.armor.climbing_mode` + `true/false`。
  - 生效门控 [ArmorEvents.java](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/event/ArmorEvents.java)：仅当穿齐 `SPIDER` 或 `SPIDER_DARKMAGE` 套装、且开关开启时补 `goety:climbing`（40 tick）。
- **未穿戴时行为（2026-11-10 定稿）**：**静默** —— 不提示、不写状态、不产生任何副作用；理由是原作按键对所有 `IModeToggleItem` 生效、本身不提示“没穿套装”，静默更接近原作且不刷屏。
- **关键修复**：`PlayerTickEvent` 客户端与服务端都会触发，而玩家持久数据不同步到客户端（客户端读不到 `SpiderClimbingEnabled`，`isEnabled` 恒为 true）→ 客户端每个 tick 自己补攀爬效果，导致服务端关闭后仍能爬。已改为只在 `!player.level().isClientSide()` 时补效果。
- **其它玩家可见性**：攀爬由服务端效果驱动移动，位置照常同步给其他客户端；无需额外同步。
- **实机验证**（`1.21.1-NeoForge_21.1.265`，quicktest，石墙 + F3 坐标）：默认开启贴墙按 W：y **-59 → -54.2**；按 N 关闭后再按 W：y 保持 **-59**（完全不能爬，不是减弱）；再按 N：动作栏「蜘蛛攀爬模式：开启」，恢复可爬；未穿齐套装按 N：状态与提示均无变化；重登与下界往返后开关状态保持。证据截图 `_fix_01_off_noclimb.png`、`_fix_03_on_climb.png`、`_fix_06_msg_on.png`、`_fix_04_noset_silent.png`。
- **最终结论（2026-11-10 拍板）**：默认键位 **N**（沿用原作 GLFW 78）；未穿戴时**保持静默**。两项均按当前实现保留，不再改动。
- **备份**：`_compare/spider-climb-toggle-backup/`（`ArmorEvents.java`、`ModNetwork.java`、`en_us.json`、`zh_cn.json`、三份文档旧版、`orig-no_seal.json`、旧 jar）。

## 2. B 组数据

| 项 | 状态 | 证据等级 | 已知风险 / 遗留 |
|---|---|---|---|
| B2 指南书页面 | 已完成 | 实机验证（客户端 + Patchouli 翻到反制催化剂页） | 空白根因：图鉴用效果的描述 id `effect.goety_revelation.counterspell` 去查 `BrewEffects` 表，而该表只注册了 Goety 自带药水效果，查不到返回 null，`BrewingCatalystProcessor` 的所有变量变成 empty，整页空白。修复：在 `BrewEffectsMixin` 中按同一描述 id 补注册 `PotionBrewEffect`（50/4/900）与催化剂映射。实测页面显示 **Capacity Extra: 4 / Soul Cost: 50 / Duration: 00:45** 及描述文字。证据 `_shot_c3_book_crafts.png`、`_shot_c3_book_crafts2..5.png`、`_shot_book_c1.png` |
| B3 JEI / Jade | 已完成 | 实机验证（JEI + Jade） | JEI 插件曾放入 `run/mods` 实测：可加载、隐藏仪式产物生效、戴终末之环可逆解除，测试 jar 和存档已清理，复测需重装。Jade 实机 tooltip：符文反应堆显示"拥有者: Dev / 当前核心: 神秘核心（不可用）/ 结构完整度: 2 / 4"；插符石（core=1）显示"当前核心: 活力核心"，core=0 时无核心行。证据：Jade 15.10.6 插件加载日志（`1.21.1-NeoForge-1.0/logs/latest.log`）+ 当时实机读数；该次截图未留存（JEI 测试 jar 与存档已清理） |
| B4 可选依赖 | 已完成 | 实机验证（缺 curios 时启动） | curios 已从 `optional` 改为 **`required`**（Goety 硬依赖它，我们也直接调用 curios API）；tetra/jei 仍为 optional。缺 curios 启动时得到明确的依赖报错：`Missing or unsupported mandatory dependencies: Mod ID: 'curios' ...` 与 `Mod goetyrevelation requires curios 9.0.0 or above`，FML 报告为 `<No associated exception found>`，日志无 `NoClassDefFoundError`，不是启动崩溃。证据：缺 curios 启动日志中的 `Missing or unsupported mandatory dependencies` 报错（不含 `NoClassDefFoundError`） |
| B5 `l2hostility:no_seal` 标签 | 已完成 | 静态核对 + 两实例启动日志（均未装 L2Hostility，无告警） | 补 `data/l2hostility/tags/item/no_seal.json`（1.21.1 单数 `tags/item`），内容与原作一致：`{"replace": false, "values": ["goety_revelation:bow_of_revelation"]}`。原作仅此 1 个条目，移植版物品存在，**无需跳过/替换/保留**。`1.21.1-NeoForge_21.1.265` 与 `1.21.1-NeoForge-1.0` 启动日志均无 `no_seal` / `l2hostility` 相关告警；jar 内已确认存在该文件。详见差异报告第八节 |

## 3. C 组资源与视觉

| 项 | 状态 | 证据等级 | 已知风险 / 遗留 |
|---|---|---|---|
| C3 图标 | 已完成 | 实机验证（静态清单 + 客户端逐项核对） | 实际注册物品 **83**（82 个 `goety_revelation` + 1 个 `goetyrevelation:apocalypse_crystal`，非此前审计口径的 52）；82 个 `goety_revelation` 物品模型全部找到、0 缺失（4 个 NOTE_ENTITY）；Patchouli 32 条目 + 6 分类图标全部有图标（0 缺失）；客户端 4 个箱子共 83 件逐项查看图标正常、无紫黑。证据 `_c3_static.txt`、`_c3_icons.txt`、`_c3_chest1b..4b.png`、`_c3_book_root.png`、`_shot_rev_crafts_p2.png` |
| C4 下界血雨（Scarlet Rain） | 已完成 | 实机验证（进入/离开下界血雨区域） | 已移植并实机验证：血雨随时间**渐入、渐出**，**主世界不受影响**。存在一处主动偏差：光照强度乘 **1.5**，与原作不完全一致，属有意调整 |
| C5 效果图标 | 已完成 | 实机验证（HUD 效果栏逐项核对） | `mob_effect/counterspell.png`、`quietus.png` 已就位；实机施加两种效果后 HUD 效果栏图标正常显示（红色寂灭星形、紫色反制月牙），无紫黑/错位。证据 `_c5_effects.png`、`_c5_effects_zoom.png` |
| C6 唱片 | 已完成 | 实机验证（4 张唱片实际放入唱片机播放） | 4 张唱片物品 + 4 个 `jukebox_song` 注册 + ogg + `textures/item/disc/*` 齐全；实机逐张播放，曲目名与字幕正确显示（如「正在播放：pikaMing - 百秒宇散吟」），音符粒子正常。证据 `_c6_d1_play.png`、`_c6_d2_play.png`、`_c6_d3_play.png`、`_c6_d4_play.png`、`_c6_d1_toast.png` |
| C7 装备外观转化（转化态盔甲贴图） | 已完成 | 实机验证（第三人称穿戴，普通/转化各一件，正反两形态） | 原「1.21.1 无按物品栈切换盔甲层贴图的公开接口」结论**不成立**：`HumanoidArmorLayer#renderArmorPiece` 以 `entity.getItemBySlot(slot)` 持有物品栈，并调用 `ClientHooks.getArmorTexture(entity, itemstack, layer, inner, slot)`，再转到 `IItemExtension#getArmorTexture(ItemStack, Entity, EquipmentSlot, ArmorMaterial.Layer, boolean)`；已在 `ApocalyptiumArmorItem` 覆写该钩子，按 `goety_revelation:transformed` 在 `textures/models/armor/apocalyptium_custom.png` 与 `textures/models/armor/transform/apocalyptium_custom.png` 之间切换（与原作 `ApocalyptiumArmor#getArmorTexture` 一致，四部位共用同图集）。回归 `spectre`、`spider` 与天启普通态无异常。证据见 C8 行 |
| C8 天启护甲自定义 3D 几何 | 已完成 | 实机验证（四部位单独 + 全套；普通/转化正反两形态 + 披风；回归无甲/幽灵/蜘蛛） | 原作几何在前置 **RevelationFix**（`com.mega.revelationfix.client.model.armor`），不是 GeckoLib：`ApocalyptiumArmorModel extends HumanoidModel`，仅创建空骨部作姿势锚点，重写 `renderToBuffer` 按槽位输出预烘焙 `ArmorMesh`（每顶点 `pos/uv/normal`，位置单位 1/16，共 HEAD 2 / CHEST 9 / LEGS 4 / FEET 2 个网格）；胸甲另带 15×5 布料披风（`ApocalyptiumCapeState` + `ApocalyptiumCapeRenderer`）。挂载链为 `Item#initializeClient` → `IClientItemExtensions#getHumanoidArmorModel`，NeoForge 21.1.265 仍保留该钩子以及 `ClientHooks.copyModelProperties`。已移植到 `com.goetyrevelation.client.model.armor`，几何数据逐项沿用原作；EpicFight 专用动态碰撞分支于 2026-11-09 以**可选兼容**补回（见 C9 行），未装 EpicFight 时仍走原版静态胸甲碰撞路径，不影响正常渲染。证据 `_a4_3d_02_normal_back.png`、`_a4_3d_03_normal_front.png`、`_a4_3d_04_transform_front.png`、`_a4_3d_05_transform_back.png`、`_a4_3d_06_boots_only.png`、`_a4_3d_07_legs_only.png`、`_a4_3d_08_chest_only.png`、`_a4_3d_09_helmet_only.png`、`_a4_3d_10_no_armor.png`、`_a4_3d_11_spectre.png`、`_a4_3d_12_spider.png` |
| C9 EpicFight 可选动态碰撞兼容 | 已完成 | 实机验证（装 EpicFight `21.17.3.1-mc1.21.1-neoforge` 复验护甲/披风/转化态/行走；移除后回归静态路径） | 原作入口 `EpicFightArmorCompat#register()`：`ModList.isLoaded("epicfight")` 时 `HumanoidModelBaker.registerNewTransformer(new ApocalyptiumArmorTransformer())` + `EVENT_BUS.addListener(LOWEST, ::tickCape)`。`tickCape` 依赖 `EpicFightCapabilities#getEntityPatch`、`LivingEntityPatch#getArmature/getClientAnimator/getYRot/isFirstPerson`、`HumanoidArmature#getPoseAsTransformMatrix`、`Joint#getId/getToOrigin`、`EpicFightCapeCollisionGeometry#chestSkinning/transform`、`OpenMatrix4f`；`renderCape` 依赖 `WearableItemLayer#getCachedModel`、`armature.chest`、`MathUtils.mulStack`、`SkinnedMesh#hasPart/getPart`；`ArmorCapeCollision` 为纯 Java 几何、不依赖 EpicFight/EndingLibrary。移植版位于 `com.goetyrevelation.client.compat.epicfight` + `com.goetyrevelation.mixin.epicfight.WearableItemLayerMixin`（`@Pseudo`），`GoetyRevelationMixinPlugin` 在未装 mod 时跳过该 Mixin；EpicFight 仅 `compileOnly`（`libs/epicfight-21.17.3.1-mc1.21.1-neoforge.jar`），不引入运行时必需依赖。1.21.1 两处适配：`ModelPart.Cube#polygons` 私有 / `Polygon` 包私有 → 统一走 `ApocalyptiumArmorMeshBaker` 自定义烘焙；`LivingTickEvent` → `EntityTickEvent.Post`。实机日志确认 `EpicFight cape render path active` 与 `EpicFight dynamic cape collision tick active`（诊断日志已在最终包移除）。EndingLibrary 1.21.1 无版本，但本分支不调用其 API，见《启示录数据差异报告》限制条款。证据 `_a5_ef_02_back.png`、`_a5_ef_03_front.png`、`_a5_ef_05_back_equipped.png`、`_a5_ef_06_walk.png`、`_a5_ef_07_transform_back.png`、`_a5_noef_01_back.png` |

## 4. shader 15 张工单（压缩）

| 工单 | 内容 | 状态 | 证据 |
|---|---|---|---|
| S0 | CoreShaders 注册表 + 全局开关 + 失败回退 | 已完成 | 实机验证（默认启动 7 个 shader 注册成功、uniform 校验通过；`-Dgoetyrevelation.shaders=false` 启动后日志无任何 `Registered core shader` 且 Boss 正常渲染；`-Dgoetyrevelation.posteffects=false` 启动后无任何 `Created post effect` 且画面正常） |
| C1 | quietus_beam 寂灭光束 | 已完成 | 实机验证（近纯黑柱 + 红边红环 + SMOKE 粒子，截图 `c1_final_beam2.png`） |
| C2 | hermit_ice_beam 冰霜光束 | 已完成 | 实机验证（50 格远看/抬头/同屏多光束） |
| C3 | hermit_ice_beam_warning 预警柱 | 已完成 | 实机验证（过渡帧渐变、不同高度/朝向贴地） |
| C4 | rendertype_light_beacon_beam 冈格尼尔拖尾 | 已完成 | 实机验证（顶点格式修正后金色渐变拖尾可见） |
| C5 | bossbar_hit 血条撕裂 | 已完成 | 实机验证（快/慢连击、半血/残血、双 Boss 同屏，无粘连/溢出/串色） |
| C6 | dissolve_2d 亚波伦二阶段血条 | 已完成 | 实机验证（升级瞬间颗粒侵蚀后恢复） |
| C7 | dissolve_text Boss 名称溶解 | 已完成 | 实机验证（仅 Boss 名称走专用绘制，未全局替换 Font） |
| F1 | PostEffect 框架（挂载/开关/生命周期） | 已完成 | 间接实机验证（由 P1/P2/G1/G2/G3 运行路径反证） |
| F2 | 多 pass / program 复用框架 | 已完成 | 实机验证（自定义 program 解析并按序执行） |
| P1 | overwhelming 全屏去饱和 | 已完成 | 实机验证（临时调试变量确认，调试代码已删） |
| P2 | gray 世界去饱和 | 已完成 | 实机验证（世界层生效、GUI 不受影响；2026-11-09 预热后首帧即时生效，提示文字移至快捷栏上方，证据 `docs/p2-timestop/`） |
| G1 | aberration 末地仪式门控 | 已完成 | 实机验证（含登出→重进→再次触发分支） |
| G2 | movie 后处理（冰霜球/黑边/Blur） | 已完成 | 实机验证（冰霜球可见、黑边存在、Blur 非零） |
| G3 | barrel_distortion 状态重置 | 已完成 | 实机验证（死亡分支日志 `Barrel distortion reset (was at tick 9)`） |

## 5. 兼容与环境验证（已通过）

| 项 | 状态 | 证据等级 | 结论 |
|---|---|---|---|
| Iris 兼容 | 已通过 | 实机验证 | 加载 `ComplementaryUnbound_r5.9.3` 光影包，日志确认 `Using shaderpack:`；白天光影（水面反射、光照）正常，自定义 Boss 与血条渲染正常，我方 7 个 core shader 全部注册成功；仅有 Complementary 自身的可选 uniform 告警 |
| 多人环境 | 已通过 | 实机验证 | dedicated server 启动完成（`Done (1.058s)!`）并监听 `*:25565`；Dev 与 Dev2 两个客户端均 `logged in`，跨客户端聊天与死亡消息同步正常，双方画面无异常 |

## 6. 遗留偏差两条与明确不做五项

**遗留偏差（已确认、未修）**
1. G3 触发源为移植替代实现（单 tick 位移 > 4 + 持有终末之环），不是原作 `TeleportCameraTask`。
2. C2/C3 使用自写 `hermit_ice_beam(_warning)` 而非原作 shader；C1 的 vsh 额外传 `BeamMat` uniform（1.21.1 管线差异，视觉等价）。

**明确不做（五项）**
1. hologram
2. odamane
3. frozen
4. te_color_convolve
5. the_end

资源核查已做：工程内没有这五项的 shader/program 文件。`odamane_halo.png`、`halo_of_the_end.*` 是终末之环物品本体资源，`the_end_ritual.json` 是仪式配方数据，均不是被排除的 shader 资源误入。

## 7. 原剩余项闭环（2026-11-10 已全部完成）

1. **A5 witherstormmod 配方** —— **结论：能绕开（2026-11-09）**。配方由 Goety 酿造大锅直接消费，与 Patchouli 书页无关；`neoforge:conditions` 在解码前判定，装/不装均不报错（不装已实测）。**Patchouli 催化剂展示页已于 2026-11-12 实现运行期注入**（`BookContentResourceListenerLoaderMixin` + `BrewPatchouliPages`；Patchouli 未装跳过 Mixin），`wither_sickness` 页按注册表探测条件支持。端到端实机验证仍无法进行：需 1.21.1 NeoForge 的 `witherstormmod`（注册 `tainted_dust` + `wither_sickness`），公开渠道目前不存在；无上游时的零注入已实机复核（118 页、无空白页）。详见第 1 节「A5 结论」。
2. **P1 真实长按拉弓** —— **已完成（2026-11-09 实机验证）**：手持 `goety_revelation:puzzle_item` 按住右键 4.5 秒，`overwhelming` 后处理随拉弓时间渐入（1s 轻微、4.5s 明显去饱和），松开后约 95 tick 渐出；证据 `docs/p1-puzzle-draw/p1-hold-1s.png`、`p1-hold-4_5s.png`、`p1-after-release.png`。顺带修复天启长弓拉弓帧选择：`BowOfRevelationItemRenderer.heldModel` 由对象身份比较改为 `ItemStack.isSameItemSameComponents`，避免渲染管线传入副本时始终停留在 `HELD_MODEL`。
3. **P2 懒创建延迟与时停提示文字重叠** —— **已完成（2026-11-09 实机验证）**：进入世界时日志立即出现 `Created post effect goety_revelation:shaders/post/gray.json`（14:56:33.488，早于首次触发），按 V 触发时不再现场编译；触发后首个截图帧（约 0.1 秒）即出现「时间停止」文字与轻微去饱和，0.3 秒可见渐入，1.5 秒明显模糊/灰化；召唤冰隐士后顶部自定义血条与底部提示文字无重叠。证据 `docs/p2-timestop/v-f0.png`、`v-f03.png`、`v-f15.png`、`boss-with-timestop.png`。
4. **黑暗锭锻造锤 7 次强化** —— **已完成（2026-11-09 实机验证）**：`tetra:modular_double` 加装左右 `basic_hammer` 后，副手按「青金石→绿宝石→钻石→紫水晶→下界之星→寂静之星→暗金属块」顺序各右键一次，方块实体 `goetyRevelationDarkIngotImproved` 依次递增至 7，并弹出进度「神乎其技」；完成态再次右键不再破坏底座。patch 要点：Tetra 6.x 锤头动作为 `hammer_dig`（非 `hammer`），且 1.21.1 右键须经 `PlayerInteractEvent.RightClickBlock` 拦截（方块自身 `use` 不再覆盖该路径）。证据 `docs/hammer/7-steps-b.png`、`advancement-toast.png`、`dark-ingot-stable.png`。

## 8. 已知差异与不迁移项（9 条，其中第 7 条已于 2026-11-10 闭环）

以下 9 条为**有意保留**的已知差异，均不再作为待办。完整的四段式说明（原作行为 / 当前状态 / 为什么不 1:1 迁移 / 玩家可见影响）见《启示录数据差异报告》第九节。**Tetra 已于 2026-11-10 改判为「已接入」，不再计入本条清单**，见本节表后说明。

| # | 条目 | 结论 | 玩家可见影响 |
|---|---|---|---|
| 1 | `c:` 标签别名 | `forge:` → `c:` 官方替代，配方等价；2026-11-10 共补 4 个落点：`c:tools/{bow,melee_weapon,tridents,scythes}`。实测一（长弓+伐莱汀+冈格尼尔）：`#c:tools/bow`=1、`#c:tools/melee_weapon`=2、`#c:tools`=3；实测二（冈格尼尔+两条鞭）：`#c:tools/tridents`=2、`#c:tools/scythes`=2、`#c:tools`=1 | 无 |
| 2 | `minecraft:tools` | 1.21.1 原版已删除该标签（工具判定改走 `DataComponents.TOOL`），无消费方，不迁移 | 无 |
| 3 | 物品不可摧毁（`IInvulnerableItem`） | 属 EndingLibrary，未实现通用保护 | 伊甸/神锻卷轴掉虚空或被清除时可能丢失 |
| 4 | 末影守卫剑客户端朝向 | `separate_transforms` 不可用，自建渲染器 | 展示框/掉落物朝向与缩放略有差异 |
| 5 | 提示框样式 | 自定义稀有度未迁，使用原版 `Rarity` | 物品名颜色不同 |
| 6 | 龙光渲染 | `EdenScrollGlowDecorator` 近似，仅 GUI | 手持/掉落物无世界空间龙光 |
| 7 | `ending_library:invulnerable_item` | **已实现（2026-11-10）**：自建同内容标签 `goety_revelation:invulnerable_item`（8 件，取自原作 `data/ending_library/tags/items/invulnerable_item.json`）+ `ItemEntityInvulnerableMixin`：`tick` 的 `TAIL` 把 `lifespan` 置 `Integer.MAX_VALUE`（阻止 5 分钟 age 销毁），`hurt` 的 `HEAD` 在 `IS_FIRE` 时返回 false（取消火焰伤害）。未用事件：`ItemEntity` 的 age 销毁与 `hurt` 都没有可取消事件（`ItemExpireEvent` 只能加 `lifespan` 增量），Mixin 与原作注入点相同 | 与原作一致：8 件掉落物不再被火焰/岩浆烧毁、不再 5 分钟后消失。**不免疫**：虚空（`onBelowWorld`）、爆炸（`IS_EXPLOSION`）、`/kill`（非 fire）。实机：`#goety_revelation:invulnerable_item`=8；岩浆中 2 件存活、钻石被烧毁；`Age` 5995→1 分钟后 6880 仍存活且 `Lifespan`=2147483647（加速验证）；`/kill` 可销毁 |
| 8 | `forge:tools/whips` \| `scythe` \| `tridents` | **scythe、tridents 已于 2026-11-10 补回**：`c:tools/scythes`（→`#goety_revelation:tools/whips`）、`c:tools/tridents`（→`#goety_revelation:tools/tridents`），均在 Goety 3.2.1 中有定义；实机 `/clear` 计数各得 **2 / 2**。`whips` 不补（NeoForge、Goety、两实例全 mod 均无 `c:tools/whip(s)`），鞭的功能识别由 Better Combat `weapon_attributes` 承担 | 无行为变化（落点无读取方，属声明层对齐）；此前「`c:` 无对应子标签」**是错的**，只查了单数名，1.21 `c:` 用复数 |
| 9 | witherstormmod | 1.21.1 无公开版本（最后核实 2026-11-10，Modrinth 仅到 1.20.1/1.19.x/1.18.2/1.16.5；CurseForge 最新 `witherstormmod-1.20.1-4.2.1-all.jar`，2024-08-11）。配方改为 `goety:brewing` 数据，图鉴页未迁 | 酿造可用，图鉴无该条目 |

**Tetra：已接入（2026-11-10 由「不迁移」改判，不计入上表）**：第三方 `tetra-1.21.1-6.13.0-port.1` + `mutil-1.21.1-7.0.0-pre.0` 完整可用——jar 内 1090 个 `data/tetra/*`（26 个 recipe），启动与 `/reload` 均输出 `Loaded 126 materials / 162 improvements / 348 schematics`；6 个配方 + 2 个进度 + 76 个本模组 Tetra 数据 + 黑暗锭锻造锤 7 步强化链均已接入并实机通过，唯一偏差 `hammer_dig` 9/8→6（该 port 的 tier 上限）。形态为「装了即生效、不装无影响」：`1.21.1-NeoForge_21.1.265` 装有，`1.21.1-NeoForge-1.0` 未装（全部挂 `neoforge:mod_loaded: tetra`，Mixin 由插件跳过）。**2026-11-12 补完展示层**：5 个效果的客户端统计条 / tooltip 由 `TetraClientEffects` 在客户端首个字体就绪的 tick 注册，仅在装 Tetra 的客户端加载。残留风险：属第三方 port 而非官方版，上游发正式版或改 API 时兼容层与 6 的映射可能失效。详见《启示录数据差异报告》9.1。

**第三方消费面复核（2026-11-10）**：对 16 条「保持不补」项按**消费面**重扫——两实例共 52 个 mod jar，扣除本模组 `goety-revelation-0.1.0.jar` 后为 **50 个第三方 jar / 329,034,833 字节**；逐 jar 扫描**全部 `.class` 整文件字节**（覆盖常量池与代码内联字符串）＋**全部 `data/**/*.json` 全文**，三遍（精确字面量 / 宽片段 / 裸路径）并带阳性对照：**16/16 无真实消费者，需补别名 0 条**。关键证据：Goety 的 `forge:tools/*` 引用只存在于 1.20 旧目录 `data/goety/recipes/`（1.21 不加载；其有效 `data/goety/recipe/` 已用 `c:tools/bow`、`c:tools/fishing_rods`），且两实例**没有任何 mod 提供 `data/forge/tags/**`**。脚本与原始命中 `_compare/tag_scan/{scan_tags,scan_broad,scan_bare}.ps1` + `hits*.tsv`；完整 16 行表见《启示录数据差异报告》10.4。

**2026-11-10 三项复核结论**：① `OdamaneHaloItem` 可达路径与原作一致（`the_end_ritual` 产出 `halo_of_the_end`），且 `canEquip` 允许 `head`——实机 `curios replace head 0` 成功、`curios drop` 可掉落，**能拿到也能装进头槽**（原作亦只允许 head），原「不能装备」的假设不成立，无需在文档额外警示；② Tetra 上述 port 完整可用，**定性改为「已接入」，不需要重新评估迁移**，维持现有接入内容；③ witherstormmod 于 2026-11-10 在 Modrinth 与 CurseForge 双渠道复核，仍无 1.21.x 版本。missing 20 条的逐条分类（改名闭环 6 / 已有落点 7 / 本次补回 4 / 无载体 2 / 自建载体 1）与证据见《启示录数据差异报告》第十节。

## 结论

这个移植目前处于**"功能移植与验收完成"**的状态（A5 已从"待验证"落定为"数据层已闭环、Patchouli 展示页已实现运行期注入并按注册表探测条件支持"）：A 组 10 项（A1–A10）、B 组 B1–B9、C 组 7 项（C3–C9）、shader 15 张工单、Iris 兼容与多人环境 2 项，以及 11-11～11-12 的武器 10 处对齐、两鞭 `ENTITY_REACH`、稀有度枚举扩展、Tetra 5 效果（含客户端统计条/tooltip）、Tetra 6 配方 + 2 进度、Boss 渲染、结构三项、暗金锤 4 项、`apocalyptium_ingot` 贴图裁帧、A5 Patchouli 催化剂页，**均已落地**；枚举运行时复测已于新构建重跑并**通过**（客户端 7 / 专用服务器 6，ordinal 4/5 = `goetyrevelation_gr_spectre` / `goetyrevelation_gr_spider`）。状态已按「已完成 / 仅代码级 / 条件支持」统一写入第 8 节（最终 jar SHA1 `DB5C…` / 16,260,799 字节），本节旧口径以第 8 节为准。

**计数口径统一（2026-11-10 定稿）**：现行唯一有效口径为**语义口径**——原版 239 / 移植 **337** / 一致 **219** / missing 20 / extra **118** / diff **0**（2026-11-10 严格对齐复扫后为 239/332/219/20/113/0；随后补 `c:tools/{bow,melee_weapon,tridents,scythes}` 四个标签文件 `data/**` 380→384、移植 332→336、extra 113→117；当日晚间再补 `goety_revelation:invulnerable_item` 标签 `384→385`、移植 336→337、extra 117→118，`identical/missing/diff` 不变）。历史数字均为旧口径过程值：文件路径口径 239/318/185/32/111/22 与补回 BC + `l2hostility` 后的 239/322/189/28/111/22，换算见《启示录数据差异报告》第四节；更早的 235/306/missing 40 亦为过程快照。《依赖移植清单》的 “27 项” 为依赖项口径（语义 missing 20 扣除无需迁移项）。

**A5 已落定**：witherstormmod 酿造配方结论为"能绕开"——酿造链路不依赖 Patchouli，装/不装均不报错（不装已实测）；Patchouli 催化剂展示页已于 2026-11-12 用 `BookContentResourceListenerLoaderMixin` + `BrewPatchouliPages` 实现运行期注入（Patchouli 未装跳过 Mixin）。同日补上始终可用的 `counterspell` 页并实机渲染；`wither_sickness` 页改为注册表探测（效果 + 催化剂物品已注册才注入，`BrewEffectsMixin` 同步桥接取值），上游就位自动生效、缺席时全书 118 页且无空白页，见 8.2 / 8.6。P1 真实长按拉弓与 P2 懒创建延迟/提示文字重叠均已于 2026-11-09 实机验证通过（见第 7 节）。`apocalyptium`（原作 9 → 适配降到 6）与 `goety_unholy_blood`（原作 8 → 适配降到 6）均已按本 port 可达上限降级并实机 Craft 闭环（见「A1 补记」「A1 补记 2」）。

**2026-11-10 严格对齐（按原版 2.3.5）**：备份 `_compare/align-original-backup-20261110/`。

- A1 `data/neoforge/loot_modifiers/global_loot_modifiers.json` 已恢复原作顺序（`special_loot_entity` → `instant_pick`）。顺序有语义（NeoForge 按列表顺序依次应用修饰符），现与原作逐字一致。
- A2 `data/curios/tags/item/head.json` 已删除 `goety_revelation:halo_of_the_end`，与原作 `data/curios/tags/items/head.json` 的 3 项完全一致。**影响更正（2026-11-10 复核）**：Curios 9.5.1 的槽位校验走 `ICurioItem#canEquip`，不读 `curios:tags/item/<slot>`；[OdamaneHaloItem](file:///C:/Users/1/Documents/Trae-CN/temp_20261103_02/goety-revelation/src/main/java/com/goetyrevelation/item/OdamaneHaloItem.java#L61-L70) 的 `canEquip` 只允许 `head`，故删标签**不影响装备**——实机 `curios replace head 0` 成功、随后 `curios drop` 能掉出，终末之环**能拿到、能装进头槽**（原作 `OdamaneHalo.canEquip` 同样只允许 head、同样没有 head 标签，两侧一致）。另：`ATAHelper.hasHalo` 判断的是 `AscensionHaloItem`（升天光环），与终末之环无关；终末之环走 `ATAHelper.hasOdamane`，装备后 `OdamaneEvents` / `TimeStopHandler` 等分支可达。
- B1 `apocalyptium_ingot` 已换回原作双层模型与两张贴图；手持实机确认为原作分层条带外观，日志仅有原作动画自带 `Unused frames [6, 7]` 提示（2026-11-12 已把 PNG 裁为 6 帧对齐 mcmeta，提示消失）。
- B2 `dimensional_will` 已换回原作 3D 模型（4→11 立方体 + 3→12 外套层）与 3D 贴图；手持实机可见立体侧面与厚度，外层为原作渐变层。
- B3 `mystery_fragment` 经代码+实机双向核对**不存在映射错位**：两侧同一变体对应同一张贴图（`custom_model_data` 0/1/2/3 → 贴图 1/2/3/4；原作 NBT 无值/1/2/3 → 贴图 1/2/3/4）。四变体贴图已实机逐一比对（`_compare/inv_f0..f3.png`、`z_frag_cmp.png`）。
- C 已补 `ja_jp`（243 键，取自原作，缺失回落 `en_us`）；`en_us`/`zh_cn` 各补 64 键后 886 键；`revelationfix.*` 折叠后 45 条有效缺失全部补齐，99 条多余键中 18 条为改名等价、81 条为移植新增，保留。
- 同口径复扫：diff 2 → **0**，identical 217 → **219**；补 4 个 `c:` 标签（`bow`、`melee_weapon`，二次复核再补 `tridents`、`scythes`）后 `extra 113 → 117`、diff 仍 **0**。当日晚间再补 `invulnerable_item` 标签 + `ItemEntityInvulnerableMixin`（`data/** 384 → 385`，extra 117 → **118**、移植 **337**，identical/missing/diff 不变）。重新构建并同步两实例，jar **16,167,457** 字节 / `963C719FF95C0E60AA3F433BDA74909357F8B862B0D192A1924943DAFDABAEB9`（构建目录与两实例 `mods/` 三处一致）；BC 实例与干净 `1.0` 实例启动均无本模组告警。备份：`_compare/backup_20261110_invulitem/`。（该哈希为 2026-11-10 历史值，最终值见第 8 节）

---

## 8. 2026-11-12 收口状态（与最终 jar 一致）

> 最终产物：`goety-revelation-0.1.0.jar`，**16,260,061 字节**，SHA1 `BE55C08160D403E5ECF5DCEC6EC77213363CF968`（2026-11-12 冈格尼尔引雷落雷轮）；构建目录、开发服 `run/mods`、`1.21.1-NeoForge_21.1.265`、`1.21.1-NeoForge-1.0` 四处 SHA1 均为 `BE55…`（Patchouli 催化剂页轮 `16,259,211` / `860F…` 已备份到 `_compare/instance_mods_backup_20261112_channeling/`，JEI 图标修复轮 `16,257,801` / `BC3D…` 在 `_compare/instance_mods_backup_20261112_patchouli/`，资源缺口轮 `16,257,741` / `4F95…` 在 `_compare/instance_mods_backup_20261112_jeiicon/`，更早的 `838E…`、`F93F…`、`239CDD…` 在 `_compare/instance_mods_backup_20261112/`）。**枚举运行时复测已通过**：客户端 `values=7`、专用服务器 `values=6`，两端 ordinal 4/5 = `goetyrevelation_gr_spectre` / `goetyrevelation_gr_spider`。数据计数：`data/**` **385**（`goety_revelation/**` 269）、JSON **599**、`assets/**` **606**、条目 **1,411**；语义口径 239/337/219/20/118/0 不变。详细读数见《启示录数据差异报告》第十三节。

**2026-11-12 执行轮补正（覆盖本节旧表述）**

- **物品口径**：原作 **79** / 移植 **83** / 对齐 **79** / 缺失 **0** / 移植新增 **4**（`apocalypse_crystal`、`apollyon_staff`、`gungnir_transformed`、`revelation`）。旧口径 78 系 `registrations.csv` 漏计 `registerSimpleItem` 与辅助注册方法所致，CSV 已按实际注册面重写。
- **仆从贴图与渲染**：husk / inferno / malghast 由「缺失」改为 **已补**——14 张贴图（4/7/3）+ 3 个 renderer mixin，客户端启动无 mixin 错误、注入点全部命中；`malghast_scream.png` / `malghast_shooting.png` 属原作即不可达的死资源。
- **`enable_dynamic_scarlet_rain`**：默认值改为 **false**（原作 false），客户端生成配置的实际读数为 `false`；已存在的配置文件不会自动更新。
- **语言**：`apollyon_hat` / `apollyon_robe` 的 `.desc` 已按原作原文对齐；`assets/goetyrevelation/lang` 与 `goety_revelation` 命名空间不一致经核实**非缺陷**（缺键 0，目录未改）。
- **假阳性关闭**：3 个 RF 自定义掉落函数（`single_enchanted_book`、`random_block_tag_item`、`distinct_items`）是 `revelationfix:` → `goetyrevelation:` 命名空间未归一化所致，已确认等价。
- **死资源**：`nameless_one`、`apostle_aura.png`、`icons.png`、`tab_items.png` 归为原作死资源，不列入待补。

**本节最终状态（2026-11-12 收口）**：已完成 12 项（8.1，均有实机读数或截图；#11 Tetra 组为条件加载 + 实例 B 无解析报错）；仅代码级 / 条件支持 2 条（8.2：`FrostyardPiece.move()` 原作即不可达、移植版保持一致，静态分析；`wither_sickness` 条件支持，注入判定单测 + 实机、页内取值静态分析）；无「未验证待办」。最终产物 **16,260,799 字节 / SHA1 `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`**，四处一致。

### 8.1 已完成（有实机读数或截图）

| # | 项 | 关键读数 / 结果 |
|---|---|---|
| 1 | 武器面板 10 处对齐 | valettein 16/1.4；gungnir 22/1.1；ender_keeper 25/0.5/实体 8.0；broken 2/0.5；eerie_axe 9/1.0/方块 8.0；毒蛛鞭 5.5/1.8/实体 6.0；幽魂鞭 6.0/1.8/实体 6.0 |
| 2 | 两鞭偏差修复 | 毒蛛鞭加成 1→1.5；`ENTITY_REACH +1`（实体距离 5.0→6.0，tooltip「+1 实体交互距离」） |
| 3 | 稀有度 | `gr_spectre` `#8EC5FC`/9356796/ordinal 4；`gr_spider` `#6F4853`/7293011/ordinal 5；客户端 values=7、专用服务器 values=6、Dev2 连接正常；冈格尼尔/断曜 UNCOMMON；枚举运行时复测已通过（2026-11-12 新构建重跑，读数同上） |
| 4 | 投掷 / 破妄 / 蛰针 / 断曜 | 投掷 25（20+5）/ 虚影 20；破妄 L10 `hits=2 invuln=0` vs 对照 `hits=1 invuln=20`；蛰针 1.7/1.5 vs 1.0/1.0（伤害 0.8064→5.5552）；断曜 40 击 15 次 roll0、上限 800→720 |
| 5 | Tetra 5 效果 | `deicide` / `fading` / `mysterious_blade` / `void_echo` / `soul_repair` 全部实机触发；客户端统计条 / tooltip 展示层已迁移（`TetraClientEffects`，2026-11-12）；**同日工作台实机目视**：5 条统计条全部显示，逐条 tooltip 与数值为弑神 20% / 流逝 7% / 神秘之刃 20% / 虚空回响 1 / 灵魂修复 6，截图见 8.4 |
| 6 | 亚波伦 Boss 渲染 | 四套贴图分流、发光层跟随、`enable_new_nether_apollyon_texture=true`、末日幻影、下界 Boss 条、称号纠偏 |
| 7 | B 组 | B1 70% 减伤 + 33% 免死；B2 180t/1400t；B3 蛰针；B5 +15/杀 / 10% 减耗 / 25% 掉落；B6 34 源 + `actuallyHurt` 桥接；B7 三箭 2.4/2.4/3.2；B8 饰品夺取与箱子归还；B9 反应台自动施法 |
| 8 | 结构三项 | 教堂/霜原写保护 + 1.21 区块 API 修正；霜原 BOSS 判定改为「arenaCenter 与上方两格空气」；`prepareContainer` 检查 + `setChanged` |
| 9 | 暗金锤 4 项 | jamChance 0.3→-1.0；锤等级 4→9；quality -1→2；settled -1→2；燃料 128/128 不变（对照 123/123） |
| 10 | A 组七项 | 上表 1–5、9 与 8.2 的 `move()` 构成完整闭环（6 项实机 + 1 项仅代码级） |
| 11 | Tetra 6 配方 + 2 进度 | 6 配方（`aeglos_0/1/2`、`schematics_aeglos`、`schematics_longinus`、`treatise_apocalyptium_ingot`）与 2 进度（`dark_ingot_hammer_improved`、`the_tip_of_the_longinus`）已转 1.21 数据格式，根级 `neoforge:conditions` + `neoforge:mod_loaded: tetra`；未装 Tetra 整组静默跳过（实例 B 无解析/父进度报错）。2026-11-13 补：工作台 GUI 合成通过（Tetra 自带 `double/basic_hammer`，见 8.9.4）；**六配方本体 2026-11-13 全部实机合成通过**（材料与判据见 8.9.5） |
| 12 | A5 Patchouli 催化剂页 | `BookContentResourceListenerLoaderMixin` + `BrewPatchouliPages` 运行期追加 `goety:catalyst` 页；2026-11-12 补上始终可用的 `effect.goety_revelation.counterspell`（原作对全部已加载催化剂注入，此前只注入了 wither 页），`wither_sickness` 页改为注册表探测注入（效果 + 催化剂物品均已注册才注入，见 8.2 / 8.6）；Patchouli 未装跳过 Mixin。**实机**：`/open-patchouli-book @s goety:witches_brew goety:brewing/catalysts 117` 打开书末页，右页显示「反制法术」页（额外容量 4 / 灵魂 50 / 45s / 原作文字），截图见 8.4；无上游时全书 118 页、无空白页 |

### 8.2 仅代码级 / 条件支持（含本轮改判项）

- `FrostyardPiece.move()` 的 `arenaCenter` 同步：**原作即不可达，移植版保持一致，不构成移植缺口**（证据等级：静态分析）。原作 `m_6324_`（`FrostyardPiece.java` 180–182 行）只在片段被 `StructurePiecesBuilder.offsetPiecesVertically/moveBelowSeaLevel/moveInsideHeights` 整体平移时才被调用；1.21.1 全 jar 常量池扫描显示这三个方法只被 `MineshaftStructure`、`NetherFortressStructure`、`StrongholdStructure` 引用，霜原生成链 `FrostyardStructure.findGenerationPoint → FrostyardLayout.addPieces → addPiece` 只追加片段、0 次平移（原作 `addPieces` 同样只调 `m_142679_`）。移植版保留覆写（`FrostyardPiece.java` 134–139 行），`javap -c` 确认 `super.move` + `arenaCenter.offset` 与原作逐句一致；移植 jar 内三个平移方法名 0 命中。完整依据见《启示录数据差异报告》13.3。
- ~~闪电实体判定：实体仅 1–3 tick，命令往返无法捕获。~~ → **改判：移植版原先缺实现，2026-11-12 已补并实机验证**。引雷投掷落雷：`#bolt` 0→6（`_compare/verify_20261112/channeling_20261112/24_throw_result.png`）；近战击杀落雷走 `/damage … player_attack by @s` 直接调用：`#bolt` 0→17（`44_bolt_score.png`）。详见数据差异报告 13.2.9。
- **Patchouli `wither_sickness` 催化剂页 → 条件支持（2026-11-12 加固）**：判定由 `ModList.isLoaded("witherstormmod")` 改为注册表探测——`witherstormmod:wither_sickness` 效果与 `witherstormmod:tainted_dust` 物品都已注册才注入（`ModEffects.isWitherSicknessAvailable()`）；`BrewEffectsMixin` 同步桥接 `getBrewEffect` / `getCatalystFromEffect`，上游就位时页面能取到效果值（10 / 10 / 12000，与配方一致），无需改代码。条件不满足时零注入：不追加页、无空白 `goety:catalyst` 页、无悬空 recipe id。证据：注入逻辑单测 9 项全过（`patchouli_page_unit/unit_result.txt`）+ 无上游实机复核 118 页（`_compare/verify_20261112/patchouli_upstream_20261112/02_page117.png`、`03_page118.png`，日志 `witherstormmod` 提及 0、Patchouli 错误 0）；页内取值仅静态分析（Goety 3.2.1 `BrewEffects` 反编译）。**2026-11-12 复核**：Modrinth（24 版，最新 4.2.1 / 1.20.1）、CurseForge（44 文件，版本止于 1.20.1）、GitHub 官方仓库（分支止于 1.20.1、无 release）、GitHub 社区仓库与 Modrinth 1.21.1 搜索均无可用构建；检索明细与复验步骤见《启示录数据差异报告》13.3.1，判定取舍见 13.3.2。

### 8.3 已完成（原「未迁移」项，2026-11-12 收口）

- Tetra 专属 6 配方 + 2 进度 → **已迁移（数据层）**，条件加载，未装 Tetra 静默跳过。
- Tetra 5 效果的客户端统计条 / tooltip 展示层 → **已迁移（客户端代码层）**，且 2026-11-12 工作台实机目视 5 条全部显示、tooltip 逐条核对。
- A5 Patchouli 图鉴催化剂展示页 → **已迁移（mixin 运行期注入，同日改为条件支持）**；静态 `gr_brew_plugin_cracker_wither_strom` 页面不再使用。2026-11-12 补上 `effect.goety_revelation.counterspell` 页并实机渲染；`wither_sickness` 页按注册表探测注入，上游就位自动生效、缺席零注入。
- 仍不迁移：1.20.1 专用目录 4 类。

### 8.4 证据索引

`_compare/verify_20261112/logs/`（sessionI/J/K/L/M/N 系列）、`_compare/apollyon_nether_20261111/`、`tetra_effects_20261111/`、`b5_soul_of_obsidian_r2_20261111/`、`b6_armor_bypass_20261111/`、`damage34_20261111/`、`b7_machinegun_arrows_20261111/`、`b8_curios_seize_20261111/`、`b9_rune_reactor_20261111/`、`structure3_20261111/`、`_compare/verify_20261112/tetra_stats_20261112/`（5 条统计条与逐条 tooltip）、`_compare/verify_20261112/patchouli_catalyst_20261112/`（反制法术页）、`_compare/verify_20261112/patchouli_page_unit/`（注入逻辑单测 9 项）、`_compare/verify_20261112/channeling_20261112/`（引雷投掷 `24_throw_result.png`、近战击杀 `44_bolt_score.png`）、`_compare/verify_20261112/patchouli_upstream_20261112/`（无上游 118 页复核 `02_page117.png`、`03_page118.png`）。

### 8.5 残留待补验证（0 条，本轮由 2 条清零）

> 上轮 2 条已全部处置：
> 1. **Tetra 统计条**：不是实现缺失，属验证缺口；已实机打开工作台、插入带 5 效果的测试模块剑，5 条统计条全部显示并逐条读取 tooltip → 移入 8.1 #5。
> 2. **Patchouli 催化剂页**：核对原作后发现移植版只注入了 `wither_sickness`，漏了始终可用的 `counterspell` 页；已补 `BrewPatchouliPages` 并实机打开书末页确认「反制法术」页渲染 → 移入 8.1 #12。`wither_sickness` 页当日先移入 8.2 标注「上游缺席」；**2026-11-12 加固轮已改判为条件支持**（注册表探测 + `BrewEffectsMixin` 桥接，无上游零注入、有上游自动生效），见 8.2 / 8.6。
>
> 因此 8.5 由 2 条降为 0 条；8.2 现为 2 条（`FrostyardPiece.move()` 原作即不可达、移植版保持一致 + `wither_sickness` 条件支持），原「闪电实体判定」已补实现并实机关闭。
>
> **2026-11-13 冒烟轮增补**：8.8 新增 **1 条未证实**（自然半血仪式中四根冰柱与锁链未拍到，相机遮挡、仪式结束即移除）；其余 4 项中的双鞭、暗金锤、书页点击已由 **8.9** 重取为「通过（实机）」；Tetra 工作台 GUI 合成与标题界面点击已由 **8.9.4** 收尾轮关闭（界面路径）；**6 配方本体已于 8.9.5 全部实机通过，原「原作 6 配方未实机」限定撤销**。

### 8.6 2026-11-12 催化剂页上游探测加固（覆盖 8.1 #12 / 8.2 相应表述）

- 8.1 #12 的「保留仅装 `witherstormmod` 时注入」改为「按注册表探测注入」：`ModEffects.isWitherSicknessAvailable()` 同时检查 `witherstormmod:wither_sickness` 效果与 `witherstormmod:tainted_dust` 物品，不再依赖 `ModList` 的 modid。
- `BrewEffectsMixin` 新增 `getBrewEffect(String)` / `getCatalystFromEffect(String)` 两处 HEAD 注入，向上游效果返回 `PotionBrewEffect`（10 / 10 / 12000）与催化剂物品；Goety 3.2.1 已无 1.20 的 `goety_brew` 数据加载器，无此桥接时上游就位页会空白。
- 无上游复核（实机）：索引 117 为「凋零 / 反制法术」双页，索引 118 越界回落同一末页，全书 118 页；`latest.log` 中 `witherstormmod` 提及 0、Patchouli 错误 0、无 JSON 解析失败；截图 `_compare/verify_20261112/patchouli_upstream_20261112/`。
- 单测：`_compare/verify_20261112/patchouli_page_unit/unit_result.txt`，9 项全过。
- 产物：**16,260,799 字节** / SHA1 `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`，四处一致。

### 8.7 2026-11-12 资源缺口六组

| 组 | 项 | 结果 |
|---|---|---|
| 1 | RF `rune0-10`（22 文件） | 原作死资源：无 particles json、`ModParticleTypes` 未注册 rune、`RuneParticle.getRenderType()` 为 null、全量源码无引用；不移植 |
| 2 | 冰墙 `chain` / `glacial_wall` | 实体渲染层；补 2 贴图 + `HermitGlacialWallRenderer`，仪式冰柱 1.3 倍，`ClientSetup` 替换默认渲染器 |
| 3 | 7 张 Goety 法术图标覆盖 | 补 14 个 `assets/goety/models/item/*_focus{,_1}.json` + 7 张贴图；`owner_halo_state` / `owner_halo_odamane` 谓词已注册；不动 Goety 本体贴图 |
| 4 | JEI 锤图标 | 补 `assets/jei/.../dark_ingot_hammer.png` + Tetra 信息页；`isLoaded("tetra")` 守卫，无 Tetra 不加载 Tetra 类。**2026-11-12 图标修复**：原 `createDrawable(...)` 未设纹理尺寸，`DrawableBuilder` 默认 256×256 对 16×16 纹理导致 UV 采样错、图标不可见；改为 `drawableBuilder(...).setTextureSize(16,16).build()` 后 run3 实机目视确认：分类图标为自定义深色锤形（深锤头 + 浅灰斜柄）、居中无裁切，tooltip「信息：黑暗金属锻锤 / goety_revelation」；信息页中文正常、7 种材料 + Tetra 锤、1/1 页、无未翻译键 |
| 5 | 待核实四组 | 全部不补：`god_forging_scroll` / `apollyon_robe` 属原作冗余死资源（实际路径 `item/research/...` / `item/curio/...`）、`doom_icon2` 无引用、`particle/snow` 实际引用 `snow_0..3`、`trail` 被子类覆盖为 `gathering_trail`、`white` 已由原版 white 等价替代 |
| 6 | `.mcmeta` 动画 | 补 `eternal_watch`（frametime 3 / 不插值）与 `curios_storage_crystal`（frametime 1 / 插值），PNG 与原作同为 16×16 单帧 |

- 启动异常：实例 A 首次在音频初始化阶段挂起后中止、重试成功；实例 B 首次在模组加载前因 NeoForge early-display `FMLConfig` NPE 崩溃、重试成功；两者均与本模组无关。
- 证据：实例 A/B `logs/latest.log`；旧包备份 `_compare/instance_mods_backup_20261112/`；文档备份 `_compare/docs-finalize-backup-20261112e/`。

### 8.8 2026-11-13 端到端玩法冒烟（7 项，含箱子更正）

> 与《启示录数据差异报告》13.10 同一口径。证据等级：**通过（实机）** / **部分通过** / **未验证** / **作废**（本表 2、3、5 行已由 8.9 重取后作废）。

| # | 项 | 状态 | 证据 / 说明 |
|---|---|---|---|
| 1 | 链路 4-1 怪异斧连锁伐木 | 已完成（实机） | PostMessage 潜行破坏原木，整柱与侧枝清除，6 个检测位中 5 个变空气 |
| 2 | 链路 4-2 双鞭 | **作废（见 8.9）** | 当时归因为「自动化点击对实体不生效」；实为 `cl` 通道缺陷且空手基准被 Better Combat 干扰。距离加成与攻击力属性已实机重取；**+1.5 额外伤害口径作废** |
| 3 | 链路 4-3 暗金锤 | **作废（见 8.9）** | 当时归因为「创造菜单无法直接给成品」；实际根因是 `rcl` 为破坏性点击。改 `rmsg` 后 7 步全通（0→7） |
| 4 | 链路 5 Tetra 图纸 / 进度 | **通过（实机）** | 6 配方 + 2 进度存在且条件加载；**原作六配方 2026-11-13 全部实机合成通过**（材料与判据见 8.9.5）；另用 Tetra 自带 `double/basic_hammer` + 金合欢木板跑通工作台 GUI 合成（见 8.9.4） |
| 5 | 链路 6 Patchouli | **作废（见 8.9）** | 当时 GUI 点击用的是右键通道，属通道选错；改用 `lclick` 全程点击已到末页「凋零 / 反制法术」 |
| 6 | 链路 3 霜原 | 已完成（实机），1 条未证实 | 真实雪原自然生成：种子 8556333410908103687，`/locate structure` 命中 -13760 ~ -15168，无拼接缺口；`ice_hermit` 在场、蓝色血条、极性判定 `below=freezing_lamp` + `at/above` 空气成立，旧「恒不生成」未复现；半血仪式 `RitualTriggered=1` → `HermitPhase=2`、血量回到 0.75×上限；`/summon` 冰柱渲染正常、`getPillarScale()=1.3`。**未证实**：自然仪式四根冰柱与锁链未拍到（相机遮挡、仪式结束即移除） |
| 7 | 链路 2 复活分支 | 已完成（实机） | Boss 未消失、`FLAGS=1`、血量 61 → 128，符合 `setHealth(maxHealth*0.07)` 后回血 |

- 复测经验：`player_attack` 对亚波伦免疫，需 `mob_attack` / `magic`；`deathPerformance` 键不可信，只认 `ApollyonDeathFlags` 与 `Health`；创造玩家可作 `hasPlayers` 满足者且不被结界选中。
- **箱子更正**：`goety:chest` 是 BE 注册名，模板方块为 `goety:windswept_chest`（1.20.1 与 3.2.1 原生存在）；实机 `LootTable=goety_revelation:chests/frostyard`、`id=goety:chest`、27 格 GUI 正常、开箱后 LootTable 清空，总量 ectoplasm 5 / ice_cube 8 / chill_fabric 3 / packed_ice 2 落在六池区间；模板与 NBT 无需改动。原作按主题选箱：霜原 `windswept`，教堂 `crypt` / `haunted` / `pine` / `lofty`。
- **装饰桶更正**：`slice_2_2` 实际 1 个 `minecraft:barrel`（`player_head`×1、无 LootTable），此前「两个」为调色板条目与 BE id 重复计数。
- **拆堆 / 外来眼睛**：拆堆为原版 `LootTable.fill` → `shuffleAndSplitItems`（1.20.1 / 1.21.1 皆然）；`enigmatic_eye` 来自 EL+ `special_loot_modifier`（ServerPlayer + `chests/` 前缀 + 每玩家一次性 + 替换第 0 条），解释 B 箱缺 ectoplasm；其余 modifier 不命中 frostyard。不需要改模板 / 表 / 代码。
- 证据：`_compare/verify_20261112/smoke_20261112/frostyard_chest_*.png`；jar 未重建（16,260,799 字节 / `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`）；文档改动前备份 `_compare/backup_20261113_smoke_round/`。

### 8.9 2026-11-13 验证手段可靠性（覆盖 8.8 的 2 / 3 / 5 行）

> 与《启示录数据差异报告》13.11 同一口径。证据等级：**通过（实机）** / **部分通过** / **未验证** / **作废**；标「作废」的旧结论不再作为正向结论引用。

#### 8.9.1 回写结论

| # | 结论 | 等级 | 关键证据 |
|---|---|---|---|
| 1 | 暗金锤 7 步强化 | **通过（实机）** | 根因是 `rcl` 为破坏性点击；改 `rmsg` 后计数 0→7、底座保留、`dark_ingot_hammer_improved` 第 7 步自然触发（事后 grant 报「已达成」）；插桩读数 `toolSet=[hammer_dig]`、client/server 双侧 `handler-enter`、`be-setImproved` 逐级递增 |
| 2 | 判定逻辑静态核对 | 静态核对 | `isHoldingHammer` 走 `IToolProvider.getTools` 读 `extract.tools` 的 `hammer_dig`；前置仅主手 + `ModularDoubleHeadedItem`，比原作（只认 `TetraToolActions.hammer`）更宽，未写窄 |
| 3 | 合法双击锤 NBT（扁平键） | 静态核对 + 实机读数 | `double/head_left` → `double/basic_hammer_left`，`double/basic_hammer_left_material` → `basic_hammer/stone`，右侧对称，另加 `double/handle` 与 `_material`；复合 `modules` / `variants` 写法**作废** |
| 4 | Patchouli 催化剂页 GUI 点击 | **通过（实机）** | 全程 `lclick`：落地页 →「精酿」→「催化剂」→ 翻 80 页到末页，双页「凋零 / 反制法术」完整（额外容量 4 / 总灵魂消耗 50 / 总持续时间 00:45）；翻页键在书外右下 `(697,415)` |
| 5 | JEI 左键进配方页 | **通过（实机，SendInput）** | `sinput` 点击 JEI 列表物品 →「合成 1/2」配方页，3×3 格与产物格齐全 |
| 6 | 双鞭 | 距离加成 **通过（实机）**；额外伤害口径 **作废** | 毒蛛鞭 5.5 格外命中、同距离钻石剑不中（属性 6.0 vs 5.0）；攻击力属性 空手 1.0 / 钻石剑 7.0 / 毒蛛鞭 5.5 / 幽魂鞭 6.0；空手实测仅 0.14（Better Combat 路径异常）不可作基准；幽魂鞭 10.9 含一次 25% 触发的 +5.0 魔法 |
| 7 | Tetra 工作台 GUI 实机合成 | **通过（实机，界面路径）** | 纯 GUI：`rmsg` 开台 → 头(左) → 锤头 → 背包点金合欢木板 → 材料槽 → 合成；`Inventory[{Slot:27b}]` 读出 `double/head_left=double/basic_hammer_left`、`basic_hammer/acacia`、`max_damage 57`。原作六配方已于 2026-11-13 全部实机通过（见 8.9.5） |
| 8 | 标题界面点击定标 | **通过（实机，`lclick`）** | `sinput` 立即点/等 3 秒/`smove`+短延时均只高亮不激活；`lclick` 一次进入「选择世界」，Esc 返回标题；`preMcFocused=True` 排除焦点 |

#### 8.9.2 通道—界面矩阵

| 界面 | 可用通道 | 不可用 / 需注意 |
|---|---|---|
| 游戏内方块交互 | `rmsg` / `sthrow` / `rdown` / `rup` / `khold` | `cl` / `rcl` 会破坏方块并甩视角 |
| Patchouli 书 | `lclick`（1:1）、`sinput`（需等 3 秒） | `rmsg`（右键点左键按钮）、`wheel`、方向键 |
| 创造背包 / JEI | `sinput`（已验证） | `lclick` 命中偏移；`mv` 悬停不稳 |
| 暂停菜单 | `lclick`（聚焦/失焦均生效）、`sinput`（需等 3 秒） | `cl`（只 hover）、`rmsg`（右键） |
| 标题界面 | `lclick`（1:1 进入「选择世界」） | `sinput` / `smove` 只能 hover，点击不激活（立即点与等 3 秒均失败，点击后高亮消失） |
| Tetra 工作台 | `sinput`（无坐标偏移）、`rmsg`（开台） | `data modify` 追加 / `item replace` 塞材料不持久（BE 内存态回写清除），材料必须 GUI 放料 |

#### 8.9.3 方法论

- 结论但凡依赖「一次点击真的发生了预期动作」，必须写明所用通道；`mouse_event` 系（`mv` / `mvr` / `cl` / `sc` / `rcl` / `sclick` / `wheel`）取得的 GUI 结论一律不计。
- `key:` 参数按十六进制解析：`key:f5` = VK 245（无效），F5 必须写 `key:74`。
- `type:` 会被中文输入法吞空格，命令输入改用 `key:BF` 开命令模式 + `pchars:`。
- `SendInput` 有 2–3 秒界面防误触窗口，开界面后先等 3 秒。
- 已作废并重取：`cl` 点 JEI 物品（→`sinput`）、`rmsg` 点书页（→`lclick`）、`rcl` 打开工作台（→`rmsg`，已完成合成）、暗金锤首次失败（→`rmsg` 0→7）。
- 工作台材料必须 GUI 放料：`data modify` 追加的条目在关界面后被 BE 内存态回写清除，`/item replace block … container.1` 报「不是容器」；`sinput` 在工作台内无坐标偏移。
- 证据目录：`_compare/verify_20261112/focus_ab_20261113/`、`_compare/verify_20261112/gui_lclick_20261113/`、`_compare/verify_20261112/tetra_gui_20261113/`；备份 `_compare/docs-backup-20261113b/`、`_compare/docs-backup-20261113c/`。

#### 8.9.4 2026-11-13 收尾：Tetra 工作台 GUI 合成 + 标题界面定标

**Tetra 工作台 GUI 合成 = 通过（实机，界面路径）**

- 路径：`rmsg` 右键开 `tetra:basic_workbench`（500,-60,501）→ 点「头(左)」(352,98) → 点「锤头」条目 (260,306) → 背包点起金合欢木板 (461,348) → 放入材料槽 (457,232) → 点「合成」(553,302)。
- 判据：工作台 BE `inv.Items[0]` 与玩家背包 `Inventory[{Slot:27b}]` 均读出 `double/head_left:"double/basic_hammer_left"`、`double/basic_hammer_left_material:"basic_hammer/acacia"`、`double/basic_handle_material:"basic_handle/acacia"`、`max_damage:57`；界面属性 45→57、耐久 45→409。
- 取舍：本轮先用 Tetra 自带 `double/basic_hammer` + 显式 items 的 `minecraft:acacia_planks` 验证工作台合成链路（当时原作 6 配方材料未凑齐）；**后续收尾轮已把原作六配方逐一实机合成跑通，见 8.9.5。**
- 证据：`_compare/verify_20261112/tetra_gui_20261113/`（`178_list2`、`179_detail2`、`193_deposit`、`194_crafted`、`196_be_final`、`198_inv27`、`203_wb_check`）。

**标题界面点击 = 通过（`lclick`），`sinput` 点击无效**

- 「单人游戏」(427,206)：`smove` 悬停有白色描边；`sinput` 立即点、等 3 秒、`smove` + 短延时三种均只高亮不进入列表，点击后高亮消失；`lclick` 一次进入「选择世界」，Esc 返回标题，未打开任何存档。
- 日志 `preMcFocused=True`，排除焦点抢占；证据 `_compare/verify_20261112/tetra_gui_20261113/`（`205_title`、`206_hover_smove`、`207_sinput_immediate`、`207b_hover3s`、`208_sinput_after3s`、`209_lclick`、`210_back_title`、`211_smove_sinput`）。

**收尾**：临时方块（工作台 / 平台 / Nether）与临时物品已清除；jar 未重建（16,260,799 / `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`），实例 A mods 14。

#### 8.9.5 2026-11-13 Tetra 六配方实机合成（全部通过）

实例 A（14 mod，存档 `probe_verify`）按原版工作台 / 玩家 2×2 格逐配方实机合成；材料一律 GUI 放料（`sinput` 逐格点击），取出产物后读 `Inventory` / `SelectedItem` 与配方 `result` 逐字段核对。证据目录 `_compare/verify_20261112/tetra_gui_20261113/`。

| 配方 | 材料与工具 | 产物读数（与 result 一致） | 证据 |
|---|---|---|---|
| `schematics_longinus` | 3×3：8 纸 + 中心 `the_tip_of_the_longinus`；原版工作台 | `tetra:scroll_rolled`：`key=sword/longinus`、`schematics=["tetra:sword/longinus"]`、`ribbon=ff0000`、`glyphs=[1,1,0,9]` | `384_full.png`（摆满 + 产物格）、`385_taken.png`（取出）、`386_nbt.png`（NBT）、`387_cleanup.png`、`388_world_verify.png` |
| `aeglos_0` | 3×3 `RRR/RXR/RBR`：7 紫珀块 + 中心长枪之尖 + 底中 `goety_revelation:revelation` | `goety_revelation:the_tip_of_the_aeglos` ×1 | `236_a0_pattern.png`、`245_selected_a0.png` |
| `aeglos_1` | 同上，7 `evil_ingot` + 底中 `abyssal_heart` | 同上 | `255_a1_pattern.png`、`259`–`261` |
| `aeglos_2` | 同上，7 `astral_dust` + 底中 `cosmic_heart` | 同上；生存背包原栈搬到快捷栏后读 `SelectedItem` 补足严格读数 | `283`–`302` |
| `treatise_apocalyptium_ingot` | 2×2 无序：卷轴（`key=metal_expertise`、`schematics=[""]`、`ribbon=ffffff`）+ `apocalyptium_ingot` | `key=apocalyptium_ingot_expertise`、`effects=["tetra:apocalyptium_ingot_expertise"]`、`ribbon=ffffff` | `343`、`346`–`354` |
| `schematics_aeglos` | 3×3 `B C / DAD / E F`：白/黑染料、两本带 `vanishing_curse` 的附魔书、卷轴（`key=sword/longinus`、`details=sword/longinus`、`glyphs=[1,1,0,9]`、`ribbon=ff0000`）、墨囊、羽毛 | `key=sword/aeglos`、`schematics=["tetra:sword/longinus","tetra:sword/aeglos"]`、`intricate=1b`、`material=2b`、`ribbon=c3c3c3`、`glyphs=[2,7,5,8]` | `366`–`378` |

实现层与操作要点：

- 本移植版无 `tetra:scroll` 物品 id，卷轴实体物品是 `tetra:scroll_rolled`；组件在 `tetra:legacy_tag.BlockEntityTag.data[0]`（非 `minecraft:custom_data`），与 Tetra 自带 `gild_scroll_2` 一致。
- 材料必须 GUI 放料（`data modify` / `item replace` 写入工作台 BE 会被内存态回写清掉）；多步连发易漏格，需逐格点击并逐行截图核对。
- 可堆叠材料先拾满再逐格右键分 1，并回读核对（曾出现点击后槽位仍空）；两本附魔书必须写入不同槽位，否则 `/give` 会合并成一叠。
- 命令用 `cmd:` 单发，避免 `pctrl`/Ctrl+A 竞态。

**清理**：旧 `fill … air` 凹坑已用草方块填回（`497..503, -60, 498..504`），工作台方块已移除；背包恢复原有 4 件；jar 未变（16,260,799 / `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`），mods 14。

### 8.10 2026-11-14 生存端到端走查（批次一）

> 与《启示录数据差异报告》13.13 同一口径。实例 A（`1.21.1-NeoForge_21.1.265`，mods 14，jar `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`），存档 `e2e_survival` + `probe_verify`。证据目录 `_compare/verify_20261113/e2e_survival/`。

| 项 | 结论 | 判据与读数 | 证据 |
|---|---|---|---|
| C1 开局 | **通过** | 判据改为「铁锭 ≥3（已冶炼）」，熔炉使用为旁证，「挖 3 铁矿石」作废；圆石 21、石镐 72/131、铁锭 8、熟食 5 | `608/613/624/625–658` |
| C2 灵魂能量 | **口径确认 + 实机阻断** | `neoforge:attachments → goety:soulenergy`；`increaseSouls` 三条归属；`floor(base×extra)×2`，普通怪 +10；`e2e_survival` 无图腾非巫妖 → 魂量丢弃 | 报告 13.13.2 |
| C6 卷轴阅读 | **通过** | PostMessage 右键对天空单击 → 羊皮纸阅读界面（标题「朗基努斯之枪…」）；`useOn` 非下蹲会放成方块 | `697_c6_pm_after.png` |
| C7 灵魂亲和 | **通过** | `soul_increase_efficiency` 1.0 / 1.0825 / 1.165 / 1.33；`goetyrevelation:apocalyptium_soul_increase` + `ADD_MULTIPLIED_BASE` | `671–674` |
| C8 图标 | **通过（7/7）** | 七张聚晶给予成功、图标无缺失 | `682_c8_give7.png` |
| C8 施法 | **需人工（待生存复验）** | 三种法器 × 两通道只出吟唱/特效，灵魂恒 500、`Cooldown`/`Shots` 恒 0；判定「创造模式不走耗魂结算」 | `704/711/715` |

**通道补充**：物品 `use`（卷轴、法杖）仅 PostMessage 通道可触发，Interception 无效；物块交互两通道均可；长按须给足真实时长（早期 120ms 短按导致误判）。详见报告 13.11.6。

**配置改动**：`config/goety/goety.toml [General] showNumber=false→true`（备份 `goety.toml.bak_20261113`；复原用备份覆盖）；HUD「500 / 10000」为生效旁证（`687_c8_wand_totem.png`）。

**环境回退（2026-11-14）**：Interception 驱动已卸载并二次重启——`mouse`/`keyboard` 服务 1060、两个 `.sys` 已删、`UpperFilters` 回到 `kbdclass`/`mouclass`、SCM 近 20 分钟无 577/卸载失败；自检末行 `VERDICT=FAIL` 属脚本语义（其判定为「服务存在且运行＝安装正常」），**不代表卸载失败**。详见报告 13.14。

### 8.11 2026-11-14 教堂 worldgen 死锁修复（覆盖 8.1 #8 的结构项）

| 项 | 内容 |
|---|---|
| 问题 | `tp 664 205 664` / 教堂候选区块附近时服务端整 tick 停摆，客户端 `Waiting for chunk...` |
| 根因 | `ChurchStructureProtection.cachedChunk()` 在 worldgen 线程同步 `ServerChunkCache.getChunk(...).join`；主线程同时在玩家实体 tick 里同步取区块，形成跨线程区块流水线循环等待（无 monitor，所以 `jcmd` 不报 `Found one Java-level deadlock`） |
| 修复 | 新增 `loadedChunk()`：`chunkMap.getVisibleChunkIfPresent` + `GenerationChunkHolder.getChunkIfPresent(STRUCTURE_STARTS)` 纯读取，不 join、不触发加载；`cachedChunk()` / `ChurchGenerationProtection.Context.chunkAt()` 均改用它；`boxesNear()` 把几何剪枝提到取区块之前 |
| 保护语义 | 未退化：读不到时仍走 `church.generate(...)` 按 seed 预测包围盒；实机 debug.log 见 `Church write protection blocked a write at … while decorating [418,413]` 等 3 条（Worker-Main-6/1） |
| 验证 | 未生成区块 `tp 6700 205 6700` 不卡（6206ms 追帧后继续）；相邻 `tp 6800 205 6800` 正常；教堂木桶 `(6671,113,6667)` `LootTable=goety_revelation:chests/church_materials`，GUI 可开、可取物 |
| 产物 | 16,261,170 B / SHA1 `54444E82398B3B872FACAC6241CCDA0C26E99B43`，四处一致；`1.21.1-NeoForge_21.1.265/mods` 14 个 |
| 证据 | `_compare/verify_20261114/church_diag/church_deadlock_rootcause.md` 第 8 节；`church_diag/compareA/` |

**8.11 补记（霜原同类实例）**：`FrostyardGenerationProtection.Context.chunkAt()` 也有同一处同步
`getChunk(..., STRUCTURE_STARTS, false)`，已改为复用 `ChurchStructureProtection.loadedChunk()`（纯读取、
不 join、不触发加载）。验证：还原未生成存档后 `tp 28128 150 36992` 不卡（`Can't keep up 2751ms` 后继续），
debug.log 出现 `Worker-Main-1/7/5 Frostyard write protection blocked a write at … while decorating …` 三条；
二次 `tp 28428 150 36992` 正常；霜原箱子 `(8269,85,11148)` `LootTable=goety_revelation:chests/frostyard` 正常
（该箱子被冰壳包住，自动化右键未对准，未取得打开截图；玩家交互不受保护逻辑影响）。

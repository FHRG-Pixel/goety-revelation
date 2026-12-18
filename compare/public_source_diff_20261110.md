# 公开资料 × 移植版 功能面对照（2026-11-10）

对象：诡厄巫法：启示录（Goety: Revelation）原版 2.3.5 与移植版 0.1.0（1.21.1 NeoForge）
方法：以公开资料描述的“应有功能”为参照，逐条在移植版源码 / 数据 / 注册表中找落点；**只读核对，未改任何代码**。
约束：公开资料只作参考，冲突处以 jar 事实为准并注明。

---

## 0. 抓取覆盖情况

| 来源 | 内容 | 结果 | 说明 |
|---|---|---|---|
| MC百科 class/16632 | 条目正文（简介、应战天启之主、其他内容、注意事项） | ✅ 取得 | WebFetch 直取成功 |
| MC百科 物品/方块列表 | 51 条 | ✅ 取得 | WebFetch 返回空壳页；改用 curl + 浏览器 UA 取到 `item/list/16632-1.html`，51 条全部解析 |
| MC百科 条目详情 | 物品/方块 45 条有正文 | ✅ 45/51 | 其余为“暂无简介”或只有合成表（如 至冷晶核） |
| MC百科 生物/实体 | 5 条（亚波伦、凋灵仆从、幻翼仆从、使徒-仆从、寒冰隐士） | ✅ 5/5 | 亚波伦、使徒页另有完整属性/机制段 |
| MC百科 结构/地物 | 2 条（绯红教堂、霜眠之庭） | ✅ 2/2 | |
| MC百科 附魔 / BUFF / 多方块 | 破妄 / 寂灭 / 大师锻造仪式 | ✅ 3/3 | |
| MC百科 更新日志 | `/class/history/16632.html` | ⚠️ 仅“编辑历史” | 是词条编辑记录（含“2.3.4 更新日志”等字样），**不是官方 changelog** |
| B站 BV1SJLp6QEL2 | 标题、简介、UP 主、时长、分P | ✅ 取得 | 15:51，单 P，UP：restart浪生 |
| B站 章节 | 7 个 view_points | ✅ 7/7 | 引言 / 有趣的物品 / 主世界亚波伦 / 绯红教堂 / 神灵金套装 / 下界亚波伦 / 成神之路 |
| B站 字幕 | — | ❌ 未取得 | `subtitle.subtitles` 为空，`need_login_subtitle=true`（未登录拿不到 CC/自动字幕） |
| B站 置顶评论 | — | ❌ 未取得 | 热门评论接口无 `upper.top` 字段；不作推断 |
| B站 视频画面 | — | ❌ 未取得 | 无法逐帧；**视频内容未取得，仅用标题、简介与 7 个章节标题** |

覆盖率口径：
- 文本类公开资料：**9 个维度中 8 个有可用描述**（音乐仅有 4 个唱片名 + 1 条简介），条目级覆盖 51/51 标题、45/51 正文（88%）。
- 视频：**内容覆盖 0%**；仅章节标题可作“主题索引”，不能作为功能事实。

---

## 1. 对照统计

共 70 条可判定项：

| 判定 | 数量 | 占比 |
|---|---|---|
| 已实现 | 52 | 74.3% |
| 部分实现 | 12 | 17.1% |
| 未实现 | 5 | 7.1% |
| 资料不足 | 1 | 1.4% |

> 与 jar 级对比的关系：jar 级只比 `data/**` 文件，文件齐 ≠ 行为齐。本表 12 条“部分实现”里有 10 条是**注册/数据存在但行为或数值不完整**，属于 jar 文件对比看不到的部分。

---

## 2. 逐条对照表

### 2.1 物品 / 方块

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 1 | 神灵金属锭 | 终期材料，套装/锻造基础 | `apocalyptium_ingot` | 已实现 | RevelationLegacyItems:225 |
| 2 | 神灵金属套装（5 件） | 每件 −16% 灵魂消耗；全套 100% 爆炸/火焰/魔法抗性、2 HP/s 回血；胸甲 15% 免死；裤 50% 弹射免疫；靴 岩浆行走 | `apocalyptium_*` + ArmorEvents | 已实现 | ArmorEvents:459-506；A6/A7 实机读数 |
| 3 | 破碎之环 | 佩戴 15% 减伤，下界 30%；召唤亚波伦；使徒 2.5% 掉落 | `broken_halo` | 已实现 | ApollyonEvents:70-72（×0.85 / ×0.7） |
| 4 | 晋升之环 | 11 类聚晶转化 + 8 项被动 + 免死特效 + 创造模式左键 | `ascension_halo` | 已实现 | HaloEvents、ApollyonEvents、PlayerApollyonMixin、Fireball/Lavaball/Hail/Barricade/Updraft/Cyclone/Zombie/Ghast/HauntedSkull/WitherSkull/Blaze/DarkWand 共 11 个 mixin |
| 5 | 天启长弓 | 免箭、无限耐久、2× 箭速、死亡之箭、随机 debuff；圣冠+长袍 5s 后齐射 15s / 1600t 冷却 | `bow_of_revelation` | 已实现 | BowOfRevelationItem:31-99 |
| 6 | 断曜流光 | 16 伤害 / 1.4 速度；无视护甲与抗性、诅咒 II、暴击削血、破柱、潜行突刺、仆从抗性 II | `valettein` | 已实现 | ValetteinItem |
| 7 | 冈格尼尔 | 20 伤害 / 1.1 速度；右键投掷 + 触电 + 喷发；潜行真投掷 5×5；忠诚返回 | `gungnir` / `gungnir_transformed` | 已实现 | GungnirItem:26-116 |
| 8 | 诡异之斧 | 9 伤害 / 1 速度 / +3 方块范围；砍原木连锁整树，砍叶加速 | `eerie_axe` | 已实现 | EerieAxeEvents + TreeKillerTask（A8；64 格上限为移植新增，已知差异） |
| 9 | 幽魂长鞭 / 毒蛛长鞭 / 幽灵鞭柄 | 5 伤害 / 1.8 速度 / +1 实体范围；法术反制 IV / 剧毒 IV；整套强化 | `spectre_whip`、`venomous_spider_whip`、`haunted_whip_hilt` | 已实现 | RevelationLegacyItems:80/99；lang:11/17/65 |
| 10 | 蛛母之牙 | 食物，3 饥饿值 + 酸毒 | `spider_fang` | 已实现 | RevelationLegacyItems |
| 11 | 寂灭之星 | 合成材料 / 死亡机制关联 | `quietus_star` | 已实现 | RevelationLegacyItems:148 |
| 12 | 命运之矛头 / 恶意（Tetra） | 杀“耶稣”得矛头；恶意给 Tetra 武器加“泡影/弑神” | `data/tetra/**` 内 longinus / aeglos 相关文件 | 部分实现 | 数据层在；“泡影”逐属性削减上限未核到对应代码 |
| 13 | 寒寂之心 | 击败寒冰隐士掉 2 个；做至冷晶核/绝对零度聚晶 | `ice_heart` | 已实现 | loot_table/entities/ice_hermit.json:10 |
| 14 | 至冷晶核 | 饰品，寒寂之心产物 | **无注册 id** | 未实现 | 全项目 lang / 注册表均无该条目 |
| 15 | 巫术反应台 + 符文镶嵌台 | 炮塔模式自动施法；领域模式 9 种（禁魔/生长/排斥/吸引/定向/飞升/坠落/饥饿/弦葬） | `rune_reactor`、`runestone_engraved_table` + ReactorRituals | 部分实现 | ReactorRituals:23-61（10 个组合码）；炮塔自动施法路径未核到 |
| 16 | 炼狱聚晶 | 4500 灵魂 / 6s 冷却；以自身为中心 8×8×8 炼狱结界 | **无 `infernal_focus` 类注册**；同类结界由 `revelation_focus`（末影启示法器）提供 | 未实现 | 全项目无该 id；RevelationFocusItem 仅实现“持续施法生成结界” |
| 17 | 教团聚晶 | 召唤 2-4 教徒 + 1-3 叛教者 | `heretic_focus` | 已实现 | RevelationLegacyItems:200 |
| 18 | 凋灵寂灭聚晶 | 7 魔法 + 13 凋零；附加寂灭 | `wither_quietus_focus` | 已实现 | RevelationLegacyItems:241 |
| 19 | 绝对零度聚晶 | 32 半径、缓慢 III 10s、冰柱、5/9 伤害 | `ice_focus` | 已实现 | RevelationLegacyItems:247 |
| 20 | 晋升硬糖 | 10s 抗性 IV + 1 通用饰品栏（仅一次） | `ascension_hard_candy` | 已实现 | AscensionHardCandyItem |
| 21 | 赎罪券 | 右键移除附近亚波伦，末日终结中不可禁用 | `atonement_voucher` | 已实现 | AtonementVoucherItem |
| 22 | 神锻卷轴 | 阅读后解锁锻造配方 | `god_forging_scroll` | 已实现 | GodForgingScrollItem |
| 23 | 恩赐卷轴 | 按幸运 +4%/6%/2% | `blessing_scroll` | 已实现 | BlessingScrollItem |
| 24 | 永恒怀表 | 按快捷键停滞整个维度 9s；期间攻击立即结束并造成 10 点真实伤害 | `eternal_watch` + TimeStopHandler | 部分实现 | `DURATION_TICKS = 300`（15s），资料为 9s（180t）；另加缓慢/挖掘疲劳免疫（资料无此条） |
| 25 | 维度意志 | 全维度 70% 减伤 + 33% 免死 | `dimensional_will` | 部分实现 | CurioEvents:70-79 仅 15% 免死 / 120s 冷却，无 70% 减伤 |
| 26 | 末日勋章 | 主世界亚波伦掉落，Tetra 镶嵌材料 | `doom_medal` | 已实现 | RevelationLegacyItems:235 + tetra socket 数据 |
| 27 | 天启七印 | 7 耐久；下界亚波伦掉落；专家下界仪式材料 | `revelation` | 已实现 | ApollyonEvents:56-62 掉落；lang:233 |
| 28 | 恶蝗蛰针 | 护甲/附魔穿透；长按右键 1s 自刺，永久提升一项属性，限 14 次 | `the_needle` | 部分实现 | 仅 TheNeedleItem + CurioEvents“+10% 伤害 / +5% 攻速”；穿透与 14 次逻辑未实现，lang `real_desc*`/`desc0` 为孤立键 |
| 29 | 黑曜石之魂 | +5% 灵魂窃取 / +10% 灵魂返还 / 提高头颅等掉落 | `soul_of_obsidian` | 已实现 | CurioEvents:118 起（基础部分） |
| 30 | 黄金魔翎 | 使用时移动速度 +400% | `gold_feather` | 已实现 | RevelationCurios:106-117 |
| 31 | 凝胶护符 | 免疫一次致死摔落并召唤史莱姆 | `amulet_of_slime` | 已实现 | CurioEvents:47-64 |
| 32 | 冰符咒 | 免疫冻结 | `ice_charm` | 已实现 | CurioEvents:133-135 |
| 33 | 教主圣冠 / 教主长袍 | 同戴触发弓蓄力齐射；粒子/音效 | `apollyon_hat` / `apollyon_robe` | 已实现 | CurioEvents（hat/robe 分支）；BowOfRevelationItem |
| 34 | 教主权杖 | 资料页无描述 | `apollyon_staff` | 资料不足 | 无法判定 |
| 35 | 饰品储存水晶 | 亚波伦夺取饰品后掉落，Shift+右键取出 | `curios_storage_crystal` | 部分实现 | CuriosStorageCrystalItem 实现了存取；但**没有亚波伦夺取饰品的逻辑**（mixin 内无 curio/steal），因此无掉落来源 |
| 36 | 终末启示之语 / 神秘碎片 / 终末之环 | 长按右键灰屏、谜题链、晋升之环之上的最终饰品 | `puzzle_item` / `mystery_fragment` / `halo_of_the_end` | 已实现 | TheEndPuzzleItems、TerminalCraftIngredient、OdamaneHaloItem |
| 37 | 末影守望者（WIP）/ 破损的末影守望者 | 25 伤害 / 0.5 速度；末影之刃低耐久击杀 35% 得破损 | `ender_keeper_sword` / `broken_ender_keeper` | 已实现 | RevelationLegacyItems:123-126 |
| 38 | 寒寂之花 | 冰霜系法器 | `frostbloom_staff` | 已实现 | RevelationLegacyItems:244 |
| 39 | 音乐唱片 ×4 | 4 张 BGM 唱片 | `disc_*` ×4 | 已实现 | jukebox_song 4 个 json；ModSounds |

### 2.2 生物与 Boss

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 40 | 亚波伦生成 | 安息仪式召唤；下界需先杀一次主世界；用仪式召唤使徒时 1% 替换 | `summon_apollyon` + SummonApostleMixin + 配置 | 已实现 | ModEntityTypes:21；SummonApostleMixin:27-40；ApollyonConfig:21-46 |
| 41 | 亚波伦属性 | 666 HP / 12 甲 / 6 韧性 / 75% 击退抗性 / 0.35 移速 / 箭伤 35-41 | ApostleApollyonMixin 属性重置 | 已实现 | ApostleApollyonMixin:158-175 |
| 42 | 免疫与限伤 | 免坠落/火焰/岩浆，困难 85% 魔法抗性，可岩浆行走，单次 ≤20 | ApollyonEvents + mixin | 部分实现 | 限伤与免伤在 ApollyonEvents:65-110；85% 魔法抗性与岩浆行走未核到 |
| 43 | 14 称号轮换 | 每约 7% 血量换称号，不同称号不同增益 | `revelation$titleNumber` | 已实现 | ApostleApollyonMixin:447-505 |
| 44 | 半血转阶段 | 无敌 + 回满 + 黑雾推离 | mixin 称号分支 | 已实现 | ApostleApollyonMixin:213-260 |
| 45 | 攻击组合 / 传送 | 召唤猪灵、炎爆、黑曜石柱、燃烧龙卷、受击/施法结束传送 | mixin 招式分支 | 部分实现 | 有对应分支；逐招数值与触发频率未逐条核 |
| 46 | 机枪箭 | 仅下界；持续 25s，冷却 80s；无视无敌帧 | ApollyonDeathArrowGoal | 部分实现 | cast 100t / interval 1600t（与 25s 持续不符）；有无视无敌帧未核 |
| 47 | 下界死亡结界 | 34×34×34、560t、33 种伤害类型、禁移动/禁治疗、有人则永续、有玩家击杀则 7% 复活 | DeathPerformance | 部分实现 | 半径 17（=34 格）、560t、暂停判定、7% 复活均在；伤害只用 `indirectMagic` 单类型，未见禁移动/禁疗 |
| 48 | 下界血雨 | 二阶段血雨 + 雷暴 | PlayerApollyonMixin | 部分实现 | 雷暴 6000t + 下界流星已实现；“血雨”粒子/伤害未核到 |
| 49 | 死亡掉落与经验 | 主世界：晋升之环、末日勋章、唱片、不洁之血、10000 经验；下界：下界合金等、七印、恶蝗蛰针、1200000 经验 | 代码掉落 + 经验覆写 | 已实现 | ApostleApollyonMixin（经验 10000 / 1200000）；ApollyonEvents:56-62（七印掉落） |
| 50 | 夺取饰品 | 末日终结夺取饰品，未夺取则不掉水晶 | **无实现** | 未实现 | 全项目 mixin 无 curio/steal 匹配 |
| 51 | 使徒仆从 | 玩家方使徒 | `apostle_servant` | 已实现 | ModEntityTypes:55 |
| 52 | 凋灵仆从 | 黑曜石柱召唤的敌对凋灵仆从 | `wither_servant` | 已实现 | ModEntityTypes:38 |
| 53 | 幻翼仆从 | 召唤物 | `phantom_servant` | 已实现 | ModEntityTypes:30 |
| 54 | 寒冰隐士 | 霜眠之庭 Boss，掉寒寂之心 ×2 + 唱片 | `ice_hermit` + Boss AI + 掉落表 | 已实现 | IceHermitEntity；loot_table/entities/ice_hermit.json；IceHermitMusicHandler |

### 2.3 结构与维度

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 55 | 绯红教堂 | 下界基岩层上方，13 个固定坐标（666 系列） | `church` + 自定义 placement | 已实现 | ChurchPlacement（CANDIDATES + BOTTOM_Y）；structure_set/church.json 用 `church_placement` |
| 56 | 教堂战利品 / 陷阱 | 大量刷怪笼、术士腰带、炼狱魔典、晋升硬糖、寂灭之星、神锻卷轴、嗅探兽蛋 | `loot_table/chests/church_*` 系列 | 已实现 | 20+ church_* 战利品表 + church_placement |
| 57 | 霜眠之庭 | 主世界结构，Boss + 宝箱 | `frostyard` | 已实现 | structure_set/frostyard.json；FrostyardPiece |

### 2.4 法术与效果

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 58 | 破妄 | 每级减少目标 0.1s 无敌帧，最高 X | `reality_piercer` 附魔 + 事件 | 已实现 | enchantment/reality_piercer.json；RealityPiercerEvents |
| 59 | 寂灭 | I-IV 逐级凋零/半血上限/真伤/百分比流失，死亡召凋灵骷髅 | 效果 + 聚晶 + 实体 | 已实现 | wither_quietus_focus、quietus_virtual_entity、寂灭效果注册 |

### 2.5 仪式与合成

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 60 | 安息仪式召唤亚波伦 | 破碎之环为激活物，多祭品 | `recipe/summon_apollyon.json` | 已实现 | ritual_type `goety:summon` |
| 61 | 大师锻造仪式 | 熔岩锅 + 铁砧 + 锻造台 + 符文雕刻台 | `master_forge` 类型 | 已实现 | A4 实机；12 个原配方按平台限制改写为工作台（已知平台差异） |
| 62 | 专家下界 / 末地 / 天空 / 霜冻仪式 | 各系终期配方 | 对应 recipe json | 已实现 | the_end_ritual.json 等 |
| 63 | 巫术反应台合成 | 鞭类等合成 | 配方层 | 已实现 | data recipe |

### 2.6 进度

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 64 | 破灭神性 / 最后的审判日 / 末日之终 | 得破碎之环 / 召唤 / 击败亚波伦 | advancement json | 已实现 | advancement/ 26 个 json |
| 65 | 刹那永恒 / 三界合一 / 击堕命运之枪 | 做永恒怀表 / 得维度意志 / 得命运之矛头 | advancement json | 已实现 | 同上；`the_tip_of_the_longinus` 已迁移 |

### 2.7 杂项 / 界面 / 多人

| # | 条目 | 公开资料怎么描述 | 移植版对应 | 判定 | 证据 |
|---|---|---|---|---|---|
| 66 | 亚波伦限伤 / 召唤概率配置 | 默认 20 限伤、1% 替换 | `ApollyonConfig` | 已实现 | ApollyonConfig:21-46 |
| 67 | BadOptimizations 冲突 | 同装会使徒无法击败 | 无检测 / 无兼容层 | 未实现 | 项目内无相关判断（属对外提示项，不影响内容） |
| 68 | 更好第一人称显示 Bug | 同装出现显示问题 | 无兼容层 | 未实现 | 项目内无相关判断 |
| 69 | Tetra 版本适配 | 2.1.7 前仅适配 6.3.0 及以下 | 6.13.0-port | 已实现 | A1 实机合成通过 |
| 70 | 多人 / 服务端 | 全维度时停、BGM、按玩家结算 | 时停服务端广播 + 客户端灰屏 | 部分实现 | TimeStopHandler/TimeStopStatePayload 已做端侧分离；未做专门多人验收 |

---

## 3. 公开资料与 jar 事实的冲突点

| 条目 | 公开资料 | 移植版代码事实 | 处理建议 |
|---|---|---|---|
| 永恒怀表时长 | 9s | `DURATION_TICKS = 300`（15s） | 以原作 1.20.1 jar 复核；若原作 180t，移植版需改 |
| 维度意志 | 70% 全维度减伤 + 33% 免死 | 15% 免死 / 120s，无减伤 | 疑似移植期自拟数值，建议按资料回改 |
| 恶蝗蛰针 | 护甲/附魔穿透 + 14 次永久属性 | 仅 +10% 伤害 / +5% 攻速 | lang 已有完整文案但无实现，属“文案先行、逻辑缺失” |
| 炼狱聚晶 | 独立聚晶，8×8×8 结界 | 无该 id，仅 `revelation_focus` 提供同类结界 | 需确认原作是否两件并存；若并存则补注册与配方 |
| 亚波伦死亡结界 | 33 种伤害类型 | 仅 `indirectMagic` | 以 jar 为准时需确认原作是否真的遍历 33 类 |

---

## 4. 最值得注意的缺口（按影响排序）

1. **维度意志数值与资料不符**（免死 15% vs 33%，缺 70% 减伤）——玩家可感知的强度差异，且是终末之环前置。
2. **恶蝗蛰针只落地了“伪针”效果**：穿透与 14 次永久属性未实现，语言文件已有完整描述，属明显半成品。
3. **亚波伦不夺取饰品**：`curios_storage_crystal` 有完整存取实现，却没有来源；末日终结缺少这一惩罚机制。
4. **炼狱聚晶未注册**：缺少独立 id 与“专家下界仪式”配方；现有 `revelation_focus` 只能算同类效果，不能替代条目。
5. **至冷晶核未注册**：寒寂之心 → 至冷晶核 → 绝对零度聚晶的链路断了一环。
6. **永恒怀表时长 300t vs 资料 9s**：需按原作 jar 定值，避免“手感过强”。
7. **亚波伦死亡结界判定偏简化**：单一伤害类型、无禁移动/禁疗，困难难度下压迫感弱于资料描述。
8. **机枪箭节奏与资料不符**：100t 蓄力 / 1600t 冷却，而资料是持续 25s、冷却 80s；下界 Boss 的远程压制明显偏弱。
9. **巫术反应台炮塔模式未核到自动施法路径**：领域 10 个组合码已实现，但“范围内自动施法 + 扣所有者灵魂”需补验证。
10. **两个外部兼容注意事项（BadOptimizations / 更好第一人称）没有任何检测或提示**：不属内容缺口，但会让玩家把崩溃/显示问题归因到本模组。

---

## 5. 建议的修复顺序（待确认后执行）

1. 先按原作 1.20.1 jar 核对 4 个数值类冲突（永恒怀表 180/300t、维度意志、恶蝗蛰针、机枪箭 500/1600t），确定“以谁为准”。
2. 补 `the_needle` 真实效果（穿透 + 14 次属性）与 `curios_storage_crystal` 的夺取来源（Apollyon 夺取逻辑）。
3. 补 `infernal_focus`、`至冷晶核` 两个注册与配方链。
4. 亚波伦死亡结界补齐伤害类型与禁移动/禁疗，按原作语义实现。
5. 反应台炮塔模式做一次实机验证，确认“自动施法 + 灵魂扣除”。

> 以上均为只读核对结论；未修改任何代码或数据。

# 模型审计实机验证（2026-11-10）

对应文档：`_compare/model_audit_20261110.md` §11 抽样清单。
本轮只做验证，**未修改任何资源、模型、代码**。

## 0. 环境与方法

| 项 | 值 |
| --- | --- |
| 客户端 | Minecraft 1.21.1 + NeoForge，实例 `C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge-1.0` |
| 模组 | `goety-3.2.1-1.21.1.jar`、`goety-revelation-0.1.0.jar`（构建时间 2026-11-10 15:39:35，晚于全部源码修改时间）、Curios 9.5.1、EpicFight 21.17.3.1 等 |
| 光影 | Iris `enableShaders=true` 但 `shaderPack=` 为空 → **未启用光影包**，排除光影导致的渲染异常 |
| 存档 | `新的世界` 复制为 `quicktest`（`allowCommands=1`，创造模式），单人 quickPlay 进入 |
| 场地 | `/tp @s 0 120 0`，白色混凝土平台 y=119（`/fill -10 119 -10 10 119 10`），`/time set noon`、`/gamerule doDaylightCycle false`、`/weather clear` |
| 操作方式 | 聊天栏命令（`/item replace`、`/curios`、`/data merge block`、`/summon`、`/kill`）+ F5 切换视角 + 窗口截图（客户端 854×480） |
| 截图目录 | `_compare/ingame_20261110/` |

**统一机位**：除注明外，玩家位于 `(0.5, 120, 0.5)`（脚踩 y=120 平台面），视线 yaw=0（朝 +Z/南）、pitch≈0，第三人称与第一人称切换用 F5。
**反证方法**：所有"不可见"项均在同一帧内放置原版物品/实体（钻石头盔、掉落物、盔甲架、冰霜隐士）作为渲染正常的对照。

**已确认的环境限制**：本客户端第一人称**不渲染手臂**——空手、无甲时同样没有手臂（`_42_noarmor_fp.png`），手持羊毛时也只有物品没有手（`_53_fp_wool.png`）。因此所有"第一人称手臂/袖套"项均无法观察，只能用第三人称正/背面替代。

---

## 1. 蜘蛛系护甲（`spider_armor` 四件套）

- 穿戴确认：`/item replace entity @s armor.head|chest|legs|feet with goety_revelation:spider_*`，`_13_spider_equip_check.png` 中 `LEGS_OK`、`FEET_OK` 回显；`_14/_15` 显示"已用[蜘蛛头盔]/[蜘蛛胸甲]替换 Dev 的槽位"。
- 截图：第三人称背 `_30_spider_back.png`、第三人称正 `_31_spider_front.png`；放大 `_30c_spider_back_zoom.png`、`_31c_spider_front_zoom.png`。
- 反证基准（同机位、无甲）：`_40_noarmor_back.png`、`_41_noarmor_front.png`，放大 `_40c/_41c`。

实机现象（与无甲基准逐处对比）：
- **头盔**：头顶上方悬浮一条约 1 像素厚的横板（宽度接近头宽），右侧另有小段竖片；面部、后脑、两侧完全裸露（无甲基准中头部为完整皮肤/头发）。
- **胸甲**：躯干几乎无覆盖，仅腰部右侧出现一小块紫色贴图；正面看仍直接看到皮肤绿衣。
- **腿甲/靴**：与无甲基准几乎无差别（仅有极少量暗色像素）。
- **几何**：没有任何尖刺、护肩、法师帽等专属几何，全部走原版 4 件套方块模型。

结论：**坐实**。实际表现不是"整张贴图错位成花图"，而是 128×128 贴图被 64×32 UV 采样后，只有极少数像素落在护甲 UV 有效区，其余部分透明 → 呈现为头顶悬浮横板 + 腰部残片；尖刺/法师帽几何缺失同时坐实。
第一人称袖套：**无法判定**（环境限制，见 §0）。

## 2. 蜘蛛暗法师套（`spider_darkmage_armor` 四件套）

- 截图：`_50_spiderdm_back.png`、`_51_spiderdm_front.png`、`_52_spiderdm_fp.png`；放大 `_50c/_51c`。
- 现象：
  - 头顶同样只有一条悬浮横板（暗绿色），右侧一小段竖片；
  - 胸前出现一条弧形"项圈"平面（位置明显不对，应属胸甲采样错位）；
  - 脚边地面附近悬浮数枚绿色碎块（错位的护甲面片）；
  - 无法师帽、无袍摆、无任何专属几何。
- 结论：**坐实**（UV 错位 + 几何缺失）。第一人称袖套无法判定。

## 3. 亚波伦帽 / 袍

| 用例 | 命令 | 截图 |
| --- | --- | --- |
| 仅帽（curio head） | `/curios replace head 0 @s with goety_revelation:apollyon_hat` | `_60_apollyonhat_back.png`、`_61_apollyonhat_front.png` |
| 仅袍（curio body） | `/curios replace body 0 @s with goety_revelation:apollyon_robe` | `_62_apollyonrobe_front.png` |
| 帽 + 袍 | 同上两条 | `_63_apollyon_both_front.png` |
| 反证 | 帽子仍在 curio head，另戴原版钻石头盔 | `_64_apollyon_plus_diamondhelmet.png` |

- 三种穿戴下均**没有任何帽子/袍子几何**；聊天栏确认"已替换 Dev 的 head/body 槽位"，并可见装备粒子，证明物品确实生效。
- 反证帧中钻石头盔清晰可见、位置正确，同帧帽子仍不可见 → 排除视角/渲染设置问题。
- 结论：**坐实**（完全不可见）。

## 4. 符文反应堆插入物

- 命令：`/setblock 0 120 3 goety_revelation:rune_reactor`，再
  `/data merge block 0 120 3 {InsertItem:{id:"goety:totem_of_souls",count:1}}`。
- 数据确认：`_70c_reactor_get.png` 聊天栏回显 `{count:1, id:"goety:totem_of_souls"}`，说明物品已写入方块实体。
- 画面：`_70b_reactor_insert.png` — 反应堆方块本身正常渲染（紫色符文方块），**方块上方没有任何插入物**。
- 反证：`_71_reactor_control.png` — 同场景、同一机位在反应堆左右各召唤一个掉落物（钻石剑、钻石），均正常悬浮显示。
- 结论：**坐实**（BlockEntityRenderer 缺失，数据存在但不渲染）。

## 5. 末影守卫剑（`ender_keeper_sword`）

- 第三人称（背）：`_82_keeper_back.png`；第三人称（正）：`_84_keeper_front.png`、`_86_keeper_third_front_clean.png`。
- 同机位原版铁剑参照：`_83_iron_back.png`、`_85_iron_front.png`。
- 第一人称：`_80_keeper_fp.png`、`_87_keeper_first_person_clean.png`；铁剑第一人称参照 `_81_iron_fp.png`。

现象：
- **第一人称**：剑体被极度放大，呈竖直紫色长柱，从画面底部一直延伸到顶部并**上下都超出画面**（高度 > 480px）；同一机位的铁剑第一人称仅占右下角一小段（约 130px）。两者比例相差 4 倍以上，与"略小"完全不是一个量级。
- **第三人称**：角度、持握位置基本正常，剑体长度与铁剑接近（目测约 1.0–1.1 × 铁剑）。
- 按原作 display `thirdperson_righthand s=0.5`，同模型应约为铁剑的 1.7–2 倍；移植实际 `s=0.25`，恰好是原作的一半——实机"与铁剑接近、明显偏小"与 `0.25` 一致。

结论：
- display 缩放偏小（0.25 vs 0.5）：**坐实（间接）**（用铁剑作比例尺的量级一致）。
- 第一人称严重放大/变换错误：**坐实（新发现，静态审计未覆盖）**。

## 6. 终末之环（`halo_of_the_end`）

- 截图：背面 `_91_halo_back.png`、`_92_halo_back_b.png`；正面 `_93_halo_front.png`。
- 放大：`_91d_halo_zoom4.png`、`_93d_halo_zoom4.png`、`_91c/_93c`。

现象：
- 佩戴（`/curios replace head 0 @s with goety_revelation:halo_of_the_end`）后，头顶后方出现一圈**金色/白色方块状碎片**，并未形成连续环；
- 碎片之间有明显空隙，呈断续弧线；正视时下半环被头部遮挡，右颊/颈部另有一簇红色碎片；
- 以头部 0.5 格宽 ≈ 60px 作比例尺（120px/格），头部上方金色碎片横向跨度约 109px ≈ 0.9 格，连同两侧可见部分整体约 1.2–1.5 格；而代码设定 `HALF_SIZE=1.72`（3.44 格宽）——实测可见环径约为设定的 1/3；
- 三层平面（central/caps/sides）叠加处能看到重复/错位碎片。

结论：**坐实**（分层平面拼接出现缝隙与错位，且实际可见尺寸远小于设定）。

## 7. 整组缺失项

### 7a. 升天光环佩戴时聚晶外观（`owner_halo_state`）

- 用例：`/curios replace head 0 @s with goety_revelation:ascension_halo` + `/item replace entity @s weapon.mainhand with goety:fireball_focus`
- 截图：佩戴 `_106_halostate_fp2.png`；摘除后同机位 `_107_nohalo_fp2.png`（第一人称，物品占画面右下角）
- 像素对比：手持物区域差异 792/65520（1.2%，来自背景云与聊天栏），物品轮廓/贴图完全一致。
- 附带观察：佩戴时头顶出现一块旋转的**白色平板**（`_100d_ascension_zoom4.png`，带少量粉色纹样与镂空），并非环状光环——该物品自身的渲染也存在问题。
- 结论：**坐实**（佩戴光环不改变聚晶外观；移植未实现该属性/覆盖模型）。

### 7b. 幽魂暗法师头盔帽檐（`spectre_darkmage_helmet`）

- 截图：`_110_spectre_back.png`、`_111_spectre_front.png`
- 现象：紫色兜帽贴图正确、无花图；几何为原版盒状头盔（顶部两侧尖角来自贴图绘制），**没有原作的宽帽檐**。
- 结论：**坐实**（帽檐几何缺失）。

### 7c. 冰锥（`hermit_ice_spike`）

- 截图：`_140_icespike_close.png`、`_141_icespike_close_b.png`（准星指向时 Jade 显示"寒冰尖刺 goety_revelation"）；侧视放大 `_122c_icespike_zoom.png`
- 现象：投射物显示为**蓝冰物品的小立方体图标**（ThrownItemRenderer 默认物品），没有立体冰刺几何；侧视时是一块极薄的平面。
- 结论：**坐实**。

### 7d. 冰雹云（`hermit_hail_cloud`）

- 召唤需带 Owner（否则首刻自毁）：先召唤冰霜隐士，读取其 UUID `[I;-877919442,-1993653408,-1537580665,-1496799108]`（`_123_hermit_uuid.png`），再
  `/summon goety_revelation:hermit_hail_cloud 4 123 6 {Owner:[I;...]}`
- 截图：`_124_hailcloud.png`、`_125_hailcloud_b.png`
- 现象：云体**完全不渲染**，仅在其覆盖范围出现白色雪粒子；同屏冰霜隐士（蓝色人形，带 Boss 血条）、盔甲架、掉落物均正常显示。
- 结论：**坐实**（NoopRenderer，仅粒子）。

### 7e. 传送标记（`teleport_entity`）

- 召唤：`/summon goety_revelation:teleport_entity -2.5 120.05 5 {ReactorPos:[I;0,120,3]}`（反应堆方块实体存在）
- 截图：
  - `_127_teleport_check2.png`：实体存活（`TP_STILL`），并在其正下方召唤盔甲架作位置参照——地面没有光环；
  - `_129_teleport_air2.png`：实体悬浮在准星处，Jade 显示"传送标记 goety_revelation"，画面中**没有任何几何**。
- 结论：**坐实**（实体存在且可被选中，但渲染完全不可见）。

## 8. 对照项（天启锭 / 维度意志 / 神秘碎片四变体）

- 手持：`_130_apocalyptium_ingot_fp.png`、`_131_dimensional_will_fp.png`、`_132~_135_fragment_v0~v3.png`
- 快捷栏图标：`_137_hotbar.png`、放大 `_137c_hotbar_zoom.png`（槽位 0–5：天启锭金色锭、维度意志深色六边形、神秘碎片四变体四种不同粉色裂片）
- 现象：6 件物品均正常显示，四个变体图标互不相同（与 `custom_model_data 0..3` 一一对应）。
- 结论：维持静态审计判定——**已是原作形态**（贴图 MD5 与模型 JSON 均与原作一致，实机显示无异常）。

---

## 9. 汇总表

| # | 抽样项 | 静态审计判定 | 实机结论 | 截图文件（`_compare/ingame_20261110/`） |
| --- | --- | --- | --- | --- |
| 1 | 蜘蛛护甲四件套 | 128×128 贴图按 64×32 UV 采样，必花图；无专属几何 | **坐实**（头顶悬浮横板 + 腰部残片；无尖刺/法师帽） | `_30_spider_back.png`、`_31_spider_front.png`、`_30c/_31c`、`_40/_41`（无甲基准） |
| 2 | 蜘蛛暗法师套 | 同上 | **坐实**（横板 + 胸前弧面 + 脚边碎块；无法师帽/袍） | `_50_spiderdm_back.png`、`_51_spiderdm_front.png`、`_50c/_51c` |
| 3 | 蜘蛛系第一人称袖套 | — | **无法判定**（客户端不渲染第一人称手臂） | `_42_noarmor_fp.png`、`_53_fp_wool.png`（反证） |
| 4 | 亚波伦帽/袍（单独+组合） | 无模型/渲染器，穿上不可见 | **坐实**（三种组合全不可见；钻石头盔反证正常） | `_60`、`_61`、`_62`、`_63`、`_64` |
| 5 | 反应堆插入物 | 无 BER，插入物不显示 | **坐实**（NBT 已写入，上方无物；掉落物反证正常） | `_70b`、`_70c`、`_71` |
| 6 | 末影守卫剑 display 0.5→0.25 | 第三人称/第一人称缩放均为原作一半 | **坐实（间接）**（第三人称≈1.0× 铁剑，偏小一半） | `_84`、`_86`、`_85`、`_82`、`_83` |
| 7 | 末影守卫剑第一人称 | 静态审计仅判断缩放 | **坐实（新问题）**：第一人称剑体巨大、竖直贯穿画面 | `_80`、`_87`、`_81`（铁剑对照） |
| 8 | 终末之环分层渲染 | 3 层平面替代原作 3D 骨架 | **坐实**（断环、碎片间隙、红色碎片糊脸、可见环径约设定的 1/3） | `_91`、`_92`、`_93`、`_91d`、`_93d` |
| 9 | 升天光环→聚晶外观 | 无 `owner_halo_state` 属性与覆盖模型 | **坐实**（佩戴前后手持物像素一致） | `_106`、`_107`、`_100d` |
| 10 | 幽魂暗法师头盔帽檐 | 移植用原版头盔，缺专属帽檐 | **坐实**（无宽帽檐，贴图正常） | `_110`、`_111` |
| 11 | 冰锥投射物 | 原作 3D 冰刺 → 移植 ThrownItemRenderer | **坐实**（显示为蓝冰小方块图标） | `_140`、`_141`、`_122c` |
| 12 | 冰雹云 | 原作 TrapRenderer → 移植 NoopRenderer | **坐实**（云体不可见，仅雪粒子；隐士/盔甲架反证正常） | `_124`、`_125`、`_123` |
| 13 | 传送标记 | 原作 TeleportEntityModel → 移植程序化圆环 | **坐实（推翻"圆环可见"）**：实体存在但完全不可见 | `_127`、`_129` |
| 14 | 对照：天启锭/维度意志/碎片四变体 | 已是原作形态 | **维持**（均正常，四变体互不相同） | `_130`、`_131`、`_132~_135`、`_137c` |

---

## 10. 说明与限制

1. **第一人称手臂**：客户端（含 EpicFight 等）第一人称不渲染手臂，空手无甲时也没有手，故"袖套/护臂"类观察只能用第三人称正/背面代替，第一人称项标为"无法判定"。
2. **窗口分辨率**：854×480，部分细节使用最近邻 3–4 倍放大图（`*c`/`*d` 后缀）辅助判读。
3. **冰雹云**：无 Owner 时会在生成当刻自毁，本报告使用冰霜隐士 UUID 作为 Owner 使其存活后再截图。
4. **传送标记**：为排除"实体根本没生成"，额外用 `/execute if entity ... run say TP_STILL` 验证存活，并用同位置盔甲架做位置参照。
5. 全程只使用游戏内命令与截图，**未修改任何模组资源、模型 JSON、贴图或代码**；`quicktest` 存档为 `新的世界` 的副本，原存档未改动。

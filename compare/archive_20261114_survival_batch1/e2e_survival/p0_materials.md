# P0 生存材料来源核查（只读）

日期：2026-11-13　实例：`1.21.1-NeoForge_21.1.265`（14 mod）　方法：只读 jar / 数据文件，未启动游戏。

| 材料 | 生存来源 | 判定 | 证据 |
|---|---|---|---|
| `goety_revelation:the_tip_of_the_longinus` | 无配方、无战利品表、无仪式引用；仅出现在创造模式标签页 | **仅创造** ❌ | `RevelationLegacyItems.java:178`；`ModCreativeTabs.java:70`；全 `src/main` 检索仅被 `schematics_longinus` / `aeglos_0/1/2` 作为原料引用 |
| `goety_revelation:the_tip_of_the_aeglos` | 合成产物（aeglos_0/1/2） | 产物 | `recipe/aeglos_*.json` |
| `goety_revelation:apocalyptium_ingot` | Goety 仪式 `craft`，`craftType=master_forge`，`soulCost=500`，10s，激活物 `ascension_halo`，8×`goety:dark_ingot` → 9 锭 | 仪式可得 ⚠️（见下行） | `recipe/apocalyptium_ingot.json` |
| `goety_revelation:ascension_halo` | 无生产者配方、无战利品、仅作为激活物被引用 | **仅创造** ⚠️（阻断 apocalyptium 链） | 全 `data/**` 检索仅 `apocalyptium_ingot` / `broken_halo3` / `summon_apostle_servant` / `the_end_ritual` 以激活物引用 |
| `enigmaticlegacyplus:evil_ingot` | EL+ `cursed_shaped`：4×`evil_essence` + 4×`ghast_tear` + `netherite_ingot` | 可合成 ✔ | `recipe/evil_ingot.json` |
| `enigmaticlegacyplus:evil_essence` | 手册描述其与凋灵灵魂相关（「下界之星乃是凋灵物理身体的核心…」），代码/战利品表无显式条目 → 推断凋灵掉落 | 待实机确认 ⚠️ | `lang/zh_cn.json` book 条目 |
| `enigmaticlegacyplus:astral_dust` | 末地战利品（`loot_table/chests/end_simple_addon`、`entities/addon/shulker_addon`）+ `astral_dust_sack` 方块掉落 9 | 可自然获得 ✔ | 上述 loot_table 文件 |
| `enigmaticlegacyplus:abyssal_heart` | 进度描述「击杀末影龙并获得深渊之心」；无配方生产者 | 末影龙掉落 ✔ | `lang/zh_cn.json` advancement desc |
| `enigmaticlegacyplus:cosmic_heart` | 合成：4×`astral_dust` + `nether_star` + `heart_of_the_sea` + 2×`blaze_powder` + `ender_eye` | 可合成 ✔ | `recipe/cosmic_heart.json` |
| `goety_revelation:revelation` | 击杀下界亚波伦（Apollyon）掉落，全局仅一次（`DefeatApollyonState.isDropped`） | 可自然获得 ✔ | `ApollyonEvents.java:77-85` |
| `minecraft:paper` / 染料 / 墨囊 / 羽毛 / 附魔书 | 原版 | 可自然获得 ✔ | — |

## 结论

1. **Tetra 六配方在纯生存中不可达**：`schematics_longinus`、`aeglos_0/1/2`、`schematics_aeglos` 都依赖 `the_tip_of_the_longinus`（仅创造）；`treatise_apocalyptium_ingot` 依赖的 `apocalyptium_ingot` 仪式需要 `ascension_halo`（无生产来源）。
2. 其余启示录材料（邪恶锭、星尘、寰宇之心、深渊之心、`revelation`）在生存中有明确来源，链路成立。
3. 对走查计划的影响：C6（Tetra 生存复跑）维持「给材料验机制」；不新增阻塞。建议在报告 13.12 追加一句「仅创造可复现」限制，待人工确认是否属于原版设计（需人工）。

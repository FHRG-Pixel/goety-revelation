# W1 Mixin 注入验证 · 修复 jar 复跑记录

> 复跑对象：`/trae/shared/agv2_08f65e08dca56abfaa5ac61511b77b84f7330bc3/fix-enumext-20261218/goety-revelation-0.1.0.jar`
>
> 校验结果：`16,341,836` 字节；SHA-256 `32779cb919fe61c8b7418e1300a01fa46973898e5c6c167987f05dbb00eb363f`；条目 `1726`。与用户给定值一致后，才复制到测试服务端 `run_fixed/mods/` 与 `run_fixed_tetra/mods/`。
>
> 运行形态：云端无头专用服务器；`forgeserverdev` 启动目标；模组本体以**最终 jar 放到 classpath** 的方式加载（不是 `build/classes` 源码目录），启动参数从 Gradle 生成的 server 命令改写：移除 `build/classes/java/main`、`build/resources/main` 与 `-Dfml.modFolders`，把固定 jar 加入 `-cp`。Goety 3.2.3、Curios 9.5.1 保持原运行依赖；Tetra 复跑额外加入 Tetra 6.13.0-port.1 与 mutil 7.0.0-pre.0。
>
> 未修改模组代码与资源；未执行 `/give`、`/setblock`、`/summon`、`/damage`；未改存档。

## 结论

**W1 的启动与注入门禁通过。**

- 两次运行均到 `Done`，`must be prefixed with the mod ID` / `Enum constant name` / 两条旧枚举名计数均为 **0**。
- `goetyrevelation.mixins.json` 均显示 `Preparing ... (76)`，即 59 common + 17 client。
- 未装 Tetra：common **50/59** 应用（51 次 application；`ChunkWriteProtectionMixin` 对 `LevelChunk`/`ProtoChunk` 各一次），未应用 9 条 = 5 条运行期懒加载 + 4 条 Tetra 按设计跳过。
- 装 Tetra + mutil：common **54/59** 应用（55 次 application），Tetra **4/4** 应用；剩余 5 条均为运行期懒加载类。
- 两次运行均 **0 条** `InvalidInjectionException` / `MixinApplyError` / `MixinTransformerError` / `NoSuchMethodError` / `InjectionError`，也没有目标类缺失导致的注入失败。
- client **0/17** 应用；专用服务器不加载 client 配置，17 条仍单列标注“需客户端实机”。

**未收口项**：工单 W1 要求的 3 条服务端行为探针本轮没有执行。原因是遵守“不要用改存档/作弊方式强行触发”的约束，没有用 `/summon`、`/damage` 去构造探针场景；因此 W1 状态应写成：**W1-A（启动/注入/可选矩阵）通过；W1-B（服务端行为探针）待补**，不能把整项 W1 标成完全通过。

## 启动与枚举错误

| 运行 | Done | 枚举前缀错误 | 旧名 `goety_revelation_gr_*` | 新名错误 |
|---|---|---|---|---|
| base（无 Tetra） | `Done (9.138s)` | 0 | 0 | 0 |
| tetra（Tetra + mutil） | `Done (11.866s)` | 0 | 0 | 0 |

- 修复后的 jar 内 `META-INF/enumextensions.json` 已改为 `goetyrevelation_gr_spectre` / `goetyrevelation_gr_spider`，与 mod id `goetyrevelation` 一致。
- 日志中不再出现 `Error during pre-loading phase: Enum constant name ... must be prefixed with the mod ID`。
- 两轮 `Mod List` 均包含 `Goety Revelation 0.1.0 (goetyrevelation)`；Tetra 轮额外包含 `Tetra 1.21.1-6.13.0-port.1` 与 `mutil 7.0.0-pre.0`。

## Mixin 应用统计

| 运行 | common 配置 | common 实际应用 | application 次数 | client 实际应用 | 未应用 common |
|---|---:|---:|---:|---:|---:|
| base（无 Tetra） | 59 | **50** | 51 | 0/17 | 9 |
| tetra（Tetra + mutil） | 59 | **54** | 55 | 0/17 | 5 |

说明：

- `ChunkWriteProtectionMixin` 同时注入 `LevelChunk` 与 `ProtoChunk`，所以 application 次数比 unique 数多 1。
- base 与 tetra 的 50/54 条逐条清单见 `w1_fixed_20261218T2344_base_mixin_coverage.txt`、`w1_fixed_20261218T2344_tetra_mixin_coverage.txt`。
- 17 条 client Mixin 在两轮中均未出现；它们只能在客户端启动时加载。

## 启动后仍未加载的 common Mixin（Tetra 轮，5 条）

| Mixin | 目标类 | 未加载原因 | 可行触发方式 |
|---|---|---|---|
| `SculkSensorVibrationUserMixin` | `SculkSensorBlockEntity$VibrationUser` | 非静态内部类，只有创建幽匿感测体 BlockEntity 才加载；启动/出生区没有该方块实体 | 正常探索深暗之域/远古城市，加载含幽匿感测体的区块并靠近；不要 `/setblock` 强造 |
| `CalibratedSculkSensorVibrationUserMixin` | `CalibratedSculkSensorBlockEntity$VibrationUser` | 校频感测体只出现在远古城市红石室等结构，启动时不存在 | 正常探索远古城市并靠近校频感测体；或加载已生成该方块的区块 |
| `SculkShriekerVibrationUserMixin` | `SculkShriekerBlockEntity$VibrationUser` | 尖啸体 BlockEntity 未在启动/出生区创建 | 正常探索深暗之域/远古城市，靠近幽匿尖啸体 |
| `SEHelperMixin` | `com.Polarice3.Goety.utils.SEHelper` | 只在灵魂能量读写路径调用；专用服务器无玩家、无施法/击杀时不加载 | 正常击杀生物获得灵魂、施放耗魂法术、使用灵魂能量物品；玩家登录同步灵魂 UI 也可能触发 |
| `BrewEffectsMixin` | `com.Polarice3.Goety.common.effects.brew.BrewEffects` | 只在酿造/坩埚查询效果与容量时加载 | 正常使用 Goety 坩埚/酿造台，放入 `goety:unholy_blood` 或任意酿造材料；客户端打开 Patchouli 酿造页也会查询 |

未装 Tetra 时的另外 4 条：

```text
tetra.TetraHammerBaseBlockMixin
tetra.TetraHammerBaseBlockEntityMixin
tetra.TetraModularItemMixin
tetra.TetraItemStackMixin
```

这 4 条不是注入失败，而是 `GoetyRevelationMixinPlugin.shouldApplyMixin()` 在 Tetra 未安装时按设计跳过；补上 Tetra + mutil 后 4/4 全部应用，说明可选矩阵符合预期，没有硬造条件。

## client 17 条（仍单列，需客户端实机）

```text
BossBarApollyonMixin
ApostleRendererMixin
HuskServantRendererMixin
InfernoRendererMixin
MalghastRendererMixin
EntityRenderDispatcherMixin
ApostleModelMixin
ApostleGlowLayerMixin
ClientEventsApollyonMixin
ApollyonNameFontMixin
DisplayItemRendererMixin
CompositeRenderTypeStateAccessor
CompositeStateTextureAccessor
EmptyTextureStateAccessor
PostChainAccessor
epicfight.WearableItemLayerMixin
patchouli.BookContentResourceListenerLoaderMixin
```

专用服务器不加载 client 配置，因此这 17 条既没有应用也没有失败；必须由客户端实机（W3/W5/W6/W7）验证。

## 对 W2 的影响（重要）

W2 实测修正：组件序列化名既不是旧文档的 `goety_revelation:gr_spectre`，也不是枚举常量名 `goetyrevelation_gr_spectre`，而是 **`goetyrevelation:gr_spectre` / `goetyrevelation:gr_spider`**（mod id 命名空间 + 后缀）。

- `META-INF/enumextensions.json` 的 `name` 只作为枚举常量名（必须满足 `goetyrevelation_` 前缀）。
- `minecraft:rarity` 组件读数为 `goetyrevelation:gr_spectre` / `goetyrevelation:gr_spider`；已在 W2 做停服/重启回读。
- W2 执行与证据见 `compare/accept_20261218/w2_rarity/evidence/w2_20261218T2351_summary.md`；后续命令/数据包不要使用旧 ID，也不要把枚举常量名当组件 ID。

## 残留与清理

- 进程：两轮服务端均已通过控制台 `stop` 正常关闭；`tmux ls` 无会话；无残留 Java 进程。
- 测试世界与日志：
  - `/home/trae/reprotest/run_fixed/`：base 轮 `world/`、`logs/`、`.mixin.out/`、`config/`、`defaultconfigs/`、`mods/goety-revelation-0.1.0.jar`
  - `/home/trae/reprotest/run_fixed_tetra/`：Tetra 轮同样的世界/日志/导出目录
- 服务端 `run_fixed*/mods/` 中保存的是修复后 jar（哈希见上）；旧失败轮目录 `/home/trae/reprotest/run/` 仍保留，未覆盖其日志。
- 构建侧临时文件 `/home/trae/reprotest/build/moddev/minecraft_assets.properties` 仍用于跳过客户端资源下载；不属于模组产物。
- 未改动 `/workspace/goety-revelation-6am64o4m` 下的源码与资源；仅新增本证据目录。

## 证据文件

目录：`compare/accept_20261218/w1_mixin_rerun_20261218/evidence/`

| 文件 | 内容 |
|---|---|
| `w1_fixed_20261218T2344_base_latest.log` | base 轮完整服务端日志（无 Tetra） |
| `w1_fixed_20261218T2344_tetra_latest.log` | Tetra 轮完整服务端日志 |
| `w1_fixed_20261218T2344_base_console.log` | base 轮控制台输出 |
| `w1_fixed_20261218T2344_tetra_console.log` | Tetra 轮控制台输出 |
| `w1_fixed_20261218T2344_base_mixin_coverage.txt` | base 轮 59 common / 17 client 逐条应用清单 |
| `w1_fixed_20261218T2344_tetra_mixin_coverage.txt` | Tetra 轮逐条应用清单 |
| `w1_fixed_20261218T2344_remaining_common_mixins.md` | 5 条未加载项的原因与合法触发方式 |
| `w1_fixed_20261218T2344_mixin_export_files.txt` | 两轮 `.mixin.out` 导出类清单 |
| `w1_fixed_20261218T2344_mixin_errors.txt` | 两轮注入错误与枚举前缀扫描（均为 0） |
| `w1_fixed_20261218T2344_server_env.txt` | Java、jar 哈希、两轮 Mod List |
| `w1_fixed_20261218T2344_jar_enumextensions.json` | 修复后 jar 内枚举扩展原文 |
| `w1_fixed_20261218T2344_base_java_args.txt` | base 轮实际 java 参数（jar-on-classpath） |
| `w1_fixed_20261218T2344_tetra_java_args.txt` | Tetra 轮实际 java 参数 |
| `w1_fixed_20261218T2344_commands.txt` | 校验、启动、统计与停止命令 |

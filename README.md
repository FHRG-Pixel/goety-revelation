# Goety-Revelation：诡厄巫法·启示录 1.21.1 移植工程与工作记录

Goety 附属模组 **诡厄巫法：启示录（Goety Revelation）** 从 1.20.1 Forge（原作 2.3.6 / 2.3.5）移植到 1.21.1 NeoForge（移植版 0.1.0）的完整工程与过程记录，包含两部分：

1. **模组源码工程**：`src/`（Java 源码 + 资源）、Gradle 构建配置、NeoForge 模组元数据与 Mixin 配置。
2. **工作记录与测试数据**：差异分析报告、验收清单、实机取证截图 / 日志 / 数据转储 / 比对表格。

- 快照时间：2026-12-18
- 来源路径：`C:\Users\1\Documents\Goety-Revelation\`（筛选后重新组织为下列目录）
- 总量：**10513 个文件，约 1159 MB**

---

## 一、目录结构

```text
.
├─ README.md                     本索引
├─ .gitignore / .gitattributes   排除规则 / 换行与文本属性
├─ build.gradle                  NeoForge 构建脚本（依赖、sourceset、资源处理、打包）
├─ settings.gradle / gradle.properties
├─ gradlew / gradlew.bat         构建入口（wrapper 的 jar 未提交，见第五节）
├─ gradle/wrapper/gradle-wrapper.properties
├─ changelog.txt / LICENSE.txt
├─ src/                          模组源码工程（1368 个文件，22.2 MB）
│  ├─ main/java/com/goetyrevelation/   372 个 .java：entity / item / mixin / client / event …
│  ├─ main/resources/                  assets、data、META-INF、goetyrevelation.mixins.json
│  ├─ jei/java/…  jade/java/…          JEI / Jade 兼容 sourceset
├─ docs/                         主文档 8 篇 + client-test-screenshots/（A1 实测截图 45 张）
├─ screenshots/                  项目根目录下的实机截图 342 张（_shot_* / _a3_* / _p1_* 等）
├─ logs/                         根目录日志与命令/数据转储 251 个（.log / .txt）
├─ scripts/                      测试自动化脚本 149 个（.ps1 / .bat / .js）
└─ compare/                      _compare/ 下各测试批次，保留原始子目录结构
   ├─ full_diff_20261110/        全量数据对比
   ├─ full_content_audit_20261110.md   全量内容审计
   ├─ full_inventory_20261112/   全量清点报告
   ├─ verify_20261111 ~ verify_20261115/   分批次实机验证（文档 + 截图 + 日志）
   ├─ archive_20261114_batch2/ 、archive_20261114_survival_batch1/   验证批次归档
   ├─ e2e_playthrough_20261201/  生存模式端到端走查（E2E 观察记录 / 复测对照）
   ├─ dim_audit_20261201/        维度复审（工作记录 / 维度复审清单）
   ├─ full_retest_20261201/      2026-12-01 完整复测（数据报告 + 截图）
   ├─ autotest_20261202/         自动化用例批次
   ├─ regression_20261203/       实机回归（6+ 用例，含 debug 日志与截图）
   ├─ edge_20261203/             边界用例（维度切换 / 冰霜定身等）
   ├─ icefocus_20261203/         冰系法术专项
   ├─ tetra_effects_20261203/    Tetra 效果专项（12+ 用例）
   ├─ tabdiff/                   创造模式标签页差异（append_diff_report / append_acceptance）
   ├─ apollyon_nether_20261111/ 、apollyon_audit_20261111/   Apollyon BOSS 专项（含视频帧截图）
   ├─ ingame_20261110* ~ ingame_20261115/                   实机批次截图与日志
   ├─ docs-backup-* / docs-finalize-backup-* / *-backup/    文档历史快照（按时间留档）
   └─ _shots、lootorder_test、structures_20261111 …         其余专项证据材料
```

命名规则：目录后缀为批次日期（`YYYYMMDD`），`backup` 前缀/后缀的目录是当时的文档快照；每批内一般包含该批的 `.md` 记录、`.png` 截图与 `.log` 运行日志。

---

## 二、源码工程（src/ 与构建配置）

构建：NeoForge 1.21.1（`build.gradle` + `settings.gradle` + `gradle.properties`），`jei` / `jade` 两个兼容 sourceset；模组元数据 `src/main/resources/META-INF/neoforge.mods.toml`，Mixin 配置 `src/main/resources/goetyrevelation.mixins.json`。

**构建前置步骤（必做）**：打包前先补出两个空目录，否则产物会比基线少 306 B、SHA-256 不一致。

```bash
# Linux / macOS
mkdir -p src/main/resources/data/goety_revelation/loot_tables/blocks
```

```bat
:: Windows（cmd / PowerShell 均可，会自动创建中间目录）
mkdir src\main\resources\data\goety_revelation\loot_tables\blocks
```

原因：`loot_tables`（复数）是 1.20.1 目录命名，1.21.1 已改为单数 `loot_table`，这两个空文件夹只是原 Windows 工作区的历史遗留；`processResources` 会把空目录一并打成 zip 目录条目，而 **git 不保存空目录**，从仓库 clone 后不存在，产物就会少 `data/goety_revelation/loot_tables/` 与 `data/goety_revelation/loot_tables/blocks/` 两个条目（146 B + 160 B = 306 B）。补齐后 `gradlew build` 产物为 **16,341,842 B / SHA-256 `8B70610C8028020FB1977A2B6B6A450015E892DAB4EA3C39454C7D91B6E5E664`**，与基线逐位一致。

`src/main/java/com/goetyrevelation/` 按功能分包（主要包与 `.java` 数量）：

| 包 | 数量 | 说明 |
| --- | --- | --- |
| `mixin/` | 71（+ `tetra` 4、`epicfight` 1、`patchouli` 1） | 对 Goety 本体 / 兼容模组的注入点 |
| `item/` | 41（+ `spell/` 5） | 物品、模块、法术物品 |
| `client/` | 23（+ `render` 22、`model` 19、`particle` 6、`layer` 5 等） | 渲染、模型、粒子、后处理、着色器 |
| `entity/` | 23 | 实体与 BOSS |
| `event/` | 15 | 护甲属性、伤害、冷却等事件 |
| `compat/tetra/effect/` | 15 | Tetra 效果与协同（A1 主线） |
| `structure/` | 11（+ `protection/` 4） | 结构生成与保护 |
| `util` 8、`network` 7、`puzzle` 6、`loot` 6、`block` 5、`config` 5、`goal` 5、`advancement` 3、`particle` 3、`recipe` 3、`ritual` 4 … | | 工具、网络包、解谜、战利品表、方块、配置、AI 目标、进度、配方、自定义仪式等 |

`src/main/resources/`（996 个文件）：`assets/goety_revelation/`（blockstates、models、textures、lang、particles、shaders、sounds）、`assets/goety/`（对 Goety 本体的模型 / 贴图 / Patchouli 书页覆盖）、`assets/tetra/`、`assets/jei/`（兼容资源）、`data/`（`goety_revelation`、`goety`、`tetra`、`curios`、`minecraft`、`neoforge`、`c`、`l2hostility` 的配方 / 战利品表 / 标签 / 结构等）。

> 资源体积主要来自音频（`*.ogg`，约 10 MB）与结构 NBT（约 6.5 MB）；源码与资源按原样提交，未做改写。

---

## 三、主文档索引（docs/）

| 文档 | 体积 | 用途 |
| --- | --- | --- |
| 数据报告.md | 42 KB | 2026-12-01 完整复测报告：移植版 vs 原作（数据 / 数值机制 / BOSS 机制与表现层 / Tetra）的复测结论与缺口统计，§11 为 2026-12-03 第二轮实机回归增补 |
| 本地手动测试清单.md | 44 KB | 1.21.1 NeoForge 实例的本地手动测试清单；含全自动测试通用口径、按键绑定约定（使用键为 `U`）与逐条用例 |
| 原作2.3.6与移植版对比.md | 24 KB | 原作 2.3.6（内嵌 RevelationFix 4.9）× 移植版 0.1.0 逐项对比；公开资料核对 + 反编译与源码比对，只列“原作有而移植缺 / 行为数值不一致” |
| 启示录数据差异报告.md | 194 KB | 原版 2.3.5 与移植版的数据 / 资源 / 语言文件逐文件、JSON 逐字段差异报告，含已修复项与遗留项 |
| 依赖移植清单.md | 27 KB | 原作有而移植无的依赖项清单（27 项）及处理方式：需移植 / 已等价实现 / 可直接下载 |
| 生存模式流程走查计划.md | 13 KB | 生存模式端到端流程检查点清单（计划稿，未执行），世界与模式策略、用例分组 |
| goetyrevelation-creative-tab-diff.md | 9 KB | 创造模式标签页全量对照：两版页结构、物品清单差异（原作有而移植缺 25 项等） |
| 移植验收清单.md | 113 KB | 整体收尾清单（A/B/C 组 + shader 15 工单）：每项状态、证据等级（实机 / 仅静态 / 未验证）、已知风险与遗留 |

> 文档内保留了 `file:///C:/Users/1/...` 形式的本地绝对路径引用，属原始记录，在 GitHub 上不可直接点击。

`docs/client-test-screenshots/`：A1（Tetra 条件与贴图）在客户端实测的工作台 / 图纸 / 材料槽 / 成品 tooltip 过程截图（`a1-client-test/`、`hammer/`、`p1-puzzle-draw/`、`p2-timestop/`）。

---

## 四、测试数据（compare/ · screenshots/ · logs/）

- **截图（PNG）**：7176 张，约 1.0 GB。主要为实机现象取证（游戏画面、GUI、tooltip、F3 调试信息、结构 / 模型对照）。
- **日志（.log）**：186 个，约 58 MB。含 `latest.log` / `debug.log` 抽取与启动 stdout 记录，用于复现崩溃与条件解析问题。
- **数据转储与命令记录（.txt）**：约 1400 个，约 28 MB。含 `/data get` 输出、注册表 / 物品 / 模块清单转储、命令批处理记录。
- **表格（.csv）**：20 个，约 0.6 MB。数值 / 清单比对结果。
- **脚本（scripts/）**：149 个 PowerShell 自动化脚本（启动实例、发送命令、截图、比对、资源生成）。

分目录体积：

| 目录 | 文件数 | 体积 |
| --- | --- | --- |
| `src/` | 1368 | 22.2 MB |
| `docs/` | 53 | 6.1 MB |
| `compare/` | 8339 | 1070.7 MB |
| `screenshots/` | 342 | 57.3 MB |
| `logs/` | 251 | 2.1 MB |
| `scripts/` | 149 | 0.3 MB |
| 根目录配置文件 | 10 | 0.1 MB |

---

## 五、未包含的内容

以下内容留在本地，未提交：

- 构建产物与缓存：`build/`、`out/`、`.gradle/`、`.idea/`、`.vscode/`
- 实例运行目录：`run/`、`run2/`（含日志、存档、配置）
- 二进制依赖：`libs/`、`jars/`、所有 `*.jar`、`*.class`、`*.zip`
  - 含 **`gradle/wrapper/gradle-wrapper.jar`**（按约定不提交二进制）；如需在本地用 `gradlew` 构建，请从 Gradle 官方 wrapper 或原项目目录取回该 jar
- 本地工具链：`tools/`（JDK）、`_tools/`
- 反编译 / 解包 / 临时取证目录：`_decompiled/`、`_orig_extract/`、`_jarverify/`、`_modelaudit/`、`_tmp_*/`、`_probe_scroll/`
- 世界存档与音频依赖：`*.mca`、`*.dat`、`*.nbt`（原项目根目录下的存档与 NBT 转储）

### 单文件超过 50 MB 的排除项（GitHub 单文件硬限制 100 MB，本地留存）

| 文件（相对原项目根目录） | 体积 |
| --- | --- |
| `_compare\archive_20261114_batch2.zip` | 539 MB |
| `_compare\archive_20261114_batch2_v1.zip` | 532 MB |
| `_tools\openjdk21.zip` | 192 MB |
| `tools\jdk-25.0.4.1+1\lib\modules` | 138.3 MB |
| `tools\jdk-21.0.13+9\lib\modules` | 134.6 MB |
| `_tools\jdk21\jdk-21.0.2\lib\modules` | 131.6 MB |
| `_compare\goety-2.5.61.0.jar` | 97.3 MB |
| `_compare\instance_mods_backup_20261130\goety-3.2.1-1.21.1.jar` | 89.9 MB |
| `_compare\archive_20261114_survival_batch1.zip` | 62 MB |
| `tools\jdk-21.0.13+9\lib\src.zip` | 50.6 MB |
| `tools\jdk-25.0.4.1+1\lib\src.zip` | 50 MB |

以上文件均已在 `.gitignore` 中显式列出，未做拆分或改名上传。本次提交中最大的单文件约 3.7 MB（`src/main/resources/assets/goety_revelation/sounds/apollyon_theme_nether_phase2.ogg`）。

---

## 六、说明

- 测试取证为只读方式：`/data get` 读数、`/locate` 定位、截图与日志；除世界内正常游戏行为外，取证阶段未改动模组代码与数据（对模组的修改记录见 `docs/移植验收清单.md` 与差异报告）。
- 截图体积较大，克隆本仓库前请留意（约 1.16 GB）。
- 源码与资源的许可与使用条款见 `LICENSE.txt`；原作模组（Goety / Goety Revelation / Tetra / Epic Fight 等）版权归各自作者所有。

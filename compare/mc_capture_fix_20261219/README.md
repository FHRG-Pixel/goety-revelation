# Minecraft 客户端截图脚本（Goety: Revelation 验收用）

这一套脚本用于在**你自己的 Windows 机器上**给 Minecraft 1.21.1 NeoForge 客户端定时截图，并在结束时回收 `latest.log` / `debug.log`。团队无法远程访问你的机器，截图与日志需要由脚本采集后你再打包回传。

- 不改动游戏目录里的任何文件，只读取 `logs\latest.log`、`logs\debug.log`。
- 不需要管理员权限，不需要安装任何模块，不访问网络。
- 依赖 Windows 自带的 **Windows PowerShell 5.1**（Win10/Win11 默认就有）。

## 文件清单

| 文件 | 作用 |
| --- | --- |
| `mc-capture.ps1` | 主脚本：定位游戏窗口、定时截图、哈希去重、收尾复制日志并写 `session.txt` |
| `run-capture.cmd` | **正常入口**，双击运行；带默认参数调用 ps1，输出全部写进 `run.log`，结束暂停 |
| `run-capture-2.cmd` | **第二个测试实例入口**（`启动 测试.bat` 启动的那个实例），双击运行；首次使用需先填 2 个占位符，见"用法四" |
| `diagnose.cmd` | **排错入口**，双击运行；环境与解析检查写入 `diagnose.log`，结束暂停 |
| `diagnose.ps1` | `diagnose.cmd` 调用的诊断脚本（不单独双击） |
| `README.md` | 本说明 |

这几个文件放在同一个文件夹里，整个文件夹可以随便挪动（路径含空格、中文、括号都没问题）。`run-capture-2.cmd` 是可选入口，不录第二个实例可以不放。

> 2026-12-19 修订：`run-capture.cmd` 修好了参数转发（此前命令行参数会被静默丢弃，只能用写死的默认值）；新增 `run-capture-2.cmd` 作为第二个测试实例的独立入口。

## 先看这里：窗口一闪就退怎么办

1. 双击 `diagnose.cmd`，它会停在窗口里，并把结果同时写进 `diagnose.log`。
2. 如果 `diagnose.cmd` **也**一闪就退，说明这台机器连 `.cmd` 都被拦（安全软件 / 策略），请先开一个命令行窗口再手动运行：
   - 按 `Win+R` 输入 `cmd` 回车，然后输入 `start "" "D:\你的路径\diagnose.cmd"`（把路径换成实际位置）。
3. 把 `diagnose.log`、`run.log`、`error.log`（有就发）三个文件发回给团队。

正常情况下 `diagnose.log` 里应该能看到：

- `PowerShell : 5.1.x`（不是 5.1 说明环境不对）；
- `Get-ExecutionPolicy -List` 里 `MachinePolicy` 不是 `AllSigned`/`Restricted`（若是，`-ExecutionPolicy Bypass` 也会被策略压掉，需要联系管理员）；
- `PARSE_OK`（脚本能被 5.1 解析；若是 `PARSE_FAIL`，`diagnose.log` 里会有完整错误行号）；
- `ADDTYPE_OK`、`CS_COMPILE_OK（C# 5 语法通过）`（说明内嵌 Win32 代码能在你的 5.1 上编译）。

**不要双击 `mc-capture.ps1`**：`.ps1` 的默认关联可能是"编辑"、也可能是直接运行；直接运行时出错窗口会瞬间关闭，什么都看不到。请始终用 `run-capture.cmd`。

## 快速开始（最省事的方式）

1. 正常启动游戏，进入存档，摆好要验收的画面。
2. 双击 `run-capture.cmd`。
3. 命令行窗口会打开并**保持安静**（输出正在写 `run.log`，跑完才一次性打印，这是正常的），默认每 5 秒截一张、跑 30 分钟。
   想看进度：打开 `captures\最新时间戳\` 里的 `progress.log`，或看 `shot-*.png` 是否在增加。
4. 到时间后窗口会打印整份 `run.log`，显示输出目录，然后暂停（按任意键关闭）。

输出在 `run-capture.cmd` 同目录下的 `captures\` 里，每次运行一个按时间命名的子文件夹，例如：

```
captures\20261219-153000\
    shot-0001-20261219-153002.png
    shot-0002-20261219-153007.png
    ...
    progress.log      （运行中可打开看的进度）
    latest.log
    debug.log         （只有游戏写过这个文件时才存在）
    session.txt
    launch.cmd        （只有用 -LaunchCommand 自动启动时才有）
    selftest.png      （只有 -SelfTest 自检时才有）
```

## 三种用法

### 用法一：接管已经启动的客户端

适用于游戏已经开好了、你只想录一段的情况。

```bat
run-capture.cmd
```

默认值：游戏目录 `C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265`、每 5 秒一张、跑 30 分钟。

想改时长/间隔就直接加参数（**一旦带了参数，cmd 里的那组默认参数就不再传了**，未指定的项用 ps1 自己的默认值；同理，这时 `GAMEDIR` 也不再生效，需要的话请自己加 `-GameDir "你的路径"`。v1.0.2 起参数会真正送到 ps1，**路径含空格必须加引号**）：

```bat
run-capture.cmd -IntervalSec 2 -DurationMin 10
```

也可以绕过 cmd，直接调用 ps1（这样输出直接显示在窗口里，不写 run.log）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\mc-capture.ps1 -GameDir "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265" -IntervalSec 5 -DurationMin 30
```

> 如果游戏目录不是默认那个，建议直接用上面的 `powershell ... -GameDir "你的路径"` 形式，或者编辑 `run-capture.cmd` 里 `set "GAMEDIR=..."` 那一行。

**先验环境（可选，30 秒）**：只想确认"窗口能不能找到、能不能截到图"，跑一次自检即可，它不进入计时循环，只截一张 `selftest.png`：

```bat
run-capture.cmd -SelfTest
```

### 用法二：带 `-LaunchCommand` 自动启动

脚本会先启动客户端，再开始等窗口、截图。

**推荐做法：把启动命令存成文件，避免在 cmd 里套引号。**

1. 新建文本文件 `launch.txt`，放在脚本同目录。
2. 把启动器给出的完整启动命令行**整行**粘进去，保存（一行即可，不要加引号包裹整行）。
3. 运行：

```bat
run-capture.cmd -LaunchCommand launch.txt -DurationMin 0
```

`-DurationMin 0` 表示一直截到游戏窗口消失（关掉游戏就自动收尾）。也可以直接传命令行字符串（引号容易被 cmd 吃掉，不推荐）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\mc-capture.ps1 -LaunchCommand '"C:\Program Files\Java\jdk-21\bin\javaw.exe" -cp ... net.minecraft.client.main.Main ...'
```

**怎么拿到启动命令**

- **HMCL / PCL2 等第三方启动器**：版本设置里有「导出启动脚本 / 启动命令预览」一类入口（不同版本叫法不同），把生成的那一行 `"…\javaw.exe" -D… -cp … net.minecraft.client.main.Main …` 整行复制出来即可。
- **官方启动器**：不直接提供完整命令行。最可靠的办法是先手动启动一次游戏，然后另开一个 PowerShell 窗口运行：

```powershell
Get-CimInstance Win32_Process -Filter "Name='javaw.exe'" | ForEach-Object { $_.CommandLine }
```

输出的整行就是启动命令，复制到 `launch.txt` 即可。注意其中的路径引号要原样保留。

脚本实际执行方式是：在输出目录生成 `launch.cmd`（内容为 `cd /d "游戏目录"` + 你的启动命令），再用它启动客户端，所以工作目录和启动器直接启动时一致。这个 `launch.cmd` 会留在输出目录里，方便团队核对当时用的是哪条命令。

### 用法三：连续跑两个实例

一个实例跑完再跑下一个，各自得到独立的 `captures\时间戳\` 目录：

```bat
run-capture.cmd -DurationMin 15
run-capture.cmd -DurationMin 15
```

两次运行之间可以关闭/重启游戏，也可以换成另一个实例（此时用 `-GameDir` 指向那个实例目录，日志才会从对应目录取）：

```bat
run-capture.cmd -GameDir "D:\mc\versions\1.21.1-NeoForge_21.1.265-b" -DurationMin 15
```

**两个实例同时开着时**：脚本按「进程是 javaw/java + 标题包含 `Minecraft`」找窗口，只会跟随**可见且面积最大的那个**窗口，无法同时录两个。如果两个实例标题不同（例如窗口标题里带了不同版本号/自定义标题），可以用 `-TitleMatch` 指定：

```bat
run-capture.cmd -TitleMatch "1.21.1"      -DurationMin 15
run-capture.cmd -TitleMatch "Revelation"  -DurationMin 15
```

标题完全一样时只能用「先后各跑一次」的办法。

### 用法四：第二个测试实例（`run-capture-2.cmd`）

`run-capture-2.cmd` 是给「启动 测试.bat」那个实例准备的独立入口，双击即可，不用每次敲参数。它比 `run-capture.cmd` 多传两个参数：`-GameDir` 指向第二个实例目录、`-TitleMatch` 指向该实例的窗口标题。

**首次使用前必须改文件顶部的两行占位符**（没填时双击会直接报 `NOT configured yet` 并以退出码 5 结束，不会跑到一半才失败）：

| 占位符 | 填什么 | 从哪读 |
| --- | --- | --- |
| `GAMEDIR2` | 第二个实例目录，形如 `D:\...\1.21.1-NeoForge_21.1.265-x` | 「启动 测试.bat」里 `--gameDir` 后面的路径；同一行 `-Djava.library.path`、`natives` 也指向它，可互相印证 |
| `TITLE2` | 该实例窗口标题里独有的片段 | 启动后看窗口标题；两个实例标题都是 `Minecraft 1.21.1` 时填 `Minecraft`，并且**不要同时开两个实例**，只能先后各录一次 |

读取 `--gameDir` 不建议手抄，直接过滤那一行：

```bat
cd /d "D:\新建文件夹 (2)"
findstr /i "gameDir" "启动 测试.bat"
```

改完先自检，确认能抓到那个窗口再正式录：

```bat
run-capture-2.cmd -SelfTest
```

自检会打印匹配到的窗口标题 / 进程 / PID，并在 `captures\时间戳\` 下留一张 `selftest.png`；标题与 PID 要能对应到「启动 测试.bat」起的那个进程，才算录对了"服务2"。本次日志写 `run-capture-2.log`，与 `run-capture.cmd` 的 `run.log` 分开，互不覆盖。

命令行参数同样优先于文件里的默认值，例如临时缩短时长：

```bat
run-capture-2.cmd -DurationMin 5
```

> 只有 `GAMEDIR2` / `TITLE2` 需要你填；`INTERVAL2` / `DURATION2` 是这个入口自带的默认间隔与时长（5 秒 / 30 分钟），想固定改也在这里改。

## 参数

| 参数 | 默认值 | 说明 |
| --- | --- | --- |
| `-GameDir` | `C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265` | 实例目录（`mods`、`logs` 都在这下面） |
| `-OutDir` | 脚本目录下 `captures\yyyyMMdd-HHmmss` | 本次运行的输出目录，已存在则直接写入 |
| `-IntervalSec` | `5` | 截图间隔（秒），小于 1 会按 1 处理 |
| `-DurationMin` | `30` | 运行时长（分钟），从脚本开始计时（含 `-LaunchCommand` 的启动等待）；`0` = 一直跑到游戏窗口消失 |
| `-LaunchCommand` | 空 | 完整启动命令行，或一个 `.txt`/`.bat` 文件路径（文件内容为命令行）；给了就先启动客户端 |
| `-TitleMatch` | `Minecraft` | 窗口标题需要包含的关键字（不区分大小写） |
| `-SelfTest` | 关 | 只自检：打印环境与窗口枚举结果，截一张 `selftest.png` 后退出 |

## 日志文件说明

| 文件 | 位置 | 内容 |
| --- | --- | --- |
| `run.log` | 脚本目录 | `run-capture.cmd` 本次运行的全部控制台输出（每次运行覆盖写），结束时会 `type` 到屏幕上 |
| `error.log` | 脚本目录 | 只有出错才有；含 `Exception.ToString()`、脚本栈、位置、PowerShell 版本与语言模式、参数。多次出错会追加 |
| `diagnose.log` | 脚本目录 | `diagnose.cmd` 的环境检查与解析结果 |
| `progress.log` | 本次输出目录 | 运行中可实时查看的进度（找到窗口、每张截图、去重、失败原因） |
| `session.txt` | 本次输出目录 | 运行结束的完整记录（见下） |

## `session.txt` 里有什么

每次运行结束都会写一份：

- 脚本版本、开始/结束时间、实际时长、结束原因（到达时长 / 窗口消失 / 异常 / 自检）；
- 全部参数（含当时使用的启动命令）；
- 窗口信息：标题、进程名与 PID、左上角坐标与尺寸、结束时窗口是否还在、是否最小化、结束时可见采样（几 / 5）；
- 统计：截图保存张数、重复画面跳过次数、截图失败次数、最小化跳过次数、不可见跳过次数、未找到窗口轮询次数、遮挡帧数；
- 事件时间线：找到窗口、窗口消失、最小化、恢复、被遮挡、遮挡解除、单次截图失败原因等，带时分秒；
- 日志复制结果（`latest.log` / `debug.log` 复制到哪、多少字节，或"不存在，跳过"）；
- 运行环境：PowerShell 版本与 Edition、语言模式、PSHOME、系统版本、是否 64 位、脚本路径、DPI 模式、Win32 类型与 System.Drawing 是否就绪、`error.log` 路径。

截图文件名是 `shot-序号-时间戳.png`，序号按实际落盘的张数递增。

## 截图与日志怎么回传

1. 把 `captures\<本次时间戳>` **整个文件夹**右键压缩成 zip（或者只打包 `session.txt` + `latest.log` + 需要的那几张 png）；
2. 如果出过问题，把脚本目录里的 `run.log`、`error.log`、`diagnose.log` 一起带上；
3. 通过你和团队约定的方式交回来（聊天附件 / 团队共享目录等）。团队无法远程访问你的机器，所以这一步必须由你手动完成。

体积参考：1920×1080 的 PNG 每张几百 KB 到 2 MB（取决于画面复杂度），30 分钟按 5 秒一张、且经过重复去重后，通常是几十到一百多张。如果太大，可以先用 `-IntervalSec 10`、`-DurationMin 5` 只截关键片段。

## 已知限制

- **窗口必须可见**。截图是"屏幕区域拷贝"（`CopyFromScreen`），不是从渲染器内部抓帧：
  - 窗口最小化时截不到游戏画面，脚本会跳过该帧并在 `session.txt` 里记一次「最小化跳过」；
  - 窗口被其他窗口压在下面时，截到的会是上层窗口的内容，脚本会用 5 点采样检测并在时间线里写「窗口可能被遮挡」；
  - 运行期间请不要在游戏窗口上叠放聊天窗、浏览器、录屏悬浮层等。
- **全屏**：游戏内 F11 / 无边窗口全屏都可以截（脚本每帧重新读窗口矩形，分辨率变化能自适应）；真正的独占全屏可能截到黑屏，遇到就用窗口模式或无边窗口全屏。
- **DPI 缩放**：脚本启动时调用 `SetProcessDpiAwareness(2)`（失败则退回 `SetProcessDPIAware`），保证按物理像素取窗口矩形。若截图出现偏移/黑边，把 `session.txt` 里 `DPI` 那一行发给团队。
- **输入法**：输入法候选窗是独立窗口，不参与游戏渲染，所以不影响游戏画面本身；但它浮在屏幕上，如果正好压在游戏窗口区域内，屏幕拷贝会把它一起截进去。中文输入法开着不影响脚本运行。
- **鼠标指针**：屏幕拷贝不含光标，截图里不会出现鼠标箭头。
- **多显示器**：按虚拟桌面坐标处理，副屏在左侧（负坐标）也能截；窗口被拖出屏幕一部分时会自动裁到屏幕内的可见区域。
- **静态画面去重**：连续两帧像素完全相同（PNG 字节相同）时只保留第一张，所以"张数"不等于"时长 ÷ 间隔"。
- **锁屏/休眠**：锁屏后截到的是锁屏界面；长时间采集请关掉屏保和自动锁屏。
- **结束方式**：到时间会自动收尾；想提前结束请在那个命令行窗口里按 **Ctrl+C**（仍会复制日志并写 `session.txt`）。直接点窗口右上角关闭会把进程强杀，`session.txt` 可能来不及写。
- **运行期间窗口不刷新**：`run-capture.cmd` 把所有输出重定向进 `run.log`，所以中途屏幕上是静止的，结束时才打印；进程仍在正常工作。
- 一台机器同时开两个 Minecraft 实例时，脚本只会跟随面积最大的那个窗口（见"用法三"）。

## 常见问题

**双击 `run-capture.cmd` 窗口一闪就退**
先双击 `diagnose.cmd` 并按本文开头三步把日志发回。常见原因：文件没解压全（`mc-capture.ps1` 不在同目录）、机器策略覆盖了 `-ExecutionPolicy Bypass`、安全软件拦截 `.cmd`/`.ps1`、PowerShell 被降级到 5.0 以下。

**`error.log` 里是 `Add-Type` 或编译器报错**
说明你的机器上 PowerShell 无法编译内嵌的 C#（`diagnose.log` 里的 `ADDTYPE_OK` 会同时失败）。把 `error.log` 发回，团队会改成不需要编译的实现。

**一直显示"未找到 Minecraft 窗口，继续轮询"**
确认游戏窗口标题里含 `Minecraft`（NeoForge 默认是 `Minecraft 1.21.1`），并且进程是 `javaw.exe` / `java.exe`。极少数启动器会改掉进程名，请把任务管理器里看到的进程名告诉团队。

**截图全黑 / 全是桌面**
窗口被最小化或被挡住，或者锁屏了。看 `session.txt` 的统计与时间线能区分是哪一种。

**图片太多**
减小 `-DurationMin`，或把 `-IntervalSec` 调大。

**`run-capture-2.cmd` 报 `NOT configured yet`**
它还没配置好：文件顶部 `set "GAMEDIR2=..."`、`set "TITLE2=..."` 仍是占位符。按"用法四"填好再运行，填完先用 `run-capture-2.cmd -SelfTest` 验证窗口能被找到。

---

脚本版本：`mc-capture.ps1` 1.0.1（本次未改动，内嵌 C# 仅使用 C# 5 语法，供 Windows PowerShell 5.1 编译）；`run-capture.cmd` 1.0.2（2026-12-19 修复参数转发）；`run-capture-2.cmd` 1.0.0（2026-12-19 新增，第二个测试实例入口，含 2 个待填占位符）。

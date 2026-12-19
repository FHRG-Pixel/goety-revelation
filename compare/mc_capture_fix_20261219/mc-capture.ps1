#requires -Version 5.1
<#
.SYNOPSIS
    定时截取 Minecraft 客户端窗口画面，并在结束时收集 latest.log / debug.log。
.DESCRIPTION
    窗口定位：枚举顶层窗口，筛选「进程名 javaw/java」且「标题包含 -TitleMatch」的窗口，不依赖固定 PID。
    可选 -GameDirMatch：再按 java/javaw 进程命令行里是否含 -GameDir 路径过滤，用于两个实例同时开着时锁定其中一个
    （需 Get-CimInstance 读取 Win32_Process.CommandLine；不指定该开关时行为与旧版完全一致）。
    截图方式：Win32 GetWindowRect 取窗口矩形，再用 System.Drawing 的 CopyFromScreen 拷贝屏幕区域，
              所以窗口必须可见；最小化或完全被遮挡时取不到游戏画面（会在 session.txt 中标注）。
    去重：对 PNG 字节做 MD5，与上一张完全相同则跳过，不重复落盘。
    收尾：复制 <GameDir>\logs\latest.log 与 debug.log（存在才拷），并写 session.txt。
    容错：任何异常都写 error.log（异常全文 + 脚本栈），并仍然执行 session.txt 与日志复制。
    只读取游戏日志，不修改游戏目录内任何文件；不需要管理员权限，不访问网络。
.PARAMETER GameDir
    游戏目录（versions 下的实例目录），默认 1.21.1-NeoForge_21.1.265。
.PARAMETER OutDir
    输出目录，默认脚本所在目录下 captures\yyyyMMdd-HHmmss。
.PARAMETER IntervalSec
    截图间隔（秒），默认 5，最小 1。
.PARAMETER DurationMin
    运行时长（分钟），默认 30；0 表示一直运行到游戏窗口消失。
.PARAMETER LaunchCommand
    可选。给了就先启动客户端：可直接给完整启动命令行，也可给一个 .txt/.bat 文件路径（文件内容为命令行）。
.PARAMETER TitleMatch
    窗口标题需要包含的关键字，默认 Minecraft。
.PARAMETER GameDirMatch
    开关。指定后只保留「java/javaw 进程命令行里包含 -GameDir 路径」的窗口，
    用于两个实例标题相同、需要锁定其中一个的场景。默认关闭（保持旧的「可见且面积最大」逻辑）。
.PARAMETER SelfTest
    只做自检：打印 PowerShell/DPI/窗口枚举结果，截一张 selftest.png 后退出，不进入计时循环。
.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\mc-capture.ps1
.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\mc-capture.ps1 -IntervalSec 2 -DurationMin 10
.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File .\mc-capture.ps1 -SelfTest
.NOTES
    版本 1.1.0（新增 -GameDirMatch 按进程命令行过滤；内嵌 C# 只用 C# 5 语法，供 Windows PowerShell 5.1 的 Add-Type 编译）
#>
[CmdletBinding()]
param(
    [string]$GameDir = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265',
    [string]$OutDir,
    [int]$IntervalSec = 5,
    [double]$DurationMin = 30,
    [string]$LaunchCommand,
    [string]$TitleMatch = 'Minecraft',
    [switch]$GameDirMatch,
    [switch]$SelfTest
)

$script:ScriptVersion = '1.1.0'
$ErrorActionPreference = 'Stop'

$script:StartedAt = Get-Date
$script:ExitCode = 0
$script:Reason = ''
$script:LaunchText = ''
$script:TypesReady = $false
$script:DrawingReady = $false
$script:DpiNote = '(未初始化)'
$script:GameDirKey = ''
$script:CimError = ''
$script:CimWarned = $false

# 脚本目录：error.log 一定写在这里，即使输出目录还创建不出来
$script:ScriptDir = $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($script:ScriptDir)) { $script:ScriptDir = (Get-Location).Path }
$script:ErrorLog = Join-Path $script:ScriptDir 'error.log'

if ($IntervalSec -lt 1) { $IntervalSec = 1 }
if ($DurationMin -lt 0) { $DurationMin = 0 }

if ([string]::IsNullOrWhiteSpace($OutDir)) {
    $script:OutDir = Join-Path $script:ScriptDir ('captures\' + $script:StartedAt.ToString('yyyyMMdd-HHmmss'))
} else {
    $script:OutDir = $OutDir
}
try { $script:OutDir = [System.IO.Path]::GetFullPath($script:OutDir) } catch { }
$script:ProgressLog = Join-Path $script:OutDir 'progress.log'

# ---------------------------------------------------------------- Win32 互操作
# 注意：以下 C# 只有 C# 5 语法（无字符串插值、无 out var、无表达式体、无元组、
# 无 nameof、无模式匹配、无匿名委托闭包），Windows PowerShell 5.1 的 Add-Type 能编译。
$win32Source = @'
using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;

public class McWindowInfo
{
    public IntPtr Handle;
    public int ProcessId;
    public string Title;
    public int Left;
    public int Top;
    public int Right;
    public int Bottom;
    public bool IsVisible;
    public bool IsMinimized;
    public int Width { get { return Right - Left; } }
    public int Height { get { return Bottom - Top; } }
}

public static class McWin32
{
    [StructLayout(LayoutKind.Sequential)]
    public struct RECT { public int Left; public int Top; public int Right; public int Bottom; }

    [StructLayout(LayoutKind.Sequential)]
    public struct POINT { public int X; public int Y; }

    private delegate bool EnumWindowsProc(IntPtr hWnd, IntPtr lParam);

    [DllImport("user32.dll")]
    private static extern bool EnumWindows(EnumWindowsProc lpEnumFunc, IntPtr lParam);

    [DllImport("user32.dll", CharSet = CharSet.Unicode, ExactSpelling = true)]
    private static extern int GetWindowTextW(IntPtr hWnd, StringBuilder lpString, int nMaxCount);

    [DllImport("user32.dll", CharSet = CharSet.Unicode, ExactSpelling = true)]
    private static extern int GetWindowTextLengthW(IntPtr hWnd);

    [DllImport("user32.dll")]
    private static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint lpdwProcessId);

    [DllImport("user32.dll")]
    private static extern bool IsWindowVisible(IntPtr hWnd);

    [DllImport("user32.dll")]
    private static extern bool IsIconic(IntPtr hWnd);

    [DllImport("user32.dll")]
    private static extern bool IsWindow(IntPtr hWnd);

    [DllImport("user32.dll")]
    private static extern bool GetWindowRect(IntPtr hWnd, out RECT lpRect);

    [DllImport("user32.dll")]
    private static extern IntPtr WindowFromPoint(POINT point);

    [DllImport("user32.dll")]
    private static extern IntPtr GetAncestor(IntPtr hwnd, uint gaFlags);

    [DllImport("user32.dll")]
    private static extern int GetSystemMetrics(int nIndex);

    [DllImport("shcore.dll")]
    private static extern int SetProcessDpiAwareness(int value);

    [DllImport("user32.dll")]
    private static extern bool SetProcessDPIAware();

    private static List<IntPtr> _handles = new List<IntPtr>();

    private static bool CollectWindow(IntPtr hWnd, IntPtr lParam)
    {
        _handles.Add(hWnd);
        return true;
    }

    public static string EnableDpiAwareness()
    {
        try
        {
            int hr = SetProcessDpiAwareness(2);
            return "SetProcessDpiAwareness(2)=0x" + hr.ToString("X8");
        }
        catch (Exception)
        {
        }
        try
        {
            bool ok = SetProcessDPIAware();
            return "SetProcessDPIAware=" + ok;
        }
        catch (Exception ex)
        {
            return "DPI 感知设置失败(" + ex.GetType().Name + ")，截图可能按系统缩放错位";
        }
    }

    public static McWindowInfo[] GetTopLevelWindows()
    {
        _handles = new List<IntPtr>();
        EnumWindows(new EnumWindowsProc(CollectWindow), IntPtr.Zero);

        List<McWindowInfo> result = new List<McWindowInfo>();
        for (int i = 0; i < _handles.Count; i++)
        {
            IntPtr h = _handles[i];
            int len = GetWindowTextLengthW(h);
            if (len <= 0)
            {
                continue;
            }
            StringBuilder sb = new StringBuilder(len + 2);
            GetWindowTextW(h, sb, sb.Capacity);
            string title = sb.ToString();
            if (title.Length == 0)
            {
                continue;
            }
            uint pid;
            GetWindowThreadProcessId(h, out pid);
            RECT rc;
            bool hasRect = GetWindowRect(h, out rc);

            McWindowInfo info = new McWindowInfo();
            info.Handle = h;
            info.ProcessId = (int)pid;
            info.Title = title;
            if (hasRect)
            {
                info.Left = rc.Left;
                info.Top = rc.Top;
                info.Right = rc.Right;
                info.Bottom = rc.Bottom;
            }
            info.IsVisible = IsWindowVisible(h);
            info.IsMinimized = IsIconic(h);
            result.Add(info);
        }
        return result.ToArray();
    }

    public static bool IsWindowAlive(IntPtr hWnd)
    {
        return IsWindow(hWnd);
    }

    public static int[] GetWindowBounds(IntPtr hWnd)
    {
        RECT rc;
        if (!GetWindowRect(hWnd, out rc))
        {
            return null;
        }
        if (rc.Right - rc.Left <= 0 || rc.Bottom - rc.Top <= 0)
        {
            return null;
        }
        return new int[] { rc.Left, rc.Top, rc.Right - rc.Left, rc.Bottom - rc.Top };
    }

    public static int[] GetVirtualScreenBounds()
    {
        int x = GetSystemMetrics(76);
        int y = GetSystemMetrics(77);
        int w = GetSystemMetrics(78);
        int h = GetSystemMetrics(79);
        return new int[] { x, y, w, h };
    }

    public static int CountVisibleSamples(IntPtr hWnd)
    {
        RECT rc;
        if (!GetWindowRect(hWnd, out rc))
        {
            return -1;
        }
        int w = rc.Right - rc.Left;
        int h = rc.Bottom - rc.Top;
        if (w <= 0 || h <= 0)
        {
            return -1;
        }
        IntPtr rootTarget = GetAncestor(hWnd, 2);
        double[] fx = new double[] { 0.5, 0.25, 0.75, 0.25, 0.75 };
        double[] fy = new double[] { 0.5, 0.25, 0.25, 0.75, 0.75 };
        int hits = 0;
        for (int i = 0; i < fx.Length; i++)
        {
            POINT p;
            p.X = rc.Left + (int)(w * fx[i]);
            p.Y = rc.Top + (int)(h * fy[i]);
            IntPtr under = WindowFromPoint(p);
            if (under == IntPtr.Zero)
            {
                continue;
            }
            if (GetAncestor(under, 2) == rootTarget)
            {
                hits++;
            }
        }
        return hits;
    }
}
'@

# ---------------------------------------------------------------- 会话状态
$State = New-Object PSObject -Property @{
    Events         = (New-Object System.Collections.ArrayList)
    ShotsSaved     = 0
    ShotsDuplicate = 0
    CaptureErrors  = 0
    NotFoundPolls  = 0
    MinimizedSkips = 0
    HiddenSkips    = 0
    OccludedFrames = 0
    LastHash       = ''
    LastWindow     = $null
    WindowFound    = $false
    Occluded       = $false
    Finalized      = $false
    LogInfo        = (New-Object System.Collections.ArrayList)
}

# ---------------------------------------------------------------- 基础函数
function Add-Progress {
    param([string]$Line)
    try {
        if (Test-Path -LiteralPath $script:OutDir) {
            [System.IO.File]::AppendAllText($script:ProgressLog, ($Line + "`r`n"), (New-Object System.Text.UTF8Encoding($false)))
        }
    } catch {
    }
}

function Add-Event {
    param([string]$Message)
    $stamp = (Get-Date).ToString('HH:mm:ss')
    $line = '[' + $stamp + '] ' + $Message
    Write-Host $line
    [void]$State.Events.Add($line)
    Add-Progress $line
}

function Write-ErrorLog {
    param($ErrorRecord, [string]$Stage)

    $sb = New-Object System.Text.StringBuilder
    [void]$sb.AppendLine('================ mc-capture.ps1 错误记录 ================')
    [void]$sb.AppendLine('时间       : ' + (Get-Date).ToString('yyyy-MM-dd HH:mm:ss'))
    [void]$sb.AppendLine('阶段       : ' + $Stage)
    [void]$sb.AppendLine('脚本版本   : ' + $script:ScriptVersion)
    [void]$sb.AppendLine('脚本路径   : ' + $PSCommandPath)
    [void]$sb.AppendLine('PowerShell : ' + $PSVersionTable.PSVersion.ToString() + ' / ' + $PSVersionTable.PSEdition)
    [void]$sb.AppendLine('语言模式   : ' + $ExecutionContext.SessionState.LanguageMode)
    [void]$sb.AppendLine('系统       : ' + [System.Environment]::OSVersion.VersionString)
    [void]$sb.AppendLine('当前目录   : ' + (Get-Location).Path)
    [void]$sb.AppendLine('参数       : GameDir=' + $GameDir + ' | OutDir=' + $script:OutDir + ' | IntervalSec=' + $IntervalSec + ' | DurationMin=' + $DurationMin + ' | TitleMatch=' + $TitleMatch + ' | SelfTest=' + $SelfTest + ' | LaunchCommand=' + $LaunchCommand)
    [void]$sb.AppendLine('')
    if ($null -ne $ErrorRecord) {
        [void]$sb.AppendLine('--- Exception.ToString() ---')
        [void]$sb.AppendLine($ErrorRecord.Exception.ToString())
        [void]$sb.AppendLine('')
        [void]$sb.AppendLine('--- 脚本栈 ScriptStackTrace ---')
        [void]$sb.AppendLine([string]$ErrorRecord.ScriptStackTrace)
        if ($null -ne $ErrorRecord.InvocationInfo) {
            [void]$sb.AppendLine('')
            [void]$sb.AppendLine('--- 位置 PositionMessage ---')
            [void]$sb.AppendLine([string]$ErrorRecord.InvocationInfo.PositionMessage)
        }
    }
    [void]$sb.AppendLine('')

    $text = $sb.ToString()
    try {
        [System.IO.File]::AppendAllText($script:ErrorLog, $text, (New-Object System.Text.UTF8Encoding($true)))
        Write-Host ('[错误] 详细信息已写入：' + $script:ErrorLog) -ForegroundColor Red
    } catch {
        Write-Host ('[错误] 连 error.log 都写不了：' + $script:ErrorLog) -ForegroundColor Red
        Write-Host $text
    }
    Add-Progress ('[错误] ' + $Stage + ' 见 error.log')
}

function Initialize-Environment {
    if (-not (Test-Path -LiteralPath $script:OutDir)) {
        New-Item -ItemType Directory -Path $script:OutDir -Force | Out-Null
    }

    if (-not ('McWin32' -as [type])) {
        Add-Type -TypeDefinition $win32Source -Language CSharp -ErrorAction Stop
    }
    $script:TypesReady = $true

    try { Add-Type -AssemblyName System.Drawing -ErrorAction Stop } catch { }
    if ([System.Type]::GetType('System.Drawing.Bitmap, System.Drawing') -ne $null) { $script:DrawingReady = $true }
    if (-not $script:DrawingReady) {
        try { [void][System.Reflection.Assembly]::LoadWithPartialName('System.Drawing') } catch { }
        if ([System.Type]::GetType('System.Drawing.Bitmap, System.Drawing') -ne $null) { $script:DrawingReady = $true }
    }
    if (-not $script:DrawingReady) {
        try { Add-Type -AssemblyName 'System.Drawing.Common' -ErrorAction Stop } catch { }
        if ([System.Type]::GetType('System.Drawing.Bitmap, System.Drawing.Common') -ne $null) { $script:DrawingReady = $true }
    }
    if (-not $script:DrawingReady) {
        throw '无法加载 System.Drawing / System.Drawing.Common，截图功能不可用。'
    }

    $script:DpiNote = [McWin32]::EnableDpiAwareness()
}

function Normalize-PathKey {
    param([string]$Path)

    if ([string]::IsNullOrWhiteSpace($Path)) { return '' }
    $s = $Path.Trim().Trim('"').Replace('/', '\')
    while ($s.Length -gt 3 -and $s.EndsWith('\')) { $s = $s.Substring(0, $s.Length - 1) }
    return $s.ToLowerInvariant()
}

function Test-WindowGameDirMatch {
    param($Window, [string]$GameDirKey)

    if ([string]::IsNullOrEmpty($GameDirKey)) { return $true }
    $cmd = ''
    try {
        $proc = Get-CimInstance -ClassName Win32_Process -Filter ('ProcessId=' + $Window.ProcessId) -ErrorAction Stop
        if ($null -ne $proc) { $cmd = [string]$proc.CommandLine }
    } catch {
        $script:CimError = $_.Exception.Message
        return $false
    }
    if ([string]::IsNullOrEmpty($cmd)) { return $false }

    # 命令行里的路径后面一定跟 " \"（natives）或空格/引号（--gameDir 参数），
    # 这样 "…\测试" 不会误匹配 "…\测试2"
    $norm = $cmd.Replace('/', '\').ToLowerInvariant()
    foreach ($needle in @(($GameDirKey + '\'), ($GameDirKey + ' '), ($GameDirKey + '"'))) {
        if ($norm.IndexOf($needle, [System.StringComparison]::Ordinal) -ge 0) { return $true }
    }
    return $norm.EndsWith($GameDirKey)
}

function Find-MinecraftWindow {
    param([string]$Keyword)

    $candidates = New-Object System.Collections.ArrayList
    foreach ($w in [McWin32]::GetTopLevelWindows()) {
        $title = [string]$w.Title
        if ($title.Length -eq 0) { continue }
        if ($title.IndexOf($Keyword, [System.StringComparison]::OrdinalIgnoreCase) -lt 0) { continue }

        $procName = ''
        try { $procName = (Get-Process -Id $w.ProcessId -ErrorAction Stop).ProcessName } catch { $procName = '' }
        if ([string]::IsNullOrEmpty($procName)) { continue }
        $pn = $procName.ToLowerInvariant()
        if ($pn -ne 'javaw' -and $pn -ne 'java') { continue }

        if ($GameDirMatch -and -not [string]::IsNullOrEmpty($script:GameDirKey)) {
            if (-not (Test-WindowGameDirMatch -Window $w -GameDirKey $script:GameDirKey)) { continue }
        }

        $area = [int]$w.Width * [int]$w.Height
        if ($area -lt 0) { $area = 0 }
        [void]$candidates.Add((New-Object PSObject -Property @{
            Handle      = $w.Handle
            Title       = $title
            ProcessId   = $w.ProcessId
            ProcessName = $procName
            Left        = $w.Left
            Top         = $w.Top
            Width       = $w.Width
            Height      = $w.Height
            Area        = $area
            IsVisible   = [bool]$w.IsVisible
            IsMinimized = [bool]$w.IsMinimized
        }))
    }

    if ($candidates.Count -eq 0) { return $null }

    $best = $null
    foreach ($c in $candidates) {
        if ($c.IsVisible -and -not $c.IsMinimized) {
            if ($null -eq $best -or $c.Area -gt $best.Area) { $best = $c }
        }
    }
    if ($null -eq $best) {
        foreach ($c in $candidates) {
            if ($null -eq $best -or $c.Area -gt $best.Area) { $best = $c }
        }
    }
    return $best
}

function Invoke-WindowCapture {
    param($Window)

    $bounds = [McWin32]::GetWindowBounds($Window.Handle)
    if ($null -eq $bounds) { throw '取不到窗口矩形（窗口可能已最小化或正在切换）' }

    $x = $bounds[0]
    $y = $bounds[1]
    $w = $bounds[2]
    $h = $bounds[3]

    # 窗口被拖出一部分到屏幕外时，把拷贝区域裁到虚拟桌面范围内
    $clamped = $false
    $vs = [McWin32]::GetVirtualScreenBounds()
    if ($vs[2] -gt 0 -and $vs[3] -gt 0) {
        $vx1 = $vs[0]
        $vy1 = $vs[1]
        $vx2 = $vs[0] + $vs[2]
        $vy2 = $vs[1] + $vs[3]
        $sx = [Math]::Max($x, $vx1)
        $sy = [Math]::Max($y, $vy1)
        $ex = [Math]::Min($x + $w, $vx2)
        $ey = [Math]::Min($y + $h, $vy2)
        if ($sx -ne $x -or $sy -ne $y -or ($ex - $sx) -ne $w -or ($ey - $sy) -ne $h) { $clamped = $true }
        $x = $sx
        $y = $sy
        $w = $ex - $sx
        $h = $ey - $sy
    }
    if ($w -lt 16 -or $h -lt 16) { throw ('可见区域过小（{0}x{1}），窗口可能移出屏幕' -f $w, $h) }

    $bmp = $null
    $gfx = $null
    $ms = $null
    $md5 = $null
    try {
        $bmp = New-Object System.Drawing.Bitmap($w, $h, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        $gfx = [System.Drawing.Graphics]::FromImage($bmp)
        $size = New-Object System.Drawing.Size($w, $h)
        $gfx.CopyFromScreen($x, $y, 0, 0, $size, [System.Drawing.CopyPixelOperation]::SourceCopy)
        $ms = New-Object System.IO.MemoryStream
        $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
        $bytes = $ms.ToArray()
        $md5 = [System.Security.Cryptography.MD5]::Create()
        $hash = [System.BitConverter]::ToString($md5.ComputeHash($bytes)).Replace('-', '')
        return (New-Object PSObject -Property @{
            Hash    = $hash
            Bytes   = $bytes
            Width   = $w
            Height  = $h
            Clamped = $clamped
        })
    } finally {
        if ($null -ne $md5) { $md5.Dispose() }
        if ($null -ne $ms) { $ms.Dispose() }
        if ($null -ne $gfx) { $gfx.Dispose() }
        if ($null -ne $bmp) { $bmp.Dispose() }
    }
}

function Complete-Session {
    param([string]$Reason)

    if ($State.Finalized) { return }
    $State.Finalized = $true
    $endedAt = Get-Date
    if ([string]::IsNullOrWhiteSpace($Reason)) { $Reason = '未指定（多半是 Ctrl+C 中断）' }

    if (-not (Test-Path -LiteralPath $script:OutDir)) {
        try { New-Item -ItemType Directory -Path $script:OutDir -Force | Out-Null } catch { }
    }

    $logsDir = Join-Path $GameDir 'logs'
    foreach ($name in @('latest.log', 'debug.log')) {
        $src = Join-Path $logsDir $name
        if (Test-Path -LiteralPath $src -PathType Leaf) {
            try {
                Copy-Item -LiteralPath $src -Destination (Join-Path $script:OutDir $name) -Force -ErrorAction Stop
                $size = (Get-Item -LiteralPath (Join-Path $script:OutDir $name)).Length
                [void]$State.LogInfo.Add(('{0} -> {1}（{2:N0} 字节）' -f $src, $name, $size))
            } catch {
                [void]$State.LogInfo.Add(('{0} 复制失败：{1}' -f $src, $_.Exception.Message))
            }
        } else {
            [void]$State.LogInfo.Add(('{0} 不存在，跳过' -f $src))
        }
    }

    $span = $endedAt - $script:StartedAt
    $durText = ('{0} 分 {1} 秒' -f [int][Math]::Floor($span.TotalMinutes), $span.Seconds)

    $winLines = New-Object System.Collections.ArrayList
    if ($null -eq $State.LastWindow) {
        [void]$winLines.Add('整个会话未找到匹配窗口')
    } else {
        $win = $State.LastWindow
        $alive = '未检测（Win32 类型未就绪）'
        if ($script:TypesReady) {
            $ok = $false
            try { $ok = [McWin32]::IsWindowAlive($win.Handle) } catch { $ok = $false }
            if ($ok) { $alive = '窗口仍存在' } else { $alive = '窗口已关闭' }
        }
        $minText = '否'
        if ($win.IsMinimized) { $minText = '是' }
        [void]$winLines.Add(('标题      : {0}' -f $win.Title))
        [void]$winLines.Add(('进程      : {0}.exe（PID {1}）' -f $win.ProcessName, $win.ProcessId))
        [void]$winLines.Add(('位置      : 左上 ({0}, {1})，尺寸 {2}x{3}' -f $win.Left, $win.Top, $win.Width, $win.Height))
        [void]$winLines.Add(('结束时    : {0}' -f $alive))
        [void]$winLines.Add(('最小化    : {0}（以最后一次轮询为准）' -f $minText))
        if ($script:TypesReady -and $alive -eq '窗口仍存在') {
            $hits = -1
            try { $hits = [McWin32]::CountVisibleSamples($win.Handle) } catch { $hits = -1 }
            [void]$winLines.Add(('可见采样  : {0}/5（5/5 表示窗口各采样点都在最上层）' -f $hits))
        }
    }

    $launchShown = '（未使用）'
    if (-not [string]::IsNullOrWhiteSpace($script:LaunchText)) { $launchShown = $script:LaunchText }

    $lines = New-Object System.Collections.ArrayList
    [void]$lines.Add('Goety: Revelation —— Minecraft 客户端截图会话记录')
    [void]$lines.Add('================================================================')
    [void]$lines.Add(('脚本        : mc-capture.ps1 v{0}' -f $script:ScriptVersion))
    [void]$lines.Add(('开始时间    : {0}' -f $script:StartedAt.ToString('yyyy-MM-dd HH:mm:ss')))
    [void]$lines.Add(('结束时间    : {0}' -f $endedAt.ToString('yyyy-MM-dd HH:mm:ss')))
    [void]$lines.Add(('实际时长    : {0}' -f $durText))
    [void]$lines.Add(('结束原因    : {0}' -f $Reason))
    [void]$lines.Add('')
    [void]$lines.Add('参数')
    [void]$lines.Add(('  GameDir      = {0}' -f $GameDir))
    [void]$lines.Add(('  OutDir       = {0}' -f $script:OutDir))
    [void]$lines.Add(('  IntervalSec  = {0}' -f $IntervalSec))
    [void]$lines.Add(('  DurationMin  = {0}（0 = 直到窗口消失）' -f $DurationMin))
    [void]$lines.Add(('  TitleMatch   = {0}' -f $TitleMatch))
    [void]$lines.Add(('  GameDirMatch = {0}（过滤键：{1}）' -f $GameDirMatch, $script:GameDirKey))
    [void]$lines.Add(('  SelfTest     = {0}' -f $SelfTest))
    [void]$lines.Add(('  LaunchCommand= {0}' -f $launchShown))
    [void]$lines.Add('')
    [void]$lines.Add('窗口')
    foreach ($l in $winLines) { [void]$lines.Add('  ' + $l) }
    [void]$lines.Add('')
    [void]$lines.Add('统计')
    [void]$lines.Add(('  截图保存      : {0} 张（shot-*.png）' -f $State.ShotsSaved))
    [void]$lines.Add(('  重复画面跳过  : {0} 次（MD5 与上一张相同，未落盘）' -f $State.ShotsDuplicate))
    [void]$lines.Add(('  截图失败      : {0} 次' -f $State.CaptureErrors))
    [void]$lines.Add(('  最小化跳过    : {0} 次' -f $State.MinimizedSkips))
    [void]$lines.Add(('  不可见跳过    : {0} 次' -f $State.HiddenSkips))
    [void]$lines.Add(('  未找到窗口轮询: {0} 次' -f $State.NotFoundPolls))
    [void]$lines.Add(('  遮挡帧        : {0} 次（这些截图可能包含其他窗口内容）' -f $State.OccludedFrames))
    [void]$lines.Add('')
    [void]$lines.Add('事件时间线')
    if ($State.Events.Count -eq 0) {
        [void]$lines.Add('  （无）')
    } else {
        foreach ($e in $State.Events) { [void]$lines.Add('  ' + $e) }
    }
    [void]$lines.Add('')
    [void]$lines.Add('日志复制')
    foreach ($l in $State.LogInfo) { [void]$lines.Add('  ' + $l) }
    [void]$lines.Add('')
    [void]$lines.Add('运行环境')
    [void]$lines.Add(('  PowerShell   : {0} / {1}' -f $PSVersionTable.PSVersion.ToString(), $PSVersionTable.PSEdition))
    [void]$lines.Add(('  语言模式     : {0}' -f $ExecutionContext.SessionState.LanguageMode))
    [void]$lines.Add(('  PSHOME       : {0}' -f $PSHOME))
    [void]$lines.Add(('  系统         : {0}' -f [System.Environment]::OSVersion.VersionString))
    [void]$lines.Add(('  64 位进程    : {0}' -f [System.Environment]::Is64BitProcess))
    [void]$lines.Add(('  脚本路径     : {0}' -f $PSCommandPath))
    [void]$lines.Add(('  DPI          : {0}' -f $script:DpiNote))
    [void]$lines.Add(('  Win32 类型   : {0}' -f $script:TypesReady))
    [void]$lines.Add(('  System.Drawing: {0}' -f $script:DrawingReady))
    [void]$lines.Add(('  error.log    : {0}' -f $script:ErrorLog))
    [void]$lines.Add('')
    [void]$lines.Add('说明')
    [void]$lines.Add('  截图为屏幕区域拷贝，不是渲染器内部抓帧：窗口必须可见且未被遮挡。')
    [void]$lines.Add('  窗口最小化、或完全被其他窗口覆盖时，截到的不是游戏画面（已在上面的统计与时间线标注）。')
    [void]$lines.Add('  连续相同画面按 MD5 去重，因此「停留不动」的时段不会有重复图片，这是预期行为。')
    [void]$lines.Add('  输入法候选框、鼠标指针等系统覆盖物如果出现在窗口区域内，会被一起截进去。')

    $sessionPath = Join-Path $script:OutDir 'session.txt'
    $text = ($lines -join "`r`n") + "`r`n"
    [System.IO.File]::WriteAllText($sessionPath, $text, (New-Object System.Text.UTF8Encoding($true)))
    Add-Progress ('会话结束：' + $Reason + '；截图 ' + $State.ShotsSaved + ' 张，去重 ' + $State.ShotsDuplicate + '，失败 ' + $State.CaptureErrors)

    Write-Host ''
    Write-Host ('会话结束：{0}' -f $Reason)
    Write-Host ('截图保存 {0} 张，重复跳过 {1} 次，失败 {2} 次' -f $State.ShotsSaved, $State.ShotsDuplicate, $State.CaptureErrors)
    Write-Host ('输出目录：{0}' -f $script:OutDir)
    Write-Host ('会话记录：{0}' -f $sessionPath)
    if ($State.ShotsSaved -eq 0) {
        Write-Host '本次没有任何截图落盘：请确认游戏窗口标题包含 Minecraft、窗口未最小化且没有被其他窗口挡住。' -ForegroundColor Yellow
    }
}

function Invoke-SelfTest {
    Write-Host ''
    Write-Host '=== 自检模式（不进入计时循环）==='
    Write-Host ('PowerShell   : {0} / {1}' -f $PSVersionTable.PSVersion.ToString(), $PSVersionTable.PSEdition)
    Write-Host ('语言模式     : {0}' -f $ExecutionContext.SessionState.LanguageMode)
    Write-Host ('系统         : {0}' -f [System.Environment]::OSVersion.VersionString)
    Write-Host ('脚本目录     : {0}' -f $script:ScriptDir)
    Write-Host ('输出目录     : {0}' -f $script:OutDir)
    Write-Host ('DPI          : {0}' -f $script:DpiNote)
    if ($GameDirMatch) {
        Write-Host ('窗口过滤     : 开（进程命令行需包含 "{0}"）' -f $GameDir)
    } else {
        Write-Host '窗口过滤     : 关（按可见且面积最大选取）'
    }
    Write-Host ('Win32 类型   : {0}' -f $script:TypesReady)
    Write-Host ('System.Drawing: {0}' -f $script:DrawingReady)
    Add-Progress '自检开始'

    $windows = [McWin32]::GetTopLevelWindows()
    Write-Host ('顶层窗口数   : {0}' -f $windows.Length)
    $titleHits = 0
    foreach ($w in $windows) {
        $t = [string]$w.Title
        if ($t.IndexOf($TitleMatch, [System.StringComparison]::OrdinalIgnoreCase) -lt 0) { continue }
        $titleHits++
        $procName = ''
        try { $procName = (Get-Process -Id $w.ProcessId -ErrorAction Stop).ProcessName } catch { $procName = '(读取失败)' }
        $gdHit = '-'
        if ($GameDirMatch) {
            if (Test-WindowGameDirMatch -Window $w -GameDirKey $script:GameDirKey) { $gdHit = '是' } else { $gdHit = '否' }
        }
        Write-Host ('  标题命中   : {0} | 进程 {1} (PID {2}) | ({3},{4}) {5}x{6} | 最小化={7} 可见={8} | 命令行匹配={9}' -f $t, $procName, $w.ProcessId, $w.Left, $w.Top, $w.Width, $w.Height, $w.IsMinimized, $w.IsVisible, $gdHit)
    }
    if ($titleHits -eq 0) { Write-Host ('  没有任何窗口标题包含 "{0}"' -f $TitleMatch) }
    if (-not [string]::IsNullOrEmpty($script:CimError)) {
        Write-Host ('  CIM 读取失败 : {0}' -f $script:CimError)
    }

    $win = Find-MinecraftWindow -Keyword $TitleMatch
    if ($null -eq $win) {
        Write-Host '结果         : 未找到 javaw/java 的 Minecraft 窗口（自检结束）' -ForegroundColor Yellow
        if ($GameDirMatch) {
            Write-Host ('               已按命令行过滤 "{0}"，请确认该实例的 java/javaw 命令行里含此路径' -f $GameDir) -ForegroundColor Yellow
        }
        $script:Reason = '自检：未找到窗口'
        $script:ExitCode = 3
        return
    }

    Write-Host ('匹配窗口     : {0}（{1}.exe，PID {2}）左上 ({3},{4}) 尺寸 {5}x{6}' -f $win.Title, $win.ProcessName, $win.ProcessId, $win.Left, $win.Top, $win.Width, $win.Height)
    try {
        $shot = Invoke-WindowCapture -Window $win
        $p = Join-Path $script:OutDir 'selftest.png'
        [System.IO.File]::WriteAllBytes($p, $shot.Bytes)
        Write-Host ('截图         : {0}' -f $p)
        Write-Host ('              {0}x{1}，{2:N0} KB，MD5 {3}' -f $shot.Width, $shot.Height, ($shot.Bytes.Length / 1KB), $shot.Hash)
        Write-Host '结果         : 自检通过（若 selftest.png 是桌面/黑屏，说明窗口被遮挡或最小化）'
        $script:Reason = '自检通过'
        Add-Progress ('自检通过：selftest.png ' + $shot.Width + 'x' + $shot.Height)
    } catch {
        Write-ErrorLog -ErrorRecord $_ -Stage 'SelfTest 截图'
        Write-Host ('截图失败     : ' + $_.Exception.Message) -ForegroundColor Red
        $script:Reason = '自检：截图失败'
        $script:ExitCode = 4
    }
}

function Start-CaptureSession {
    if (-not (Test-Path -LiteralPath $GameDir)) {
        Add-Event ('警告：GameDir 不存在（{0}），结束时将没有日志可复制' -f $GameDir)
    }

    if ($GameDirMatch) {
        if ([string]::IsNullOrEmpty($script:GameDirKey)) {
            Add-Event '警告：已指定 -GameDirMatch 但 GameDir 为空，本次不做命令行过滤'
        } else {
            Add-Event ('窗口过滤：java/javaw 进程命令行需包含 "{0}"' -f $GameDir)
        }
    }

    if (-not [string]::IsNullOrWhiteSpace($LaunchCommand)) {
        if (Test-Path -LiteralPath $LaunchCommand -PathType Leaf) {
            $script:LaunchText = (Get-Content -LiteralPath $LaunchCommand -Raw).Trim()
            if ([string]::IsNullOrWhiteSpace($script:LaunchText)) { throw ('启动命令文件内容为空：' + $LaunchCommand) }
            Add-Event ('从文件读取启动命令：{0}' -f $LaunchCommand)
        } else {
            $script:LaunchText = $LaunchCommand.Trim()
        }
        $launchFile = Join-Path $script:OutDir 'launch.cmd'
        $launchBody = "@echo off`r`ncd /d `"$GameDir`"`r`n$script:LaunchText`r`n"
        [System.IO.File]::WriteAllText($launchFile, $launchBody, [System.Text.Encoding]::Default)
        try {
            Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', ('"' + $launchFile + '"')) -WorkingDirectory $GameDir -WindowStyle Minimized -ErrorAction Stop | Out-Null
            Add-Event ('已启动客户端（启动脚本：{0}）' -f $launchFile)
        } catch {
            Add-Event ('启动失败：' + $_.Exception.Message)
        }
    }

    $durLabel = ('{0} 分钟' -f $DurationMin)
    if ($DurationMin -le 0) { $durLabel = '直到窗口消失' }
    Add-Event ('开始截图循环：间隔 {0} 秒，时长 {1}' -f $IntervalSec, $durLabel)

    $foundOnce = $false
    $lastState = 'init'
    $shotIndex = 0
    $sessionSw = [System.Diagnostics.Stopwatch]::StartNew()

    while ($true) {
        if ($DurationMin -gt 0 -and $sessionSw.Elapsed.TotalMinutes -ge $DurationMin) {
            $script:Reason = ('到达指定时长 {0} 分钟' -f $DurationMin)
            break
        }

        $iterSw = [System.Diagnostics.Stopwatch]::StartNew()
        $win = $null
        $findError = ''
        try {
            $win = Find-MinecraftWindow -Keyword $TitleMatch
        } catch {
            $findError = $_.Exception.Message
        }

        if ($null -eq $win) {
            $State.NotFoundPolls++
            if (-not $script:CimWarned -and -not [string]::IsNullOrEmpty($script:CimError)) {
                $script:CimWarned = $true
                Add-Event ('警告：读取进程命令行失败，-GameDirMatch 无法过滤：' + $script:CimError)
            }
            if ($lastState -ne 'gone') {
                if ([string]::IsNullOrEmpty($findError)) {
                    Add-Event '未找到 Minecraft 窗口，继续轮询（窗口可能仍在启动或已关闭）'
                } else {
                    Add-Event ('查找窗口时出错，继续轮询：' + $findError)
                }
                $lastState = 'gone'
            }
            if ($foundOnce -and $DurationMin -le 0) {
                $script:Reason = '游戏窗口已消失（DurationMin=0）'
                break
            }
        } elseif ($win.IsMinimized) {
            if ($lastState -ne 'minimized') {
                Add-Event '窗口已最小化：跳过截图（屏幕区域拷贝取不到画面）'
                $lastState = 'minimized'
            }
            $State.MinimizedSkips++
            $State.LastWindow = $win
        } elseif (-not $win.IsVisible) {
            if ($lastState -ne 'hidden') {
                Add-Event '窗口不可见：跳过截图'
                $lastState = 'hidden'
            }
            $State.HiddenSkips++
            $State.LastWindow = $win
        } else {
            if (-not $foundOnce) {
                $foundOnce = $true
                $State.WindowFound = $true
                Add-Event ('找到游戏窗口：{0}（{1}.exe，PID {2}）左上 ({3},{4}) 尺寸 {5}x{6}' -f $win.Title, $win.ProcessName, $win.ProcessId, $win.Left, $win.Top, $win.Width, $win.Height)
            } elseif ($lastState -ne 'ok') {
                Add-Event '窗口恢复可见，继续截图'
            }
            $lastState = 'ok'
            $State.LastWindow = $win

            $hits = -1
            try { $hits = [McWin32]::CountVisibleSamples($win.Handle) } catch { $hits = -1 }
            if ($hits -ge 0 -and $hits -lt 5) {
                $State.OccludedFrames++
                if (-not $State.Occluded) {
                    $State.Occluded = $true
                    Add-Event ('窗口可能被遮挡：可见采样 {0}/5，截图可能包含其他窗口' -f $hits)
                }
            } elseif ($State.Occluded) {
                $State.Occluded = $false
                Add-Event '遮挡解除'
            }

            try {
                $shot = Invoke-WindowCapture -Window $win
                if ($shot.Hash -eq $State.LastHash) {
                    $State.ShotsDuplicate++
                    $line = ('[{0}] 画面与上一张相同，跳过（累计去重 {1} 次）' -f (Get-Date).ToString('HH:mm:ss'), $State.ShotsDuplicate)
                    Write-Host $line
                    Add-Progress $line
                } else {
                    $shotIndex++
                    $name = ('shot-{0:0000}-{1}.png' -f $shotIndex, (Get-Date).ToString('yyyyMMdd-HHmmss'))
                    [System.IO.File]::WriteAllBytes((Join-Path $script:OutDir $name), $shot.Bytes)
                    $State.LastHash = $shot.Hash
                    $State.ShotsSaved++
                    $kb = $shot.Bytes.Length / 1KB
                    $line = ('[{0}] 保存 {1}  {2}x{3}  {4:N0} KB' -f (Get-Date).ToString('HH:mm:ss'), $name, $shot.Width, $shot.Height, $kb)
                    Write-Host $line
                    Add-Progress $line
                }
            } catch {
                $State.CaptureErrors++
                Add-Event ('截图失败（累计 {0} 次）：{1}' -f $State.CaptureErrors, $_.Exception.Message)
            }
        }

        $waitMs = [int]($IntervalSec * 1000 - $iterSw.Elapsed.TotalMilliseconds)
        if ($waitMs -gt 50) { Start-Sleep -Milliseconds $waitMs }
    }
}

# ---------------------------------------------------------------- 主流程
Write-Host '============================================================'
Write-Host ('Goety: Revelation 客户端截图脚本 v{0}' -f $script:ScriptVersion)
Write-Host ('游戏目录 : {0}' -f $GameDir)
Write-Host ('输出目录 : {0}' -f $script:OutDir)
if ($SelfTest) {
    Write-Host '模式     : 自检'
} else {
    $label = ('{0} 分钟' -f $DurationMin)
    if ($DurationMin -le 0) { $label = '直到窗口消失' }
    Write-Host ('间隔/时长: {0} 秒 / {1}' -f $IntervalSec, $label)
}
Write-Host ('窗口关键字: 标题包含 "{0}"，进程为 javaw/java' -f $TitleMatch)
Write-Host '============================================================'

$script:GameDirKey = Normalize-PathKey $GameDir

try {
    Initialize-Environment
    if ($SelfTest) {
        Invoke-SelfTest
    } else {
        Start-CaptureSession
    }
} catch {
    $script:Reason = ('运行异常：' + $_.Exception.Message)
    $script:ExitCode = 1
    Write-Host ''
    Write-Host ('运行异常：' + $_.Exception.Message) -ForegroundColor Red
    Write-ErrorLog -ErrorRecord $_ -Stage '主流程'
} finally {
    try {
        Complete-Session -Reason $script:Reason
    } catch {
        if ($script:ExitCode -eq 0) { $script:ExitCode = 1 }
        try { Write-ErrorLog -ErrorRecord $_ -Stage 'Complete-Session' } catch { }
    }
}

if ($script:ExitCode -ne 0) {
    Write-Host ('退出码 {0}（1=异常，2=环境不可用，3=自检未找到窗口，4=自检截图失败）' -f $script:ExitCode)
    exit $script:ExitCode
}

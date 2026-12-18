param(
    [int]$Pid_ = 0,
    [string]$Path = "463:126>499:126",
    [int]$Dwell = 150,
    [string]$Tag = "sdrag",
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\e2e_survival"
)

Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SDrag {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll")] public static extern void mouse_event(uint flags, int dx, int dy, uint data, UIntPtr extra);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("user32.dll")] public static extern IntPtr GetWindowThreadProcessId(IntPtr h, IntPtr p);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
[SDrag]::SetProcessDPIAware() | Out-Null

$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "NO_PROCESS"; exit 1 }
$h = $p.MainWindowHandle
[SDrag]::ShowWindow($h, 9) | Out-Null
Start-Sleep -Milliseconds 120
[SDrag]::SetForegroundWindow($h) | Out-Null
$fg = [SDrag]::GetForegroundWindow()
if ($fg -ne $h) {
    $fgT = [SDrag]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
    $myT = [SDrag]::GetCurrentThreadId()
    [SDrag]::AttachThreadInput($myT, $fgT, $true) | Out-Null
    [SDrag]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 200
    [SDrag]::AttachThreadInput($myT, $fgT, $false) | Out-Null
}
Start-Sleep -Milliseconds 250

function Shot([string]$name) {
    $gp = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
    if (-not $gp) { return }
    $hw = $gp.MainWindowHandle
    $r = New-Object SDrag+RECT
    [SDrag]::GetClientRect($hw, [ref]$r) | Out-Null
    $pt = New-Object SDrag+POINT
    $pt.X = 0; $pt.Y = 0
    [SDrag]::ClientToScreen($hw, [ref]$pt) | Out-Null
    $w = $r.R - $r.L; $hh = $r.B - $r.T
    $bmp = New-Object System.Drawing.Bitmap($w, $hh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $full = Join-Path $OutDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output ("SHOT=" + $full)
}

function ToScreen([int]$x, [int]$y) {
    $pt = New-Object SDrag+POINT
    $pt.X = $x; $pt.Y = $y
    [SDrag]::ClientToScreen($h, [ref]$pt) | Out-Null
    return $pt
}

if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir -Force | Out-Null }

$pts = @()
foreach ($seg in $Path.Split(">")) {
    $kv = $seg.Trim().Split(":")
    $pts += ,@([int]$kv[0], [int]$kv[1])
}
Write-Output ("FG_MATCH=" + ([SDrag]::GetForegroundWindow() -eq $h) + " PTS=" + $pts.Count + " PATH=" + $Path)

$s0 = ToScreen $pts[0][0] $pts[0][1]
[SDrag]::SetCursorPos($s0.X, $s0.Y) | Out-Null
Start-Sleep -Milliseconds 350

$downOk = $false
$upOk = $false
try {
    [SDrag]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    $downOk = $true
    Write-Output "SI_DOWN=1"
    Start-Sleep -Milliseconds 220
    for ($i = 1; $i -lt $pts.Count; $i++) {
        $sp = ToScreen $pts[$i][0] $pts[$i][1]
        [SDrag]::SetCursorPos($sp.X, $sp.Y) | Out-Null
        Write-Output ("SI_MOVE=" + $pts[$i][0] + "," + $pts[$i][1])
        Start-Sleep -Milliseconds $Dwell
    }
}
finally {
    [SDrag]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    $upOk = $true
    Write-Output "SI_UP=1"
}
Start-Sleep -Milliseconds 500
Shot ($Tag + "_after.png")
Write-Output $(if ($downOk -and $upOk) { "RESULT=PASS" } else { "RESULT=FAIL" })
[Environment]::Exit(0)

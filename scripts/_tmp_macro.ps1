param([int]$TargetPid = 0, [string]$B64 = "", [string]$ShotDir = "C:\Users\1\Documents\Goety-Revelation\_compare\dim_audit_20261201\shots", [string]$Prefix = "macro", [int]$CharDelayMs = 10, [int]$SubmitWaitMs = 1000, [switch]$NoEsc)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class MM {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
[MM]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[MM]::ShowWindow($h, 9) | Out-Null
$fg = [MM]::GetForegroundWindow(); $dummy = 0
$fgT = [MM]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [MM]::GetCurrentThreadId()
[MM]::AttachThreadInput($me, $fgT, $true) | Out-Null
[MM]::BringWindowToTop($h) | Out-Null
[MM]::SetForegroundWindow($h) | Out-Null
[MM]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 1000
function Snap([string]$name) {
    $r = New-Object MM+RECT
    [MM]::GetClientRect($h, [ref]$r) | Out-Null
    $pt = New-Object MM+POINT
    [MM]::ClientToScreen($h, [ref]$pt) | Out-Null
    $w = $r.R - $r.L; $hh = $r.B - $r.T
    $bmp = New-Object System.Drawing.Bitmap($w, $hh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    if (-not (Test-Path $ShotDir)) { New-Item -ItemType Directory -Path $ShotDir -Force | Out-Null }
    $full = Join-Path $ShotDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output ("SHOT=" + $full)
}
function Key($vk) {
    [MM]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 50
    [MM]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0010001) | Out-Null
}
if (-not $NoEsc) {
    Key 0x1B
    Start-Sleep -Milliseconds 1500
}
Snap ($Prefix + "_pre.png")
$text = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($B64))
$lines = $text -split "`n"
$lp = [IntPtr]0x00140001
$n = 0
foreach ($line in $lines) {
    $t = $line.TrimEnd("`r")
    if ($t -eq "") { continue }
    [MM]::PostMessage($h, 0x0100, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [MM]::PostMessage($h, 0x0101, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds 650
    foreach ($ch in $t.ToCharArray()) {
        [MM]::PostMessage($h, 0x0102, [IntPtr][int]$ch, $lp) | Out-Null
        Start-Sleep -Milliseconds $CharDelayMs
    }
    [MM]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
    Start-Sleep -Milliseconds 60
    [MM]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
    Start-Sleep -Milliseconds $SubmitWaitMs
    $n++
}
Start-Sleep -Milliseconds 300
Snap ($Prefix + "_post.png")
Write-Output ("sent $n commands")

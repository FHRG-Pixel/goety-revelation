param([int]$TargetPid = 0, [string]$Keys = "", [string]$Shot = "", [int]$PreWait = 1000, [int]$Gap = 900, [int]$TailWait = 1500)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class PR {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L,T,R,B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X,Y; }
}
"@
[PR]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[PR]::ShowWindow($h, 9) | Out-Null
$fg = [PR]::GetForegroundWindow(); $dummy = 0
$fgT = [PR]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [PR]::GetCurrentThreadId()
[PR]::AttachThreadInput($me, $fgT, $true) | Out-Null
[PR]::BringWindowToTop($h) | Out-Null
[PR]::SetForegroundWindow($h) | Out-Null
[PR]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds $PreWait
function Key($vk) {
    [PR]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 50
    [PR]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0010001) | Out-Null
    Start-Sleep -Milliseconds $Gap
}
foreach ($k in ($Keys -split ',')) {
    if ($k.Trim() -eq '') { continue }
    Key ([Convert]::ToInt32($k.Trim(), 16))
}
Start-Sleep -Milliseconds $TailWait
if ($Shot -ne '') {
    $r = New-Object PR+RECT
    [PR]::GetClientRect($h, [ref]$r) | Out-Null
    $pt = New-Object PR+POINT
    [PR]::ClientToScreen($h, [ref]$pt) | Out-Null
    $w = [int]($r.R - $r.L); $hh = [int]($r.B - $r.T)
    $bmp = New-Object System.Drawing.Bitmap($w, $hh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $bmp.Save($Shot, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    "SHOT=$Shot"
}
"keys=$Keys"

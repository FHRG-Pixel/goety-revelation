param([int]$TargetPid = 0, [string]$Keys = "", [switch]$RClick, [switch]$LClick, [string]$Shot = "", [int]$PreWait = 900, [int]$Gap = 700, [int]$ClickWait = 1200, [int]$TailWait = 1500)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class US {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, IntPtr e);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L,T,R,B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X,Y; }
}
"@
[US]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[US]::ShowWindow($h, 9) | Out-Null
$fg = [US]::GetForegroundWindow(); $dummy = 0
$fgT = [US]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [US]::GetCurrentThreadId()
[US]::AttachThreadInput($me, $fgT, $true) | Out-Null
[US]::BringWindowToTop($h) | Out-Null
[US]::SetForegroundWindow($h) | Out-Null
[US]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds $PreWait
function Key($vk) {
    [US]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 60
    [US]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0010001) | Out-Null
    Start-Sleep -Milliseconds $Gap
}
foreach ($k in ($Keys -split ',')) {
    if ($k.Trim() -eq '') { continue }
    Key ([Convert]::ToInt32($k.Trim(), 16))
}
$r = New-Object US+RECT
[US]::GetClientRect($h, [ref]$r) | Out-Null
$pt = New-Object US+POINT
[US]::ClientToScreen($h, [ref]$pt) | Out-Null
$cx = $pt.X + [int](($r.R - $r.L) / 2)
$cy = $pt.Y + [int](($r.B - $r.T) / 2)
if ($RClick) {
    [US]::SetCursorPos($cx, $cy) | Out-Null
    Start-Sleep -Milliseconds 250
    [US]::mouse_event(0x0008, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds 90
    [US]::mouse_event(0x0010, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds $ClickWait
}
if ($LClick) {
    [US]::SetCursorPos($cx, $cy) | Out-Null
    Start-Sleep -Milliseconds 250
    [US]::mouse_event(0x0002, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds 90
    [US]::mouse_event(0x0004, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds $ClickWait
}
Start-Sleep -Milliseconds $TailWait
if ($Shot -ne '') {
    $bmp = New-Object System.Drawing.Bitmap([int]($r.R - $r.L), [int]($r.B - $r.T))
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $bmp.Save($Shot, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    "SHOT=$Shot"
}
"done keys=$Keys rclick=$RClick lclick=$LClick"

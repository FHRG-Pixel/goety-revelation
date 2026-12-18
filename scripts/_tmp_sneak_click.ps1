param([int]$TargetPid = 0, [int]$Count = 6, [int]$GapMs = 350)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SKC {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
}
"@
[SKC]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[SKC]::ShowWindow($h, 9) | Out-Null
$fg = [SKC]::GetForegroundWindow(); $dummy = 0
$fgT = [SKC]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [SKC]::GetCurrentThreadId()
[SKC]::AttachThreadInput($me, $fgT, $true) | Out-Null
[SKC]::BringWindowToTop($h) | Out-Null
[SKC]::SetForegroundWindow($h) | Out-Null
[SKC]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 400
$r = New-Object 'SKC+RECT'
[SKC]::GetClientRect($h, [ref]$r) | Out-Null
$x = [int](($r.R - $r.L) / 2); $y = [int](($r.B - $r.T) / 2)
$lp = [IntPtr]((($y -shl 16) -bor ($x -band 0xFFFF)))
[SKC]::PostMessage($h, 0x0100, [IntPtr]0x10, [IntPtr]0x002A0001) | Out-Null
Start-Sleep -Milliseconds 250
for ($i = 0; $i -lt $Count; $i++) {
    [SKC]::PostMessage($h, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 130
    [SKC]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds $GapMs
}
[SKC]::PostMessage($h, 0x0101, [IntPtr]0x10, [IntPtr]0xC02A0001) | Out-Null
"sneak-clicked x=$x y=$y count=$Count"

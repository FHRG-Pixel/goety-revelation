param([int]$TargetPid = 0, [int]$Count = 1, [int]$GapMs = 500, [switch]$Real)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class RC {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, IntPtr e);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
[RC]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[RC]::ShowWindow($h, 9) | Out-Null
$fg = [RC]::GetForegroundWindow(); $dummy = 0
$fgT = [RC]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [RC]::GetCurrentThreadId()
[RC]::AttachThreadInput($me, $fgT, $true) | Out-Null
[RC]::BringWindowToTop($h) | Out-Null
[RC]::SetForegroundWindow($h) | Out-Null
[RC]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 400
$r = New-Object RC+RECT
[RC]::GetClientRect($h, [ref]$r) | Out-Null
$w = $r.R - $r.L; $hh = $r.B - $r.T
$x = [int]($w / 2); $y = [int]($hh / 2)
$pt = New-Object RC+POINT
$pt.X = $x; $pt.Y = $y
[RC]::ClientToScreen($h, [ref]$pt) | Out-Null
for ($i = 0; $i -lt $Count; $i++) {
    if ($Real) {
        [RC]::SetCursorPos($pt.X, $pt.Y) | Out-Null
        Start-Sleep -Milliseconds 120
        [RC]::mouse_event(0x0008, 0, 0, 0, [IntPtr]::Zero) | Out-Null
        Start-Sleep -Milliseconds 60
        [RC]::mouse_event(0x0010, 0, 0, 0, [IntPtr]::Zero) | Out-Null
    } else {
        $lp = [IntPtr]((($y -shl 16) -bor ($x -band 0xFFFF)))
        [RC]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
        Start-Sleep -Milliseconds 60
        [RC]::PostMessage($h, 0x0204, [IntPtr]2, $lp) | Out-Null
        Start-Sleep -Milliseconds 90
        [RC]::PostMessage($h, 0x0205, [IntPtr]0, $lp) | Out-Null
    }
    Start-Sleep -Milliseconds $GapMs
}
"rclick x=$x y=$y count=$Count real=$Real client=${w}x${hh}"

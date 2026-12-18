param([int]$TargetPid = 0, [int]$Vk = 0x1B)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class K1 {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
}
"@
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[K1]::ShowWindow($h, 9) | Out-Null
$fg = [K1]::GetForegroundWindow(); $dummy = 0
$fgT = [K1]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [K1]::GetCurrentThreadId()
[K1]::AttachThreadInput($me, $fgT, $true) | Out-Null
[K1]::BringWindowToTop($h) | Out-Null
[K1]::SetForegroundWindow($h) | Out-Null
[K1]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 300
[K1]::PostMessage($h, 0x0100, [IntPtr]$Vk, [IntPtr]0x00010001) | Out-Null
Start-Sleep -Milliseconds 60
[K1]::PostMessage($h, 0x0101, [IntPtr]$Vk, [IntPtr]0xC0010001) | Out-Null
Start-Sleep -Milliseconds 600
"key 0x{0:X} sent" -f $Vk

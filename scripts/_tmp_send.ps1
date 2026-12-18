param([int]$TargetPid = 0, [string]$Text = "", [int]$WaitMs = 800, [switch]$EscFirst)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class KS {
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
[KS]::ShowWindow($h, 9) | Out-Null
$fg = [KS]::GetForegroundWindow(); $dummy = 0
$fgT = [KS]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [KS]::GetCurrentThreadId()
[KS]::AttachThreadInput($me, $fgT, $true) | Out-Null
[KS]::BringWindowToTop($h) | Out-Null
[KS]::SetForegroundWindow($h) | Out-Null
[KS]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 250
if ($EscFirst) {
    [KS]::PostMessage($h, 0x0100, [IntPtr]0x1B, [IntPtr]0x00010001) | Out-Null
    [KS]::PostMessage($h, 0x0101, [IntPtr]0x1B, [IntPtr]0xC0010001) | Out-Null
    Start-Sleep -Milliseconds 400
}
$lp = [IntPtr]0x00140001
[KS]::PostMessage($h, 0x0100, [IntPtr]0x54, $lp) | Out-Null
Start-Sleep -Milliseconds 60
[KS]::PostMessage($h, 0x0101, [IntPtr]0x54, $lp) | Out-Null
Start-Sleep -Milliseconds 350
foreach ($ch in $Text.ToCharArray()) {
    [KS]::PostMessage($h, 0x0102, [IntPtr][int]$ch, $lp) | Out-Null
    Start-Sleep -Milliseconds 8
}
Start-Sleep -Milliseconds 120
[KS]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
Start-Sleep -Milliseconds 40
[KS]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
Start-Sleep -Milliseconds $WaitMs
"sent: $Text"

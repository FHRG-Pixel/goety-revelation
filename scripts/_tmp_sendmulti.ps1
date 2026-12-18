param([int]$TargetPid = 0, [string]$B64 = "", [int]$WaitMs = 450)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SM {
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
[SM]::ShowWindow($h, 9) | Out-Null
$fg = [SM]::GetForegroundWindow(); $dummy = 0
$fgT = [SM]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [SM]::GetCurrentThreadId()
[SM]::AttachThreadInput($me, $fgT, $true) | Out-Null
[SM]::BringWindowToTop($h) | Out-Null
[SM]::SetForegroundWindow($h) | Out-Null
[SM]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 500
$text = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($B64))
$lines = $text -split "`n"
$lp = [IntPtr]0x00140001
$n = 0
foreach ($line in $lines) {
    $t = $line.TrimEnd("`r")
    if ($t -eq "") { continue }
    [SM]::PostMessage($h, 0x0100, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds 100
    [SM]::PostMessage($h, 0x0101, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds 350
    foreach ($ch in $t.ToCharArray()) {
        [SM]::PostMessage($h, 0x0102, [IntPtr][int]$ch, $lp) | Out-Null
        Start-Sleep -Milliseconds 6
    }
    Start-Sleep -Milliseconds 100
    [SM]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
    Start-Sleep -Milliseconds 40
    [SM]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
    Start-Sleep -Milliseconds $WaitMs
    $n++
}
"sent $n commands"

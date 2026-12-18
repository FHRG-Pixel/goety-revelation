param([int]$TargetPid = 0, [string]$Text = "", [int]$WaitMs = 1000, [string]$B64 = "")
if ($B64 -ne "") { $Text = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($B64)) }
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SC {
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
[SC]::ShowWindow($h, 9) | Out-Null
$fg = [SC]::GetForegroundWindow(); $dummy = 0
$fgT = [SC]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [SC]::GetCurrentThreadId()
[SC]::AttachThreadInput($me, $fgT, $true) | Out-Null
[SC]::BringWindowToTop($h) | Out-Null
[SC]::SetForegroundWindow($h) | Out-Null
[SC]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 700
$lp = [IntPtr]0x00140001
[SC]::PostMessage($h, 0x0100, [IntPtr]0xBF, $lp) | Out-Null
Start-Sleep -Milliseconds 120
[SC]::PostMessage($h, 0x0101, [IntPtr]0xBF, $lp) | Out-Null
Start-Sleep -Milliseconds 600
foreach ($ch in $Text.ToCharArray()) {
    [SC]::PostMessage($h, 0x0102, [IntPtr][int]$ch, $lp) | Out-Null
    Start-Sleep -Milliseconds 10
}
Start-Sleep -Milliseconds 200
[SC]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
Start-Sleep -Milliseconds 40
[SC]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
Start-Sleep -Milliseconds $WaitMs
"sent /$Text"

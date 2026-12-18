param([int]$Pid_ = 0, [string]$File = "", [int]$WaitMs = 160)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WCMDS {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WCMDS]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 200
[WCMDS]::PostMessage($h, 0x0006, [IntPtr]1, [IntPtr]0) | Out-Null
[WCMDS]::PostMessage($h, 0x0007, [IntPtr]0, [IntPtr]0) | Out-Null
Start-Sleep -Milliseconds 250
function SendCmd([string]$t) {
    [WCMDS]::PostMessage($h, 0x0100, [IntPtr]0x54, [IntPtr]0x00140001) | Out-Null
    Start-Sleep -Milliseconds 40
    [WCMDS]::PostMessage($h, 0x0101, [IntPtr]0x54, [IntPtr]0xC0140001) | Out-Null
    Start-Sleep -Milliseconds 260
    foreach ($ch in $t.ToCharArray()) {
        [WCMDS]::PostMessage($h, 0x0102, [IntPtr][int]$ch, [IntPtr]0x00140001) | Out-Null
        Start-Sleep -Milliseconds 3
    }
    Start-Sleep -Milliseconds 80
    [WCMDS]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
    Start-Sleep -Milliseconds 30
    [WCMDS]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
    Start-Sleep -Milliseconds $WaitMs
}
$lines = Get-Content -Path $File | Where-Object { $_.Trim() -ne "" -and -not $_.Trim().StartsWith("#") }
foreach ($l in $lines) { SendCmd $l.Trim(); Write-Output ("ok: " + $l.Trim()) }

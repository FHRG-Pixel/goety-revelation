param([int]$Pid_ = 0, [int]$HoldMs = 1500, [int]$PreMs = 500)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SB2 {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
for ($i = 0; $i -lt 8 -and [SB2]::GetForegroundWindow() -ne $h; $i++) {
    [SB2]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 250
    if ([SB2]::GetForegroundWindow() -ne $h) {
        [SB2]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
        [SB2]::keybd_event(0x09, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 60
        [SB2]::keybd_event(0x09, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
        [SB2]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 700
    }
}
if ([SB2]::GetForegroundWindow() -ne $h) { "focus failed"; exit 1 }
Start-Sleep -Milliseconds 300
$lp = [IntPtr]((360 -shl 16) -bor 512)
[SB2]::keybd_event(0x10, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds $PreMs
[SB2]::PostMessage($h, 0x0201, [IntPtr]0x0001, $lp) | Out-Null
Start-Sleep -Milliseconds $HoldMs
[SB2]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
Start-Sleep -Milliseconds 200
[SB2]::keybd_event(0x10, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 400
"sneak+postclick done"

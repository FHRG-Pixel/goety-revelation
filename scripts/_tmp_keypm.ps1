param([int]$Pid_ = 0, [int]$Vk = 0x72, [int]$HoldMs = 60)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WKP {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WKP]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 250
[WKP]::PostMessage($h, 0x0006, [IntPtr]1, [IntPtr]0) | Out-Null
[WKP]::PostMessage($h, 0x0007, [IntPtr]0, [IntPtr]0) | Out-Null
Start-Sleep -Milliseconds 200
[WKP]::PostMessage($h, 0x0100, [IntPtr]$Vk, [IntPtr]0x00000001) | Out-Null
Start-Sleep -Milliseconds $HoldMs
[WKP]::PostMessage($h, 0x0101, [IntPtr]$Vk, [IntPtr]0xC0000001) | Out-Null
Start-Sleep -Milliseconds 400
"pm-key sent vk=$Vk"

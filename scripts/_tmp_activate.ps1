param([int]$Pid_ = 0, [int]$Vk = 0x1B)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WA {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WA]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 300
[WA]::PostMessage($h, 0x0006, [IntPtr]1, [IntPtr]0) | Out-Null
Start-Sleep -Milliseconds 120
[WA]::PostMessage($h, 0x0007, [IntPtr]0, [IntPtr]0) | Out-Null
Start-Sleep -Milliseconds 200
[WA]::PostMessage($h, 0x0100, [IntPtr]$Vk, [IntPtr]0x00000001) | Out-Null
Start-Sleep -Milliseconds 80
[WA]::PostMessage($h, 0x0101, [IntPtr]$Vk, [IntPtr]0xC0000001) | Out-Null
Start-Sleep -Milliseconds 200
[WA]::keybd_event([byte]$Vk, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 80
[WA]::keybd_event([byte]$Vk, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 800
"activate+key sent hWnd=$h vk=$Vk fg=$([WA]::GetForegroundWindow())"

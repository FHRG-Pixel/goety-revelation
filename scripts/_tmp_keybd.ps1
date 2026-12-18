param([int]$Pid_ = 0, [int]$Vk = 0x1B)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WKBD {
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WKBD]::ShowWindow($h, 9) | Out-Null
[WKBD]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 600
[WKBD]::keybd_event([byte]$Vk, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 90
[WKBD]::keybd_event([byte]$Vk, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 800
"kbd sent vk=$Vk fg=$([WKBD]::GetForegroundWindow())"

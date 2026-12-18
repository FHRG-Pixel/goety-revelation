param([int]$Pid_, [string]$Path)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class KBW {
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
[KBW]::ShowWindow($h, 9) | Out-Null
[KBW]::SwitchToThisWindow($h, $true)
[KBW]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 600
[KBW]::keybd_event(0x57, 0, 0, [UIntPtr]::Zero)   # W down
Start-Sleep -Milliseconds 650
& powershell -NoProfile -ExecutionPolicy Bypass -File "C:\Users\1\Documents\Goety-Revelation\_tmp_postcmd.ps1" -Pid_ $Pid_ -Shot -Path $Path
Start-Sleep -Milliseconds 150
[KBW]::keybd_event(0x57, 0, 2, [UIntPtr]::Zero)   # W up
Write-Output "walk-shot saved: $Path"

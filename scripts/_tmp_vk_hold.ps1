param(
    [int]$Pid_ = 0,
    [string]$Vk = "0x4E",
    [int]$HoldMs = 90,
    [switch]$Shot,
    [int]$ShotAtMs = 0,
    [string]$Path = "C:\Users\1\Documents\Goety-Revelation\_vk_shot.png",
    [int]$PreDelayMs = 150
)
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32VkHold {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT lpRect);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
}
"@
function Get-GameWindow {
    param([int]$ProcessId)
    if ($ProcessId -gt 0) {
        return (Get-Process -Id $ProcessId -ErrorAction SilentlyContinue).MainWindowHandle
    }
    return (Get-Process javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*Minecraft*" } | Select-Object -First 1).MainWindowHandle
}
$hWnd = Get-GameWindow -ProcessId $Pid_
if ($hWnd -eq [IntPtr]::Zero) { Write-Output "no-window"; exit 1 }
[Win32VkHold]::SetProcessDPIAware() | Out-Null
try { (New-Object -ComObject WScript.Shell).AppActivate($Pid_) | Out-Null } catch { }
[Win32VkHold]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 60
[Win32VkHold]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
[Win32VkHold]::ShowWindow($hWnd, 9) | Out-Null
[Win32VkHold]::SwitchToThisWindow($hWnd, $true)
$sfw = [Win32VkHold]::SetForegroundWindow($hWnd)
$fg = [Win32VkHold]::GetForegroundWindow()
Write-Output "SetForegroundWindow=$sfw foreground=$fg match=$($fg -eq $hWnd)"
Start-Sleep -Milliseconds $PreDelayMs
function Save-WindowShot([string]$p) {
    $rect = New-Object Win32VkHold+RECT
    [Win32VkHold]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $w = $rect.Right - $rect.Left; $h = $rect.Bottom - $rect.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bmp.Size)
    $bmp.Save($p, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output "saved: $p ($w x $h)"
}
$code = [byte]([Convert]::ToInt32($Vk, 16))
[Win32VkHold]::keybd_event($code, 0, 0, [UIntPtr]::Zero)
if ($ShotAtMs -gt 0) { Start-Sleep -Milliseconds $ShotAtMs; Save-WindowShot $Path; Start-Sleep -Milliseconds ([Math]::Max(0, $HoldMs - $ShotAtMs)) }
else { Start-Sleep -Milliseconds $HoldMs }
[Win32VkHold]::keybd_event($code, 0, 2, [UIntPtr]::Zero)
Write-Output ("held vk=0x{0:X2} for {1} ms" -f $code, $HoldMs)
Start-Sleep -Milliseconds 250
if ($Shot -and $ShotAtMs -le 0) {
    $rect = New-Object Win32VkHold+RECT
    [Win32VkHold]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $w = $rect.Right - $rect.Left; $h = $rect.Bottom - $rect.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bmp.Size)
    $bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output "saved: $Path ($w x $h)"
}

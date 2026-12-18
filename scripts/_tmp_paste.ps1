param([int]$Pid_, [string]$Text, [string]$OutDir, [string]$Shot)
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32Paste {
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int n);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT lpRect);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT lpPoint);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
if ($h -eq [IntPtr]::Zero) { Write-Output "no-window"; exit 1 }
[Win32Paste]::ShowWindow($h, 9) | Out-Null
[Win32Paste]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 400
Set-Clipboard -Value $Text
Start-Sleep -Milliseconds 200
function Tap([byte]$vk) {
    [Win32Paste]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 40
    [Win32Paste]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
}
# Ctrl+A
[Win32Paste]::keybd_event([byte]0x11, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
Tap 0x41
[Win32Paste]::keybd_event([byte]0x11, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 120
# Ctrl+V
[Win32Paste]::keybd_event([byte]0x11, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
Tap 0x56
[Win32Paste]::keybd_event([byte]0x11, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 1200
$cr = New-Object Win32Paste+RECT
[Win32Paste]::GetClientRect($h, [ref]$cr) | Out-Null
$pt = New-Object Win32Paste+POINT
$pt.X = 0; $pt.Y = 0
[Win32Paste]::ClientToScreen($h, [ref]$pt) | Out-Null
$w = $cr.Right - $cr.Left; $ht = $cr.Bottom - $cr.Top
$bmp = New-Object System.Drawing.Bitmap($w, $ht)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
$full = Join-Path $OutDir $Shot
$bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose()
Write-Output ("pasted: " + $Text)
Write-Output ("shot: " + $full)

param([string]$Text = "", [int]$Pid_ = 0, [string]$Path = "C:\Users\1\Documents\Goety-Revelation\_post_shot.png", [switch]$Shot, [switch]$Enter = $true, [string]$Key = "", [string]$LClick = "", [string]$Move = "", [string]$PostClick = "")
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32PC {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int X, int Y);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
    [DllImport("user32.dll")] public static extern void mouse_event(uint dwFlags, uint dx, uint dy, uint dwData, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT lpRect);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT lpPoint);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
function PK([int]$vk) {
    [Win32PC]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]1) | Out-Null
    Start-Sleep -Milliseconds 30
    [Win32PC]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0000001) | Out-Null
    Start-Sleep -Milliseconds 40
}
function PCH([char]$c) {
    [Win32PC]::PostMessage($h, 0x0102, [IntPtr][int]$c, [IntPtr]1) | Out-Null
    Start-Sleep -Milliseconds 15
}
if ($Shot) {
    [Win32PC]::SetProcessDPIAware() | Out-Null
    $cr = New-Object Win32PC+RECT
    [Win32PC]::GetClientRect($h, [ref]$cr) | Out-Null
    $pt = New-Object Win32PC+POINT
    $pt.X = 0; $pt.Y = 0
    [Win32PC]::ClientToScreen($h, [ref]$pt) | Out-Null
    $w = $cr.Right - $cr.Left; $ht = $cr.Bottom - $cr.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $ht)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output "saved: $Path ($w x $ht)"
    exit 0
}
if ($Move -ne "") {
    [Win32PC]::SetProcessDPIAware() | Out-Null
    $pt2 = New-Object Win32PC+POINT
    $pt2.X = 0; $pt2.Y = 0
    [Win32PC]::ClientToScreen($h, [ref]$pt2) | Out-Null
    $mv = $Move.Split(",")
    [Win32PC]::SetCursorPos($pt2.X + [int]$mv[0], $pt2.Y + [int]$mv[1]) | Out-Null
    Write-Output ("moved to client " + $Move)
    exit 0
}
if ($LClick -ne "") {
    [Win32PC]::SetProcessDPIAware() | Out-Null
    $pt = New-Object Win32PC+POINT
    $pt.X = 0; $pt.Y = 0
    [Win32PC]::ClientToScreen($h, [ref]$pt) | Out-Null
    $parts = $LClick.Split(",")
    [Win32PC]::SwitchToThisWindow($h, $true)
    [Win32PC]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 300
    [Win32PC]::SetCursorPos($pt.X + [int]$parts[0], $pt.Y + [int]$parts[1]) | Out-Null
    Start-Sleep -Milliseconds 250
    [Win32PC]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 220
    [Win32PC]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output ("left-clicked client " + $LClick)
    exit 0
}
if ($PostClick -ne "") {
    $parts = $PostClick.Split(",")
    $cx = [int]$parts[0]; $cy = [int]$parts[1]
    $lp = [IntPtr](($cy -shl 16) -bor ($cx -band 0xFFFF))
    [Win32PC]::SetForegroundWindow($h) | Out-Null
    [Win32PC]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32PC]::PostMessage($h, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32PC]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
    Write-Output ("post-clicked client " + $PostClick)
    exit 0
}
if ($Key -ne "") {
    $vks = @{ "esc" = 0x1B; "t" = 0x54; "e" = 0x45; "f5" = 0x74; "enter" = 0x0D; "tab" = 0x09; "1" = 0x31; "2" = 0x32; "3" = 0x33; "4" = 0x34; "5" = 0x35; "6" = 0x36; "7" = 0x37; "8" = 0x38; "9" = 0x39 }
    if ($vks.ContainsKey($Key)) { PK $vks[$Key]; Write-Output ("key posted: " + $Key) } else { Write-Output ("unknown key: " + $Key) }
    exit 0
}
PK 0x54
Start-Sleep -Milliseconds 400
foreach ($ch in $Text.ToCharArray()) { PCH $ch }
Start-Sleep -Milliseconds 200
if ($Enter) { PK 0x0D }
Write-Output ("posted: " + $Text)

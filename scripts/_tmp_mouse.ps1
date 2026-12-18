param([int]$Pid_ = 0, [int]$X = 0, [int]$Y = 0, [int]$WaitMs = 600)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WMSE {
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X; public int Y; }
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT p);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int X, int Y);
    [DllImport("user32.dll")] public static extern void mouse_event(uint dwFlags, uint dx, uint dy, uint dwData, UIntPtr dwExtraInfo);
}
"@
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WMSE]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 400
$pt = New-Object WMSE+POINT
$pt.X = $X; $pt.Y = $Y
[WMSE]::ClientToScreen($h, [ref]$pt) | Out-Null
[WMSE]::SetCursorPos($pt.X, $pt.Y) | Out-Null
Start-Sleep -Milliseconds 250
[WMSE]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 90
[WMSE]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds $WaitMs
"mouse click screen=$($pt.X),$($pt.Y)"

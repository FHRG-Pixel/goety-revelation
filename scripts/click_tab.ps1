Add-Type -AssemblyName System.Windows.Forms
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class W {
  [DllImport("user32.dll")] public static extern IntPtr FindWindow(string c, string n);
  [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, IntPtr e);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$proc = Get-Process java -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
if (-not $proc) { Write-Output 'window not found'; exit 1 }
$hwnd = $proc.MainWindowHandle
[W]::SetForegroundWindow($hwnd) | Out-Null
Start-Sleep -Milliseconds 500
$r = New-Object W+RECT
[W]::GetClientRect($hwnd, [ref]$r) | Out-Null
$p = New-Object W+POINT
[W]::ClientToScreen($hwnd, [ref]$p) | Out-Null
$w = $r.R; $h = $r.B
Write-Output ("client {0}x{1} at {2},{3}" -f $w, $h, $p.X, $p.Y)
function ClickRel($rx, $ry) {
    $x = $p.X + [int]($w * $rx); $y = $p.Y + [int]($h * $ry)
    [W]::SetCursorPos($x, $y) | Out-Null
    Start-Sleep -Milliseconds 120
    [W]::mouse_event(0x0002, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    [W]::mouse_event(0x0004, 0, 0, 0, [IntPtr]::Zero)
    Start-Sleep -Milliseconds 350
    Write-Output ("clicked {0},{1}" -f $x, $y)
}
[System.Windows.Forms.SendKeys]::SendWait('e2e'); Start-Sleep -Seconds 2; [System.Windows.Forms.SendKeys]::SendWait('{F2}'); Start-Sleep -Milliseconds 1200

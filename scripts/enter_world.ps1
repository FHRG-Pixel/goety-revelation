Add-Type @"
using System;
using System.Runtime.InteropServices;
public class W4 {
  [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, uint d, IntPtr e);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
Add-Type -AssemblyName System.Windows.Forms
$proc = Get-Process java -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
$hwnd = $proc.MainWindowHandle
[W4]::SetForegroundWindow($hwnd) | Out-Null
Start-Sleep -Milliseconds 600
$r = New-Object W4+RECT; [W4]::GetClientRect($hwnd, [ref]$r) | Out-Null
$p = New-Object W4+POINT; [W4]::ClientToScreen($hwnd, [ref]$p) | Out-Null
# 清空搜索框（当前焦点在搜索框）
[System.Windows.Forms.SendKeys]::SendWait('^a')
Start-Sleep -Milliseconds 200
[System.Windows.Forms.SendKeys]::SendWait('{BACKSPACE}')
Start-Sleep -Milliseconds 400
[System.Windows.Forms.SendKeys]::SendWait('e2e')
Start-Sleep -Seconds 2
function ClickRel($rx, $ry, $times) {
    for ($i = 0; $i -lt $times; $i++) {
        $x = $p.X + [int]($r.R * $rx); $y = $p.Y + [int]($r.B * $ry)
        [W4]::SetCursorPos($x, $y) | Out-Null
        Start-Sleep -Milliseconds 150
        [W4]::mouse_event(0x0002, 0, 0, 0, [IntPtr]::Zero)
        Start-Sleep -Milliseconds 70
        [W4]::mouse_event(0x0004, 0, 0, 0, [IntPtr]::Zero)
        Start-Sleep -Milliseconds 300
    }
    Write-Output ("click {0},{1} x{2}" -f $x, $y, $times)
}
ClickRel 0.45 0.26 2
Start-Sleep -Seconds 35
[System.Windows.Forms.SendKeys]::SendWait('{F2}')
Start-Sleep -Milliseconds 1500
Write-Output 'done'

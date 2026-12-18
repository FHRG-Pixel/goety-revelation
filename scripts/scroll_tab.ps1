Add-Type @"
using System;
using System.Runtime.InteropServices;
public class W2 {
  [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, uint dx, uint dy, int d, IntPtr e);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
Add-Type -AssemblyName System.Windows.Forms
$proc = Get-Process java -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
$hwnd = $proc.MainWindowHandle
[W2]::SetForegroundWindow($hwnd) | Out-Null
Start-Sleep -Milliseconds 500
$r = New-Object W2+RECT; [W2]::GetClientRect($hwnd, [ref]$r) | Out-Null
$p = New-Object W2+POINT; [W2]::ClientToScreen($hwnd, [ref]$p) | Out-Null
$x = $p.X + [int]($r.R * 0.5); $y = $p.Y + [int]($r.B * 0.45)
[W2]::SetCursorPos($x, $y) | Out-Null
Start-Sleep -Milliseconds 200
for ($i = 0; $i -lt 12; $i++) { [W2]::mouse_event(0x0800, 0, 0, -120, [IntPtr]::Zero); Start-Sleep -Milliseconds 80 }
Start-Sleep -Milliseconds 600
[System.Windows.Forms.SendKeys]::SendWait('{F2}')
Start-Sleep -Milliseconds 1500
Write-Output 'scrolled and captured'

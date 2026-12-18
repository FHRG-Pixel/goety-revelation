Add-Type @'
using System;
using System.Runtime.InteropServices;
public class WDiag {
 [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
 [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT r);
 [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT p);
 [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT r);
 [DllImport("user32.dll")] public static extern bool GetCursorPos(out POINT p);
 [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left,Top,Right,Bottom; }
 [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X,Y; }
}
'@
$p = Get-Process -Id 8448
[WDiag]::SetProcessDPIAware() | Out-Null
$h = $p.MainWindowHandle
$cr = New-Object WDiag+RECT
[WDiag]::GetClientRect($h, [ref]$cr) | Out-Null
$wr = New-Object WDiag+RECT
[WDiag]::GetWindowRect($h, [ref]$wr) | Out-Null
$pt = New-Object WDiag+POINT
$pt.X = 0; $pt.Y = 0
[WDiag]::ClientToScreen($h, [ref]$pt) | Out-Null
$cur = New-Object WDiag+POINT
[WDiag]::GetCursorPos([ref]$cur) | Out-Null
$target = New-Object WDiag+POINT
$target.X = 284; $target.Y = 128
[WDiag]::ClientToScreen($h, [ref]$target) | Out-Null
Write-Output ("hwnd=" + $h)
Write-Output ("client=" + $cr.Left + "," + $cr.Top + " " + ($cr.Right - $cr.Left) + "x" + ($cr.Bottom - $cr.Top))
Write-Output ("window=" + $wr.Left + "," + $wr.Top + " " + ($wr.Right - $wr.Left) + "x" + ($wr.Bottom - $wr.Top))
Write-Output ("clientOrigin=" + $pt.X + "," + $pt.Y)
Write-Output ("cursor=" + $cur.X + "," + $cur.Y)
Write-Output ("target(284,128)->screen=" + $target.X + "," + $target.Y)

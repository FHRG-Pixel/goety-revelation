param([int]$TargetPid = 0, [int]$X = 40, [int]$Y = 40, [int]$W = 854, [int]$H = 480)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WPos {
    [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr z, int x, int y, int cx, int cy, uint flags);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
}
"@
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[WPos]::ShowWindow($h, 9) | Out-Null
[WPos]::SetWindowPos($h, [IntPtr]0, $X, $Y, $W, $H, 0x0040) | Out-Null
Start-Sleep -Milliseconds 500
$r = New-Object WPos+RECT
[WPos]::GetWindowRect($h, [ref]$r) | Out-Null
"rect=$($r.Left),$($r.Top),$($r.Right),$($r.Bottom)"

param([int]$TargetPid = 0, [int]$ClientX = 0, [int]$ClientY = 0)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class MC {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern bool ScreenToClient(IntPtr h, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
$lp = [IntPtr](($ClientY -shl 16) -bor ($ClientX -band 0xFFFF))
[MC]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
[MC]::PostMessage($h, 0x0201, [IntPtr]1, $lp) | Out-Null
Start-Sleep -Milliseconds 60
[MC]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
Start-Sleep -Milliseconds 500
"click $ClientX,$ClientY"

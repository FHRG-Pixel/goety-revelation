param([int]$TargetPid = 0)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class F3P {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
}
"@
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[F3P]::PostMessage($h, 0x0100, [IntPtr]0x72, [IntPtr]0x003D0001) | Out-Null
Start-Sleep -Milliseconds 80
[F3P]::PostMessage($h, 0x0100, [IntPtr]0x50, [IntPtr]0x00190001) | Out-Null
Start-Sleep -Milliseconds 60
[F3P]::PostMessage($h, 0x0101, [IntPtr]0x50, [IntPtr]0xC0190001) | Out-Null
Start-Sleep -Milliseconds 80
[F3P]::PostMessage($h, 0x0101, [IntPtr]0x72, [IntPtr]0xC03D0001) | Out-Null
Start-Sleep -Milliseconds 500
"F3+P sent"

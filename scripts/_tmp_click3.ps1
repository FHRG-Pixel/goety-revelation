param([int]$Pid_ = 0, [int]$HoldMs = 800, [switch]$Right)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class PM {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[PM]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 400
$lparam = [IntPtr]((360 -shl 16) -bor 512)
if ($Right) {
    [PM]::PostMessage($h, 0x0204, [IntPtr]0x0002, $lparam) | Out-Null
    Start-Sleep -Milliseconds $HoldMs
    [PM]::PostMessage($h, 0x0205, [IntPtr]0, $lparam) | Out-Null
} else {
    [PM]::PostMessage($h, 0x0201, [IntPtr]0x0001, $lparam) | Out-Null
    Start-Sleep -Milliseconds $HoldMs
    [PM]::PostMessage($h, 0x0202, [IntPtr]0, $lparam) | Out-Null
}
Start-Sleep -Milliseconds 300
"postmessage click done"

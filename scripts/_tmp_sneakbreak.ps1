param([int]$Pid_ = 0, [int]$HoldMs = 500)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WSB {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern void mouse_event(uint dwFlags, uint dx, uint dy, uint dwData, UIntPtr dwExtraInfo);
}
"@
function FgPid { $p = 0; [WSB]::GetWindowThreadProcessId([WSB]::GetForegroundWindow(), [ref]$p) | Out-Null; return $p }
$cur = FgPid
for ($i = 0; $i -lt 10 -and $cur -ne $Pid_; $i++) {
    [WSB]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
    [WSB]::keybd_event(0x09, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 60
    [WSB]::keybd_event(0x09, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
    [WSB]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 700
    $cur = FgPid
}
if ($cur -ne $Pid_) { "focus failed"; exit 1 }
Start-Sleep -Milliseconds 400
[WSB]::keybd_event(0x10, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 150
[WSB]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds $HoldMs
[WSB]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 150
[WSB]::keybd_event(0x10, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 300
"shift-click done"

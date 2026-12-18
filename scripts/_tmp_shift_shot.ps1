param([int]$Pid_ = 0, [int]$HoldMs = 1500)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WSH {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
}
"@
function FgPid { $p = 0; [WSH]::GetWindowThreadProcessId([WSH]::GetForegroundWindow(), [ref]$p) | Out-Null; return $p }
$cur = FgPid
for ($i = 0; $i -lt 10 -and $cur -ne $Pid_; $i++) {
    [WSH]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
    [WSH]::keybd_event(0x09, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 60
    [WSH]::keybd_event(0x09, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
    [WSH]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 700
    $cur = FgPid
}
if ($cur -ne $Pid_) { "focus failed"; exit 1 }
Start-Sleep -Milliseconds 500
[WSH]::keybd_event(0x10, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds $HoldMs
[WSH]::keybd_event(0x71, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 60
[WSH]::keybd_event(0x71, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 700
[WSH]::keybd_event(0x10, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 300
"shift-hold shot done"

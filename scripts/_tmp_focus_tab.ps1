param([int]$Pid_ = 0, [int]$Vk = 0x1B)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WF {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
}
"@
function FgPid { $p=0; [WF]::GetWindowThreadProcessId([WF]::GetForegroundWindow(), [ref]$p) | Out-Null; return $p }
$cur = FgPid
Write-Output "start fg pid=$cur target=$Pid_"
for ($i=0; $i -lt 10 -and $cur -ne $Pid_; $i++) {
    [WF]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 40
    [WF]::keybd_event(0x09, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    [WF]::keybd_event(0x09, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 40
    [WF]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 700
    $cur = FgPid
    Write-Output "alt-tab $i -> fg pid=$cur"
}
if ($cur -eq $Pid_) {
    Start-Sleep -Milliseconds 400
    [WF]::keybd_event([byte]$Vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    [WF]::keybd_event([byte]$Vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 800
    Write-Output "focused, sent vk=$Vk"
} else { Write-Output "focus failed" }

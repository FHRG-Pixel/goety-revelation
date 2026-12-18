param([string]$Text)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class KeyPaste2 {
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
}
"@
Set-Clipboard -Value $Text
Start-Sleep -Milliseconds 300
function Tap([byte]$vk) {
    [KeyPaste2]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 50
    [KeyPaste2]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
}
[KeyPaste2]::keybd_event([byte]0x11, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 50
Tap 0x41
[KeyPaste2]::keybd_event([byte]0x11, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 150
[KeyPaste2]::keybd_event([byte]0x11, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 50
Tap 0x56
[KeyPaste2]::keybd_event([byte]0x11, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 300
Write-Output ("pasted: " + $Text)

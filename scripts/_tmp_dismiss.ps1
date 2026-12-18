Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WKey {
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr hWnd, System.Text.StringBuilder lpString, int nMaxCount);
}
"@
$fg = [WKey]::GetForegroundWindow()
$sb = New-Object System.Text.StringBuilder 512
[void][WKey]::GetWindowText($fg, $sb, 512)
Write-Output ("fg=" + $fg + " title=" + $sb.ToString())
[WKey]::keybd_event(0x0D, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 120
[WKey]::keybd_event(0x0D, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 600
$fg2 = [WKey]::GetForegroundWindow()
$sb2 = New-Object System.Text.StringBuilder 512
[void][WKey]::GetWindowText($fg2, $sb2, 512)
Write-Output ("fg2=" + $fg2 + " title=" + $sb2.ToString())

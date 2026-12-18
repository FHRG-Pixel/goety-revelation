Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class W32 {
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern void keybd_event(byte vk, byte scan, uint flags, UIntPtr extra);
  [DllImport("user32.dll")] public static extern int VkKeyScan(char c);
  [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$p = Get-Process -Id 58644
$h = $p.MainWindowHandle
[W32]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 500
function Tap([byte]$vk) { [W32]::keybd_event($vk, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 45; [W32]::keybd_event($vk, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 45 }
Tap 0x54
Start-Sleep -Milliseconds 500
foreach ($ch in "abc19".ToCharArray()) { $v = [W32]::VkKeyScan($ch); Tap ([byte]($v -band 0xFF)) }
Start-Sleep -Milliseconds 400
$r = New-Object W32+RECT; [W32]::GetClientRect($h, [ref]$r) | Out-Null
$pt = New-Object W32+POINT; $pt.X = 0; $pt.Y = 0; [W32]::ClientToScreen($h, [ref]$pt) | Out-Null
$bmp = New-Object System.Drawing.Bitmap(($r.R - $r.L), ($r.B - $r.T))
$g = [System.Drawing.Graphics]::FromImage($bmp); $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
$bmp.Save("C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261111\shots\chat_typed.png", [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose(); Write-Output "ok"

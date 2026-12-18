param([int]$Pid_ = 0, [string]$Text = "", [int]$WaitMs = 500, [switch]$Screenshot, [string]$Path = "")
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WC2 {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$h = (Get-Process -Id $Pid_ -ErrorAction SilentlyContinue).MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[WC2]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 150
[WC2]::PostMessage($h, 0x0006, [IntPtr]1, [IntPtr]0) | Out-Null
[WC2]::PostMessage($h, 0x0007, [IntPtr]0, [IntPtr]0) | Out-Null
Start-Sleep -Milliseconds 250
[WC2]::PostMessage($h, 0x0100, [IntPtr]0x1B, [IntPtr]0x00010001) | Out-Null
[WC2]::PostMessage($h, 0x0101, [IntPtr]0x1B, [IntPtr]0xC0010001) | Out-Null
Start-Sleep -Milliseconds 200
[WC2]::PostMessage($h, 0x0100, [IntPtr]0x54, [IntPtr]0x00140001) | Out-Null
Start-Sleep -Milliseconds 60
[WC2]::PostMessage($h, 0x0101, [IntPtr]0x54, [IntPtr]0xC0140001) | Out-Null
Start-Sleep -Milliseconds 350
foreach ($ch in $Text.ToCharArray()) {
    [WC2]::PostMessage($h, 0x0102, [IntPtr][int]$ch, [IntPtr]0x00140001) | Out-Null
    Start-Sleep -Milliseconds 8
}
Start-Sleep -Milliseconds 150
[WC2]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
Start-Sleep -Milliseconds 50
[WC2]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
Start-Sleep -Milliseconds $WaitMs
"sent: $Text"
if ($Screenshot -and $Path -ne "") {
    $cr = New-Object WC2+RECT
    [WC2]::GetClientRect($h, [ref]$cr) | Out-Null
    $pt = New-Object WC2+POINT
    $pt.X = 0; $pt.Y = 0
    [WC2]::ClientToScreen($h, [ref]$pt) | Out-Null
    $bmp = New-Object System.Drawing.Bitmap ($cr.Right - $cr.Left), ($cr.Bottom - $cr.Top)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    "shot: $Path"
}

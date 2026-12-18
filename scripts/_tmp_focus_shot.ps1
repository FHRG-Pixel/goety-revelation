param([int]$Pid_ = 0, [string]$Path = "C:\Users\1\Documents\Goety-Revelation\_compare\shots\focus.png")
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName Microsoft.VisualBasic
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class FF {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ShowWindowAsync(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr hWnd, IntPtr after, int x, int y, int cx, int cy, uint flags);
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT p);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
$proc = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $proc) { "no-process"; exit 1 }
$h = $proc.MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
[FF]::ShowWindowAsync($h, 9) | Out-Null
[Microsoft.VisualBasic.Interaction]::AppActivate($Pid_) | Out-Null
Start-Sleep -Milliseconds 300
[FF]::BringWindowToTop($h) | Out-Null
[FF]::SetWindowPos($h, [IntPtr](-1), 0, 0, 0, 0, 0x0001 -bor 0x0002) | Out-Null
[FF]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 700
$fg = [FF]::GetForegroundWindow()
$fgPid = 0
[FF]::GetWindowThreadProcessId($fg, [ref]$fgPid) | Out-Null
"target=$Pid_ handle=$h foregroundPid=$fgPid"
$cr = New-Object FF+RECT
[FF]::GetClientRect($h, [ref]$cr) | Out-Null
$pt = New-Object FF+POINT
$pt.X = 0; $pt.Y = 0
[FF]::ClientToScreen($h, [ref]$pt) | Out-Null
"client=$($cr.Right)x$($cr.Bottom) at $($pt.X),$($pt.Y)"
$bmp = New-Object System.Drawing.Bitmap ($cr.Right - $cr.Left), ($cr.Bottom - $cr.Top)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
$bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose()
"shot: $Path"

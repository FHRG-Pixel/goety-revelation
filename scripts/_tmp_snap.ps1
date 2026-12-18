param(
    [int]$Pid_ = 11524,
    [string]$Name = "snap.png",
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\e2e_survival"
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SnapW {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
    [DllImport("user32.dll")] public static extern bool IsIconic(IntPtr h);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
[SnapW]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "NO_PROCESS"; exit 1 }
$h = $p.MainWindowHandle
if ($h -eq [IntPtr]::Zero) { "NO_WINDOW"; exit 1 }
$r = New-Object SnapW+RECT
[SnapW]::GetClientRect($h, [ref]$r) | Out-Null
$pt = New-Object SnapW+POINT
[SnapW]::ClientToScreen($h, [ref]$pt) | Out-Null
$w = $r.R - $r.L; $hh = $r.B - $r.T
$bmp = New-Object System.Drawing.Bitmap($w, $hh)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir -Force | Out-Null }
$full = Join-Path $OutDir $Name
$bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose()
$fg = [SnapW]::GetForegroundWindow()
$fp = 0
[SnapW]::GetWindowThreadProcessId($fg, [ref]$fp) | Out-Null
Write-Output ("SHOT=" + $full)
Write-Output ("FG_PID=" + $fp + " IS_MC=" + ($fp -eq $Pid_) + " MINIMIZED=" + [SnapW]::IsIconic($h))

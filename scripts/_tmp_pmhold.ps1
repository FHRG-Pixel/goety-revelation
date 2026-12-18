param(
    [int]$Pid_ = 0,
    [int]$Ms = 4500,
    [string]$Tag = "pmhold",
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\e2e_survival"
)

Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class PmHold {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("user32.dll")] public static extern IntPtr GetWindowThreadProcessId(IntPtr h, IntPtr p);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
}
"@
[PmHold]::SetProcessDPIAware() | Out-Null

$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "NO_PROCESS"; exit 1 }
$h = $p.MainWindowHandle
[PmHold]::ShowWindow($h, 9) | Out-Null
Start-Sleep -Milliseconds 150
[PmHold]::SetForegroundWindow($h) | Out-Null
$fg = [PmHold]::GetForegroundWindow()
if ($fg -ne $h) {
    $fgT = [PmHold]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
    $myT = [PmHold]::GetCurrentThreadId()
    [PmHold]::AttachThreadInput($myT, $fgT, $true) | Out-Null
    [PmHold]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 200
    [PmHold]::AttachThreadInput($myT, $fgT, $false) | Out-Null
}
Start-Sleep -Milliseconds 300

function Shot([string]$name) {
    $gp = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
    $hw = $gp.MainWindowHandle
    $r = New-Object PmHold+RECT
    [PmHold]::GetClientRect($hw, [ref]$r) | Out-Null
    $pt = New-Object PmHold+POINT
    $pt.X = 0; $pt.Y = 0
    [PmHold]::ClientToScreen($hw, [ref]$pt) | Out-Null
    $w = $r.R - $r.L; $hh = $r.B - $r.T
    $bmp = New-Object System.Drawing.Bitmap($w, $hh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $full = Join-Path $OutDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output ("SHOT=" + $full)
}

Write-Output ("FG_MATCH=" + ([PmHold]::GetForegroundWindow() -eq $h))
$lp = [IntPtr]((240 -shl 16) -bor 427)
[PmHold]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
Start-Sleep -Milliseconds 120
$d = [PmHold]::PostMessage($h, 0x0201, [IntPtr]1, $lp)
Write-Output ("PM_DOWN=" + $d)
Start-Sleep -Milliseconds 1200
Shot ($Tag + "_mid1.png")
Start-Sleep -Milliseconds 1400
Shot ($Tag + "_mid2.png")
$remain = $Ms - 2600
if ($remain -gt 0) { Start-Sleep -Milliseconds $remain }
$u = [PmHold]::PostMessage($h, 0x0205, [IntPtr]0, $lp)
Write-Output ("PM_UP=" + $u)
Start-Sleep -Milliseconds 500
Shot ($Tag + "_after.png")
[Environment]::Exit(0)

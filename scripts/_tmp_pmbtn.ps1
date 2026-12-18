param(
    [int]$Pid_ = 0,
    [ValidateSet("left", "right")] [string]$Button = "left",
    [int]$Ms = 4500,
    [string]$Tag = "pm",
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\e2e_survival",
    [int]$X = 427,
    [int]$Y = 240
)

Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class PmBtn {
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
[PmBtn]::SetProcessDPIAware() | Out-Null

$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "NO_PROCESS"; exit 1 }
$h = $p.MainWindowHandle
[PmBtn]::ShowWindow($h, 9) | Out-Null
Start-Sleep -Milliseconds 120
[PmBtn]::SetForegroundWindow($h) | Out-Null
$fg = [PmBtn]::GetForegroundWindow()
if ($fg -ne $h) {
    $fgT = [PmBtn]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
    $myT = [PmBtn]::GetCurrentThreadId()
    [PmBtn]::AttachThreadInput($myT, $fgT, $true) | Out-Null
    [PmBtn]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 200
    [PmBtn]::AttachThreadInput($myT, $fgT, $false) | Out-Null
}
Start-Sleep -Milliseconds 250

function Shot([string]$name) {
    $gp = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
    if (-not $gp) { return }
    $hw = $gp.MainWindowHandle
    $r = New-Object PmBtn+RECT
    [PmBtn]::GetClientRect($hw, [ref]$r) | Out-Null
    $pt = New-Object PmBtn+POINT
    $pt.X = 0; $pt.Y = 0
    [PmBtn]::ClientToScreen($hw, [ref]$pt) | Out-Null
    $w = $r.R - $r.L; $hh = $r.B - $r.T
    $bmp = New-Object System.Drawing.Bitmap($w, $hh)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $full = Join-Path $OutDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output ("SHOT=" + $full)
}

if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir -Force | Out-Null }
$lp = [IntPtr](($Y -shl 16) -bor ($X -band 0xFFFF))
$downMsg = if ($Button -eq "left") { 0x0201 } else { 0x0204 }
$upMsg = if ($Button -eq "left") { 0x0202 } else { 0x0205 }
$downW = if ($Button -eq "left") { 1 } else { 2 }

Write-Output ("FG_MATCH=" + ([PmBtn]::GetForegroundWindow() -eq $h) + " BUTTON=" + $Button + " MS=" + $Ms)
[PmBtn]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
Start-Sleep -Milliseconds 100

$downOk = $false
try {
    $downOk = [PmBtn]::PostMessage($h, $downMsg, [IntPtr]$downW, $lp)
    Write-Output ("PM_DOWN=" + $downOk)
    if ($Ms -gt 1300) {
        Start-Sleep -Milliseconds 1200
        Shot ($Tag + "_mid1.png")
        Start-Sleep -Milliseconds 1200
        Shot ($Tag + "_mid2.png")
        $remain = $Ms - 2400
        if ($remain -gt 0) { Start-Sleep -Milliseconds $remain }
    }
    else {
        Start-Sleep -Milliseconds $Ms
    }
}
finally {
    $upOk = [PmBtn]::PostMessage($h, $upMsg, [IntPtr]0, $lp)
    Write-Output ("PM_UP=" + $upOk)
}
Start-Sleep -Milliseconds 300
Shot ($Tag + "_after.png")
Write-Output $(if ($downOk) { "RESULT=PASS" } else { "RESULT=FAIL" })
[Environment]::Exit(0)

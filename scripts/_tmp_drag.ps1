param(
    [int]$Pid_ = 0,
    [string]$Path = "463:126>499:126",
    [int]$Dwell = 110,
    [string]$Tag = "drag",
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\e2e_survival"
)

Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class PmDrag {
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
[PmDrag]::SetProcessDPIAware() | Out-Null

$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { "NO_PROCESS"; exit 1 }
$h = $p.MainWindowHandle
[PmDrag]::ShowWindow($h, 9) | Out-Null
Start-Sleep -Milliseconds 120
[PmDrag]::SetForegroundWindow($h) | Out-Null
$fg = [PmDrag]::GetForegroundWindow()
if ($fg -ne $h) {
    $fgT = [PmDrag]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
    $myT = [PmDrag]::GetCurrentThreadId()
    [PmDrag]::AttachThreadInput($myT, $fgT, $true) | Out-Null
    [PmDrag]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 200
    [PmDrag]::AttachThreadInput($myT, $fgT, $false) | Out-Null
}
Start-Sleep -Milliseconds 250

function Shot([string]$name) {
    $gp = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
    if (-not $gp) { return }
    $hw = $gp.MainWindowHandle
    $r = New-Object PmDrag+RECT
    [PmDrag]::GetClientRect($hw, [ref]$r) | Out-Null
    $pt = New-Object PmDrag+POINT
    $pt.X = 0; $pt.Y = 0
    [PmDrag]::ClientToScreen($hw, [ref]$pt) | Out-Null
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

$pts = @()
foreach ($seg in $Path.Split(">")) {
    $kv = $seg.Trim().Split(":")
    $pts += ,@([int]$kv[0], [int]$kv[1])
}
Write-Output ("FG_MATCH=" + ([PmDrag]::GetForegroundWindow() -eq $h) + " PTS=" + $pts.Count + " PATH=" + $Path)

$first = $pts[0]
$lp = [IntPtr](($first[1] -shl 16) -bor ($first[0] -band 0xFFFF))
[PmDrag]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
Start-Sleep -Milliseconds 120

$downOk = $false
$upOk = $false
try {
    $downOk = [PmDrag]::PostMessage($h, 0x0201, [IntPtr]1, $lp)
    Write-Output ("PM_DOWN=" + $downOk)
    Start-Sleep -Milliseconds 120
    for ($i = 1; $i -lt $pts.Count; $i++) {
        $x = $pts[$i][0]; $y = $pts[$i][1]
        $lp2 = [IntPtr](($y -shl 16) -bor ($x -band 0xFFFF))
        [PmDrag]::PostMessage($h, 0x0200, [IntPtr]1, $lp2) | Out-Null
        Write-Output ("PM_MOVE=" + $x + "," + $y)
        Start-Sleep -Milliseconds $Dwell
    }
}
finally {
    $last = $pts[$pts.Count - 1]
    $lp3 = [IntPtr](($last[1] -shl 16) -bor ($last[0] -band 0xFFFF))
    $upOk = [PmDrag]::PostMessage($h, 0x0202, [IntPtr]0, $lp3)
    Write-Output ("PM_UP=" + $upOk)
}
Start-Sleep -Milliseconds 400
Shot ($Tag + "_after.png")
Write-Output $(if ($downOk -and $upOk) { "RESULT=PASS" } else { "RESULT=FAIL" })
[Environment]::Exit(0)

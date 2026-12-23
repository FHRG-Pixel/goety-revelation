# a7_capture.ps1 -- capture a fixed screen region as a PNG sequence.
# Usage (Windows PowerShell 5.1+, no extra modules):
#   powershell -ExecutionPolicy Bypass -File .\a7_capture.ps1 -Probe -OutDir D:\A7\P_flip
#   powershell -ExecutionPolicy Bypass -File .\a7_capture.ps1 -OutDir D:\A7\P_flip `
#            -X 660 -Y 0 -W 600 -H 120 -DurationSec 40 -IntervalMs 100
param(
    [Parameter(Mandatory=$true)][string]$OutDir,
    [int]$X = 660,
    [int]$Y = 0,
    [int]$W = 600,
    [int]$H = 120,
    [int]$DurationSec = 40,
    [int]$IntervalMs = 100,
    [switch]$Probe,
    [switch]$Force
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms

# Make the process DPI aware so CopyFromScreen uses physical pixels.
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class DpiHelper {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
}
"@
[void][DpiHelper]::SetProcessDPIAware()

$screen = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$full = New-Object System.Drawing.Bitmap($screen.Width, $screen.Height)

function Save-FullScreen([string]$path) {
    $g = [System.Drawing.Graphics]::FromImage($full)
    $g.CopyFromScreen($screen.X, $screen.Y, 0, 0, $full.Size, [System.Drawing.CopyPixelOperation]::SourceCopy)
    $g.Dispose()
    $full.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
}

if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir | Out-Null }

if ($Probe) {
    $p = Join-Path $OutDir "probe_fullscreen.png"
    Save-FullScreen $p
    Write-Host "SCREEN $($screen.Width)x$($screen.Height)"
    Write-Host "PROBE_SAVED $p"
    exit 0
}

if ($X -lt 0 -or $Y -lt 0 -or $W -le 0 -or $H -le 0 -or ($X + $W) -gt $screen.Width -or ($Y + $H) -gt $screen.Height) {
    throw "crop rect ($X,$Y,$W,$H) is outside screen $($screen.Width)x$($screen.Height)"
}

$frames = Join-Path $OutDir "frames"
if (Test-Path $frames) {
    $existing = Get-ChildItem $frames -Filter *.png -ErrorAction SilentlyContinue
    if ($existing -and -not $Force) { throw "$frames already has PNG files; use -Force or a new OutDir" }
} else {
    New-Item -ItemType Directory -Path $frames | Out-Null
}

$meta = @(
    "screen=$($screen.Width)x$($screen.Height)",
    "crop=$X,$Y,$W,$H",
    "duration_sec=$DurationSec",
    "interval_ms=$IntervalMs",
    "started=$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
    "computer=$env:COMPUTERNAME",
    "user=$env:USERNAME"
)
$meta | Set-Content -Encoding ASCII (Join-Path $OutDir "meta.txt")

$csv = Join-Path $OutDir "capture.csv"
"frame,elapsed_ms,saved" | Set-Content -Encoding ASCII $csv

$total = [int]([math]::Round($DurationSec * 1000 / $IntervalMs))
$bmp = New-Object System.Drawing.Bitmap($W, $H)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$sw = [System.Diagnostics.Stopwatch]::StartNew()

for ($i = 0; $i -lt $total; $i++) {
    $target = [int]($i * $IntervalMs)
    while ($sw.ElapsedMilliseconds -lt $target) {
        $wait = $target - $sw.ElapsedMilliseconds
        if ($wait -gt 2) { Start-Sleep -Milliseconds ([int]$wait - 1) }
    }
    $g.CopyFromScreen($X, $Y, 0, 0, (New-Object System.Drawing.Size($W, $H)), [System.Drawing.CopyPixelOperation]::SourceCopy)
    $file = Join-Path $frames ("frame_{0:D4}.png" -f $i)
    $bmp.Save($file, [System.Drawing.Imaging.ImageFormat]::Png)
    "$i,$($sw.ElapsedMilliseconds),1" | Add-Content -Encoding ASCII $csv
    if (($i + 1) % 40 -eq 0) { Write-Host ("captured {0}/{1}  t={2} ms" -f ($i + 1), $total, $sw.ElapsedMilliseconds) }
}

$g.Dispose()
$bmp.Dispose()
$full.Dispose()
Write-Host ("CAPTURE_DONE frames={0} elapsed_ms={1} dir={2}" -f $total, $sw.ElapsedMilliseconds, $frames)

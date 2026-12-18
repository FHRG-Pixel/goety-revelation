param(
    [Parameter(Mandatory=$true)][string[]]$Src,
    [int]$X = 240,
    [int]$Y = 432,
    [int]$W = 380,
    [int]$H = 46,
    [int]$Scale = 3,
    [string]$Out
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$cw = $W * $Scale; $ch = $H * $Scale
$totH = ($ch * $Src.Count) + (14 * $Src.Count)
$nb = New-Object System.Drawing.Bitmap -ArgumentList $cw, $totH
$g = [System.Drawing.Graphics]::FromImage($nb)
$g.Clear([System.Drawing.Color]::Black)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$font = New-Object System.Drawing.Font("Consolas", 11, [System.Drawing.FontStyle]::Bold)
$brush = [System.Drawing.Brushes]::Yellow
$i = 0
foreach ($s in $Src) {
    $bmp = [System.Drawing.Bitmap]::FromFile($s)
    $rect = New-Object System.Drawing.Rectangle($X, $Y, $W, $H)
    $crop = $bmp.Clone($rect, $bmp.PixelFormat)
    $top = $i * ($ch + 14) + 14
    $g.DrawString(("[" + (Split-Path $s -Leaf) + "]"), $font, $brush, 2, ($i * ($ch + 14)))
    $g.DrawImage($crop, 0, $top, $cw, $ch)
    $crop.Dispose(); $bmp.Dispose()
    $i++
}
$nb.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $nb.Dispose()
Write-Output ("STACK=" + $Out)

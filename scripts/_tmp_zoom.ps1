param(
    [Parameter(Mandatory=$true)][string]$Src,
    [Parameter(Mandatory=$true)][string]$Dst,
    [int]$X = 0, [int]$Y = 0, [int]$W = 0, [int]$H = 0, [int]$Scale = 4
)
Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile($Src)
if ($W -le 0) { $W = $img.Width - $X }
if ($H -le 0) { $H = $img.Height - $Y }
$rect = New-Object System.Drawing.Rectangle($X, $Y, $W, $H)
$bmp = New-Object System.Drawing.Bitmap(($W * $Scale), ($H * $Scale))
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$dstRect = New-Object System.Drawing.Rectangle(0, 0, ($W * $Scale), ($H * $Scale))
$g.DrawImage($img, $dstRect, $rect, [System.Drawing.GraphicsUnit]::Pixel)
$bmp.Save($Dst)
$img.Dispose()
$bmp.Dispose()
Write-Output ("saved {0} {1}x{2}" -f $Dst, ($W * $Scale), ($H * $Scale))

param([string]$InFile, [string]$OutFile, [int]$X, [int]$Y, [int]$W, [int]$H, [int]$Scale = 4)
Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile($InFile)
$rect = New-Object System.Drawing.Rectangle -ArgumentList $X, $Y, $W, $H
$bw = $W * $Scale
$bh = $H * $Scale
$bmp = New-Object System.Drawing.Bitmap -ArgumentList $bw, $bh
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$dest = New-Object System.Drawing.Rectangle -ArgumentList 0, 0, $bw, $bh
$g.DrawImage($img, $dest, $rect, [System.Drawing.GraphicsUnit]::Pixel)
$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose(); $img.Dispose()
Write-Output "saved $OutFile"

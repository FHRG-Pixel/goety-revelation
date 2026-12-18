Add-Type -AssemblyName System.Drawing
$src = "C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\assets\goety_revelation\textures\mob_effect\counterspell.png"
$img = [System.Drawing.Image]::FromFile($src)
Write-Output ("before: {0}x{1}" -f $img.Width, $img.Height)
$bmp = New-Object System.Drawing.Bitmap 18, 18, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.Clear([System.Drawing.Color]::Transparent)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$g.DrawImage($img, 1, 1, $img.Width, $img.Height)
$g.Dispose()
$img.Dispose()
$tmp = "$src.tmp.png"
$bmp.Save($tmp, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
Move-Item -Force $tmp $src
$chk = [System.Drawing.Image]::FromFile($src)
Write-Output ("after: {0}x{1}" -f $chk.Width, $chk.Height)
$chk.Dispose()

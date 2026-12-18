param([string]$Path)
Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile($Path)
Write-Output ("{0}x{1}" -f $img.Width, $img.Height)
$img.Dispose()

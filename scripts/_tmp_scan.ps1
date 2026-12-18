param(
    [Parameter(Mandatory=$true)][string]$Src,
    [int]$Mode = 0,      # 0 = horizontal scan, 1 = vertical scan
    [int]$Fixed = 124,   # y for horizontal scan, x for vertical scan
    [int]$From = 280,
    [int]$To = 430
)
Add-Type -AssemblyName System.Drawing
$bmp = New-Object System.Drawing.Bitmap($Src)
$inside = @()
for ($i = $From; $i -le $To; $i++) {
    if ($Mode -eq 0) { $c = $bmp.GetPixel($i, $Fixed) } else { $c = $bmp.GetPixel($Fixed, $i) }
    $isSlot = ($c.R -ge 120 -and $c.R -le 160 -and [Math]::Abs($c.R - $c.G) -lt 6 -and [Math]::Abs($c.R - $c.B) -lt 6)
    $inside += $isSlot
}
$runs = @()
$start = -1
for ($k = 0; $k -lt $inside.Count; $k++) {
    if ($inside[$k] -and $start -lt 0) { $start = $k }
    if ((!$inside[$k]) -and $start -ge 0) { $runs += ,@(($From + $start), ($From + $k - 1)); $start = -1 }
}
if ($start -ge 0) { $runs += ,@(($From + $start), ($From + $inside.Count - 1)) }
foreach ($r in $runs) {
    $mid = [int](($r[0] + $r[1]) / 2)
    Write-Output ("run {0}..{1} width={2} center={3}" -f $r[0], $r[1], ($r[1] - $r[0] + 1), $mid)
}
$bmp.Dispose()

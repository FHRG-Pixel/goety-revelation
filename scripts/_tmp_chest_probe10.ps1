Add-Type -AssemblyName System.IO.Compression
$dir = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard'
function Read-NbtText($path) {
  $fs = [System.IO.File]::OpenRead($path)
  $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
  $ms = New-Object System.IO.MemoryStream
  $gz.CopyTo($ms); $gz.Dispose(); $fs.Dispose()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$totWind = 0; $totBe = 0; $totLoot = 0; $totVanilla = 0; $totBarrel = 0
foreach ($f in (Get-ChildItem $dir -Filter '*.nbt' | Sort-Object Name)) {
  $t = Read-NbtText $f.FullName
  $w = ([regex]::Matches($t, 'goety:windswept_chest')).Count
  $be = ([regex]::Matches($t, 'goety:chest')).Count - $w
  $lt = ([regex]::Matches($t, 'goety_revelation:chests/frostyard')).Count
  $vc = ([regex]::Matches($t, 'minecraft:chest')).Count
  $br = ([regex]::Matches($t, 'minecraft:barrel')).Count
  $totWind += $w; $totBe += $be; $totLoot += $lt; $totVanilla += $vc; $totBarrel += $br
  if ($w -gt 0 -or $be -gt 0 -or $lt -gt 0 -or $vc -gt 0 -or $br -gt 0) {
    Write-Output ($f.Name + "  windswept=" + $w + " BE_goety_chest=" + $be + " lootRef=" + $lt + " vanillaChest=" + $vc + " barrel=" + $br)
  }
}
Write-Output ("TOTAL windswept=" + $totWind + " BE=" + $totBe + " lootRef=" + $totLoot + " vanillaChest=" + $totVanilla + " barrel=" + $totBarrel)
Write-Output '=== distinct goety chest block ids across frostyard ==='
$all = @{}
foreach ($f in (Get-ChildItem $dir -Filter '*.nbt')) {
  $t = Read-NbtText $f.FullName
  [regex]::Matches($t, 'goety:[a-z_]*chest[a-z_]*') | ForEach-Object { $all[$_.Value] = 1 }
}
$all.Keys | Sort-Object

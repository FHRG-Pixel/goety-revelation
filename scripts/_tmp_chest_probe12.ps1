Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Drawing
function Read-NbtText($path) {
  $fs = [System.IO.File]::OpenRead($path)
  $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
  $ms = New-Object System.IO.MemoryStream
  $gz.CopyTo($ms); $gz.Dispose(); $fs.Dispose()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$fw = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard'
Write-Output '=== frostyard per-slice container counts ==='
foreach ($f in (Get-ChildItem $fw -Filter '*.nbt' | Sort-Object Name)) {
  $t = Read-NbtText $f.FullName
  $be = ([regex]::Matches($t, 'id..goety:chest')).Count
  $lt = ([regex]::Matches($t, 'LootTable')).Count
  $w = ([regex]::Matches($t, 'goety:windswept_chest')).Count
  $br = ([regex]::Matches($t, 'minecraft:barrel')).Count
  if ($be + $lt + $br -gt 0) { Write-Output ($f.Name + "  windName=" + $w + " BEid=" + $be + " LootTable=" + $lt + " barrel=" + $br) }
}
$ch = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\church'
Write-Output '=== church container ids ==='
$ids = @{}
foreach ($f in (Get-ChildItem $ch -Filter '*.nbt')) {
  $t = Read-NbtText $f.FullName
  [regex]::Matches($t, '(goety|minecraft):[a-z_]*chest[a-z_]*') | ForEach-Object { $ids[$_.Value] = 1 }
}
$ids.Keys | Sort-Object
Write-Output '=== crypt/lofty textures (3.2.1) ==='
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$z.Entries | Where-Object { $_.FullName -match 'crypt|lofty' -and $_.FullName -match 'textures/.+\.png$' } | Select-Object -First 15 -ExpandProperty FullName
$z.Dispose()

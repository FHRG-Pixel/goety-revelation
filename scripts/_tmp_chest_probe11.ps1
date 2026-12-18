Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Drawing
function Get-EntryText($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
function Dump-Strings($text, $filter) {
  ($text -split '[^ -~]') | Where-Object { $_.Length -ge 3 -and $_.Length -le 90 } | Where-Object { $_ -match $filter } | Select-Object -Unique
}
$jar120 = 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-2.5.59.2.jar'
$jar121 = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z120 = [System.IO.Compression.ZipFile]::OpenRead($jar120)
Write-Output '=== 1.20.1 ModBlockEntities ==='
Dump-Strings (Get-EntryText $z120 'com/Polarice3/Goety/common/blocks/entities/ModBlockEntities.class') 'chest|Chest'
$z120.Dispose()

$z = [System.IO.Compression.ZipFile]::OpenRead($jar121)
Write-Output '=== 3.2.1 CryptChestBlock super ==='
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/common/blocks/CryptChestBlock.class') 'ChestBlock|Block;'
Write-Output '=== 3.2.1 LoftyChestBlock super ==='
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/common/blocks/LoftyChestBlock.class') 'ChestBlock|Block;'
Write-Output '=== entity/chest texture dirs (3.2.1) ==='
$z.Entries | Where-Object { $_.FullName -match '^assets/goety/textures/entity/chest/.+normal\.png$' } | Select-Object -ExpandProperty FullName
$z.Dispose()

Write-Output '=== average colors of chest normal textures ==='
$tmp = Join-Path $env:TEMP ('chesttex_' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $tmp | Out-Null
$z = [System.IO.Compression.ZipFile]::OpenRead($jar121)
foreach ($e in ($z.Entries | Where-Object { $_.FullName -match '^assets/goety/textures/entity/chest/.+/normal\.png$' })) {
  $dest = Join-Path $tmp (($e.FullName -replace '[/\\]', '_'))
  [System.IO.Compression.ZipFileExtensions]::ExtractToFile($e, $dest, $true)
  $bmp = [System.Drawing.Bitmap]::FromFile($dest)
  $r = 0; $g = 0; $b = 0; $n = 0
  for ($x = 0; $x -lt $bmp.Width; $x += 2) {
    for ($y = 0; $y -lt $bmp.Height; $y += 2) {
      $c = $bmp.GetPixel($x, $y)
      if ($c.A -gt 0) { $r += $c.R; $g += $c.G; $b += $c.B; $n++ }
    }
  }
  $bmp.Dispose()
  if ($n -gt 0) {
    Write-Output (($e.FullName -replace '^assets/goety/textures/entity/chest/', '') + "  avgRGB=(" + [int]($r/$n) + "," + [int]($g/$n) + "," + [int]($b/$n) + ")")
  }
}
$z.Dispose()

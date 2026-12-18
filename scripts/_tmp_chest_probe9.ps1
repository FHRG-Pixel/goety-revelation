Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-EntryText($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
function Dump-Strings($text, $filter) {
  $parts = $text -split '[^ -~]'
  $parts | Where-Object { $_.Length -ge 3 -and $_.Length -le 80 } | Where-Object { $_ -match $filter } | Select-Object -Unique
}
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)

Write-Output '=== ModBlocks chest strings (3.2.1) ==='
$mb = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/ModBlocks.class'
Dump-Strings $mb 'chest'

Write-Output '=== ModBlockEntities chest strings (3.2.1) ==='
$mbe = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModBlockEntities.class'
Dump-Strings $mbe 'chest|Chest'

Write-Output '=== ModChestBlock super strings ==='
$mcb = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/ModChestBlock.class'
Dump-Strings $mcb 'ChestBlock|BaseChestBlock|Block;|Chest'

Write-Output '=== ModChestBlockEntity super strings ==='
$mcbe = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModChestBlockEntity.class'
Dump-Strings $mcbe 'ChestBlockEntity|BlockEntity|LootTable|Container'

Write-Output '=== blockstate windswept_chest (3.2.1) ==='
$bs = Get-EntryText $z 'assets/goety/blockstates/windswept_chest.json'
$bs
Write-Output '=== model windswept_chest (3.2.1) ==='
$md = Get-EntryText $z 'assets/goety/models/block/windswept_chest.json'
$md
Write-Output '=== windswept texture entries (3.2.1) ==='
$z.Entries | Where-Object { $_.FullName -match 'windswept' -and $_.FullName -match '\.png$' } | Select-Object -ExpandProperty FullName
$z.Dispose()

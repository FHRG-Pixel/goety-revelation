Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-EntryText($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
function Dump-Strings($text, $filter) {
  ($text -split '[^ -~]') | Where-Object { $_.Length -ge 3 -and $_.Length -le 90 } | Where-Object { $_ -match $filter } | Select-Object -Unique
}
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
Write-Output '=== ModChestBlock property-related strings ==='
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/common/blocks/ModChestBlock.class') 'FACING|CHEST_TYPE|WATERLOGGED|createBlockStateDefinition|BlockState|CODEC|ChestType|Direction'
Write-Output '=== ModChestBlockEntity loot-related strings ==='
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModChestBlockEntity.class') 'Loot|loot|startOpen|stopOpen|getOpenCount|ChestType'
Write-Output '=== all entity/chest texture entries ==='
$z.Entries | Where-Object { $_.FullName -match '^assets/goety/textures/entity/chest/' } | Select-Object -ExpandProperty FullName
Write-Output '=== lofty/crypt renderer texture hints ==='
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/client/render/block/CryptChestRenderer.class') 'textures|\.png|crypt'
Dump-Strings (Get-EntryText $z 'com/Polarice3/Goety/client/render/block/LoftyChestRenderer.class') 'textures|\.png|lofty'
$z.Dispose()

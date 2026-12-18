Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-EntryText($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$t = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModBlockEntities.class'
Write-Output '=== 3.2.1 ModBlockEntities chest strings ==='
($t -split '[^ -~]') | Where-Object { $_.Length -ge 3 -and $_.Length -le 60 } | Where-Object { $_ -match 'chest|Chest|CHEST' } | Select-Object -Unique
$t2 = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModChestBlockEntity.class'
Write-Output '=== 3.2.1 ModChestBlockEntity super ==='
($t2 -split '[^ -~]') | Where-Object { $_.Length -ge 10 -and $_.Length -le 90 } | Where-Object { $_ -match 'net/minecraft/world/level/block/entity' } | Select-Object -Unique
$z.Dispose()

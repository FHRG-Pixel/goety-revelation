Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-EntryText($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-2.5.59.2.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$t = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModBlockEntities.class'
Write-Output '=== 1.20.1 ModBlockEntities chest strings ==='
($t -split '[^ -~]') | Where-Object { $_.Length -ge 3 -and $_.Length -le 60 } | Where-Object { $_ -match 'chest|Chest|CHEST' } | Select-Object -Unique
Write-Output '=== 1.20.1 ModChestBlockEntity super ==='
$t2 = Get-EntryText $z 'com/Polarice3/Goety/common/blocks/entities/ModChestBlockEntity.class'
($t2 -split '[^ -~]') | Where-Object { $_.Length -ge 4 -and $_.Length -le 80 } | Where-Object { $_ -match 'ChestBlockEntity|BlockEntity|net/minecraft' } | Select-Object -Unique
$z.Dispose()

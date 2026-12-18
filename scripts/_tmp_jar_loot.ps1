Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-revelation-0.1.0.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$e = $z.Entries | Where-Object { $_.FullName -eq 'data/goety_revelation/loot_table/chests/frostyard.json' }
if (-not $e) { Write-Output 'ENTRY MISSING'; $z.Entries | Where-Object { $_.FullName -match 'loot_table' } | Select-Object -First 20 -ExpandProperty FullName }
else {
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  Write-Output ([System.Text.Encoding]::UTF8.GetString($ms.ToArray()))
}
$z.Dispose()

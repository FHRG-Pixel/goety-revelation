Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-revelation-0.1.0.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
Write-Output '=== frostyard.json entries in jar ==='
$z.Entries | Where-Object { $_.FullName -match 'frostyard' -and $_.FullName -match '\.json$' } | Select-Object -ExpandProperty FullName
Write-Output '=== loot_tables (plural) entries ==='
$z.Entries | Where-Object { $_.FullName -match 'loot_tables' } | Select-Object -First 10 -ExpandProperty FullName
$z.Dispose()
Write-Output '=== world datapacks ==='
$dp = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\saves\frostyard_probe2\datapacks'
if (Test-Path $dp) { Get-ChildItem $dp -Recurse | Select-Object FullName } else { Write-Output 'none' }
Write-Output '=== global datapacks ==='
$gd = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\config\openloader'
if (Test-Path $gd) { Get-ChildItem $gd -Recurse | Select-Object -First 20 FullName } else { Write-Output 'none' }

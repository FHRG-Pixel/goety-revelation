Add-Type -AssemblyName System.IO.Compression.FileSystem
$out = 'C:\Users\1\Documents\Goety-Revelation\_tmp_tex'
if (-not (Test-Path $out)) { New-Item -ItemType Directory -Path $out | Out-Null }
function Extract-Entry($jar, $entry, $dest) {
  $z = [System.IO.Compression.ZipFile]::OpenRead($jar)
  $e = $z.Entries | Where-Object { $_.FullName -eq $entry }
  if (-not $e) { Write-Output ("missing: " + $entry); $z.Dispose(); return }
  [System.IO.Compression.ZipFileExtensions]::ExtractToFile($e, $dest, $true)
  $z.Dispose()
  Write-Output ("saved: " + $dest + "  size=" + (Get-Item $dest).Length)
}
$jar321 = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
Extract-Entry $jar321 'assets/goety/textures/entity/chest/windswept/normal.png' (Join-Path $out 'windswept_normal.png')
Extract-Entry $jar321 'assets/goety/textures/block/windswept_planks.png' (Join-Path $out 'windswept_planks.png')
Extract-Entry $jar321 'assets/goety/textures/entity/chest/windswept/normal_left.png' (Join-Path $out 'windswept_normal_left.png')

function Get-Text($jar, $entry) {
  $z = [System.IO.Compression.ZipFile]::OpenRead($jar)
  $e = $z.Entries | Where-Object { $_.FullName -eq $entry }
  if (-not $e) { $z.Dispose(); return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close(); $z.Dispose()
  return [System.Text.Encoding]::UTF8.GetString($ms.ToArray())
}
$jar120 = 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-2.5.59.2.jar'
Write-Output '=== 1.20.1 blockstate ==='
Get-Text $jar120 'assets/goety/blockstates/windswept_chest.json'
Write-Output '=== 1.20.1 model ==='
Get-Text $jar120 'assets/goety/models/block/windswept_chest.json'
Write-Output '=== 1.20.1 chest entity textures ==='
$z = [System.IO.Compression.ZipFile]::OpenRead($jar120)
$z.Entries | Where-Object { $_.FullName -match 'entity/chest/windswept/' } | Select-Object -ExpandProperty FullName
$z.Dispose()

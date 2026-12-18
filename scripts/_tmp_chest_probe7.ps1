Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
function Read-NbtText($path) {
  $fs = [System.IO.File]::OpenRead($path)
  $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
  $ms = New-Object System.IO.MemoryStream
  $gz.CopyTo($ms)
  $gz.Dispose(); $fs.Dispose()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$nbt = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard\slice_1_1.nbt'
$txt = Read-NbtText $nbt
Write-Output '=== all namespaced ids in slice_1_1 (count) ==='
[regex]::Matches($txt, '[a-z0-9_]+:[a-z0-9_/]+') | ForEach-Object { $_.Value } | Group-Object | Sort-Object Count -Descending | Select-Object Count,Name
Write-Output '=== context around goety:chest ==='
$i = $txt.IndexOf('goety:chest')
if ($i -ge 0) {
  $from = [Math]::Max(0, $i - 160); $len = [Math]::Min(320, $txt.Length - $from)
  ($txt.Substring($from, $len) -replace '[^\x20-\x7E]', '.')
}
Write-Output '=== Goety 3.2.1 classes with literal "chest" ==='
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$found = New-Object System.Collections.ArrayList
foreach ($e in $z.Entries) {
  if (-not $e.FullName.EndsWith('.class')) { continue }
  $s = $e.Open(); $ms2 = New-Object System.IO.MemoryStream; $s.CopyTo($ms2); $s.Close()
  $b = $ms2.ToArray()
  for ($j = 0; $j -le $b.Length - 8; $j++) {
    if ($b[$j] -eq 0x01 -and $b[$j+1] -eq 0x00 -and $b[$j+2] -eq 0x05 -and $b[$j+3] -eq 0x63 -and $b[$j+4] -eq 0x68 -and $b[$j+5] -eq 0x65 -and $b[$j+6] -eq 0x73 -and $b[$j+7] -eq 0x74) { [void]$found.Add($e.FullName); break }
  }
}
$found
$z.Dispose()

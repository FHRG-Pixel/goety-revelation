Add-Type -AssemblyName System.IO.Compression
function Read-NbtText($path) {
  $fs = [System.IO.File]::OpenRead($path)
  $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
  $ms = New-Object System.IO.MemoryStream
  $gz.CopyTo($ms)
  $gz.Dispose(); $fs.Dispose()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($ms.ToArray())
}
$f = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard\slice_1_1.nbt'
$txt = Read-NbtText $f
$ids = [regex]::Matches($txt, 'minecraft:[a-z0-9_]+') | ForEach-Object { $_.Value } | Sort-Object -Unique
$ids
Write-Output '--- context around LootTable ---'
$i = $txt.IndexOf('LootTable')
if ($i -ge 0) {
  $from = [Math]::Max(0, $i - 80)
  $len = [Math]::Min(200, $txt.Length - $from)
  $ctx = $txt.Substring($from, $len) -replace '[^\x20-\x7E]', '.'
  Write-Output $ctx
}

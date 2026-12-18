Add-Type -AssemblyName System.IO.Compression
function Read-NbtText($path) {
  $fs = [System.IO.File]::OpenRead($path)
  $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
  $ms = New-Object System.IO.MemoryStream
  $gz.CopyTo($ms)
  $gz.Dispose(); $fs.Dispose()
  $bytes = $ms.ToArray()
  return [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
}
$root = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure'
foreach ($sub in @('frostyard','church')) {
  $dir = Join-Path $root $sub
  $files = Get-ChildItem -Path $dir -Filter '*.nbt' | Sort-Object Name
  $total = 0
  Write-Output ("=== " + $sub + " (" + $files.Count + " files)")
  foreach ($f in $files) {
    $txt = Read-NbtText $f.FullName
    $chest = ([regex]::Matches($txt, 'minecraft:chest')).Count
    $barrel = ([regex]::Matches($txt, 'minecraft:barrel')).Count
    $lt = [regex]::Matches($txt, '[a-z0-9_]+:chests/[a-z0-9_/]+')
    $total += $chest
    if ($chest -gt 0 -or $barrel -gt 0 -or $lt.Count -gt 0) {
      $ltv = ($lt | ForEach-Object { $_.Value } | Sort-Object -Unique) -join ','
      Write-Output ($f.Name + " chest=" + $chest + " barrel=" + $barrel + " loot=[" + $ltv + "]")
    }
  }
  Write-Output ("TOTAL_CHEST_BLOCKS=" + $total)
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Documents\Goety-Revelation\tools\revelationfix-4.8.jar'
Write-Output ('exists: ' + (Test-Path $jar))
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
Write-Output '=== chest related ==='
$z.Entries | Where-Object { $_.FullName -match 'chest' } | Select-Object -First 40 -ExpandProperty FullName
Write-Output '=== structure entries (first 40) ==='
$z.Entries | Where-Object { $_.FullName -match 'structure|template' -and $_.FullName -match '\.nbt$|\.json$' } | Select-Object -First 40 -ExpandProperty FullName
Write-Output '=== mods.toml ==='
$e = $z.Entries | Where-Object { $_.FullName -eq 'META-INF/mods.toml' }
if ($e) {
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  [System.Text.Encoding]::UTF8.GetString($ms.ToArray())
}
$z.Dispose()

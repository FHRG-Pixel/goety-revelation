Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-2.5.59.2.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
Write-Output '=== chest-related entries ==='
$z.Entries | Where-Object { $_.FullName -match 'chest' -and $_.FullName -notmatch '\.class$' } | Select-Object -First 60 -ExpandProperty FullName
Write-Output '=== class entries ==='
$z.Entries | Where-Object { $_.FullName -match 'chest.*\.class$|Chest.*\.class$' } | Select-Object -First 40 -ExpandProperty FullName
Write-Output '=== lang keys with chest ==='
$e = $z.Entries | Where-Object { $_.FullName -eq 'assets/goety/lang/en_us.json' }
if ($e) {
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  $txt = [System.Text.Encoding]::UTF8.GetString($ms.ToArray())
  $txt -split "`n" | Where-Object { $_ -match 'chest' } | Select-Object -First 40
} else { Write-Output 'no en_us.json' }
$z.Dispose()

Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$t = 'com/Polarice3/Goety/common/entities/neutral/Owned.class'
$e = $z.Entries | Where-Object { $_.FullName -eq $t }
$s = $e.Open()
$ms = New-Object System.IO.MemoryStream
$s.CopyTo($ms)
$bytes = $ms.ToArray()
$txt = [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
$parts = $txt -split '[^ -~]'
$parts | Where-Object { $_.Length -ge 3 -and $_.Length -le 24 } | Where-Object { $_ -notmatch '[\/();<>\[\]{}]' } | Select-Object -Unique
$s.Close()
$z.Dispose()

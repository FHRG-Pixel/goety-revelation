Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$z.Entries | Where-Object { $_.FullName -match 'chest' } | Select-Object -First 40 -ExpandProperty FullName
$z.Dispose()

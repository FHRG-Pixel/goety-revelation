param([string]$Jar, [string]$Pattern)
Add-Type -AssemblyName System.IO.Compression.FileSystem
$z = [System.IO.Compression.ZipFile]::OpenRead($Jar)
$z.Entries | Where-Object { $_.FullName -match $Pattern } | Select-Object -First 60 -ExpandProperty FullName
$z.Dispose()

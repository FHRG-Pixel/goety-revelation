Write-Output "A"
Add-Type -AssemblyName System.IO.Compression.FileSystem
Write-Output "B"
$z = [System.IO.Compression.ZipFile]::OpenRead("C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar")
Write-Output ("C " + $z.Entries.Count)
$e = $z.Entries | Where-Object { $_.FullName -eq "pack.mcmeta" } | Select-Object -First 1
Write-Output ("E " + $e.FullName)
$s = $e.Open()
$ms = New-Object System.IO.MemoryStream
$s.CopyTo($ms)
$s.Close()
Write-Output ("F " + $ms.Length)
$z.Dispose()
Write-Output "G"

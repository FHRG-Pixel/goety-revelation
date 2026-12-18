Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$targets = @(
  'com/Polarice3/Goety/common/entities/neutral/Owned.class',
  'com/Polarice3/Goety/common/entities/neutral/AbstractMonolith.class',
  'com/Polarice3/Goety/common/entities/neutral/GlacialWall.class'
)
foreach ($t in $targets) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $t }
  if (-not $e) { Write-Output ("missing: " + $t); continue }
  $s = $e.Open()
  $ms = New-Object System.IO.MemoryStream
  $s.CopyTo($ms)
  $bytes = $ms.ToArray()
  $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
  Write-Output ("=== " + $t)
  $parts = $txt -split '[^ -~]'
  $parts | Where-Object { $_.Length -ge 4 } | Where-Object { $_ -match 'Owner|owner|LifeSpan|Lifespan|Ritual|Scale' } | Select-Object -Unique
  $s.Close()
}
$z.Dispose()

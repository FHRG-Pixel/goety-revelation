Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar'
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$pattern = [byte[]](0x01,0x00,0x05,[byte][char]'O',[byte][char]'w',[byte][char]'n',[byte][char]'e',[byte][char]'r')
$hits = New-Object System.Collections.ArrayList
foreach ($e in $z.Entries) {
  if (-not $e.FullName.EndsWith('.class')) { continue }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  $b = $ms.ToArray()
  $found = $false
  for ($i = 0; $i -le $b.Length - $pattern.Length; $i++) {
    if ($b[$i] -eq 0x01 -and $b[$i+1] -eq 0x00 -and $b[$i+2] -eq 0x05 -and $b[$i+3] -eq 0x4F -and $b[$i+4] -eq 0x77 -and $b[$i+5] -eq 0x6E -and $b[$i+6] -eq 0x65 -and $b[$i+7] -eq 0x72) { $found = $true; break }
  }
  if ($found) { [void]$hits.Add($e.FullName) }
  if ($hits.Count -ge 20) { break }
}
$hits
$z.Dispose()

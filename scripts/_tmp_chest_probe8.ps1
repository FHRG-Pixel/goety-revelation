Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-EntryBytes($z, $name) {
  $e = $z.Entries | Where-Object { $_.FullName -eq $name }
  if (-not $e) { return $null }
  $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
  return $ms.ToArray()
}
function Scan-Literal($jar, $lit, $tag) {
  Write-Output ("===== " + $tag)
  $z = [System.IO.Compression.ZipFile]::OpenRead($jar)
  $pat = New-Object System.Collections.Generic.List[byte]
  $pat.Add(0x01); $pat.Add(0x00); $pat.Add([byte]$lit.Length)
  foreach ($c in $lit.ToCharArray()) { $pat.Add([byte][char]$c) }
  $pb = $pat.ToArray()
  foreach ($e in $z.Entries) {
    if (-not $e.FullName.EndsWith('.class')) { continue }
    $s = $e.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
    $b = $ms.ToArray()
    for ($j = 0; $j -le $b.Length - $pb.Length; $j++) {
      $ok = $true
      for ($k = 0; $k -lt $pb.Length; $k++) { if ($b[$j+$k] -ne $pb[$k]) { $ok = $false; break } }
      if ($ok) { Write-Output $e.FullName; break }
    }
  }
  $z.Dispose()
}
Scan-Literal 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar' 'windswept_chest' '3.2.1 windswept_chest classes'
Scan-Literal 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-2.5.59.2.jar' 'windswept_chest' '2.5.59.2 windswept_chest classes'

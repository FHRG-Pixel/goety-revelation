Add-Type -AssemblyName System.IO.Compression.FileSystem
function Scan-Chest($jar, $tag) {
  Write-Output ("===== " + $tag + " : " + $jar)
  $z = [System.IO.Compression.ZipFile]::OpenRead($jar)
  $plain = $z.Entries | Where-Object { $_.FullName -eq 'assets/goety/blockstates/chest.json' }
  Write-Output ("plain chest blockstate: " + [bool]$plain)
  $lang = $z.Entries | Where-Object { $_.FullName -eq 'assets/goety/lang/en_us.json' }
  if ($lang) {
    $s = $lang.Open(); $ms = New-Object System.IO.MemoryStream; $s.CopyTo($ms); $s.Close()
    $txt = [System.Text.Encoding]::UTF8.GetString($ms.ToArray())
    $m = [regex]::Matches($txt, '"block\.goety\.[a-z_]*chest[a-z_]*"\s*:\s*"[^"]*"')
    Write-Output '-- block chest lang --'
    $m | ForEach-Object { $_.Value } | Select-Object -First 30
  }
  $z.Dispose()
}
Scan-Chest 'C:\Users\1\Desktop\.minecraft\versions\1.20.1-Forge_47.4.28\mods\goety-3.2.2.jar' 'goety-3.2.2 (1.20.1)'
Scan-Chest 'C:\Users\1\Desktop\.minecraft\versions\Closing Song1.6.7.1\mods\goety-2.5.49.3.jar' 'goety-2.5.49.3'

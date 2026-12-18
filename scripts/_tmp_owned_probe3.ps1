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
$idx = 0
while (($idx = $txt.IndexOf('Owner', $idx)) -ge 0) {
  $from = [Math]::Max(0, $idx - 30)
  $len = [Math]::Min(70, $txt.Length - $from)
  $ctx = $txt.Substring($from, $len)
  $ctx = ($ctx -replace '[^\x20-\x7E]', '.')
  Write-Output ($idx.ToString() + ' | ' + $ctx)
  $idx += 5
}
$s.Close()
$z.Dispose()

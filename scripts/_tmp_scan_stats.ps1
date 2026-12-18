param([string]$RegionPath)
Add-Type -AssemblyName System.IO.Compression
$fs = [System.IO.File]::Open($RegionPath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
$msAll = New-Object System.IO.MemoryStream
$fs.CopyTo($msAll); $fs.Dispose()
$bytes = $msAll.ToArray()
"FILE BYTES: $($bytes.Length)"
$total = 0; $ok = 0; $bad = 0; $types = @{}
for ($i = 0; $i -lt 1024; $i++) {
    $off = 4 * $i
    $val = ([int]$bytes[$off] -shl 24) -bor ([int]$bytes[$off+1] -shl 16) -bor ([int]$bytes[$off+2] -shl 8) -bor [int]$bytes[$off+3]
    $sector = $val -shr 8
    if ($sector -le 0) { continue }
    $total++
    $pos = $sector * 4096
    $len = ([int]$bytes[$pos] -shl 24) -bor ([int]$bytes[$pos+1] -shl 16) -bor ([int]$bytes[$pos+2] -shl 8) -bor [int]$bytes[$pos+3]
    $comp = [int]$bytes[$pos+4]
    $types[$comp] = 1 + [int]$types[$comp]
    if ($comp -ne 2) { $bad++; continue }
    $data = New-Object byte[] ($len - 1)
    [Array]::Copy($bytes, $pos + 5, $data, 0, $len - 1)
    $ms = New-Object System.IO.MemoryStream(,$data)
    $ms.Position = 2
    $ds = New-Object System.IO.Compression.DeflateStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
    $out = New-Object System.IO.MemoryStream
    try { $ds.CopyTo($out) } catch { }
    $ds.Dispose(); $ms.Dispose()
    $raw = $out.ToArray()
    if ($raw.Length -gt 0) { $ok++ } else { $bad++ }
    if ($i -lt 3) { "chunk $i rawlen=$($raw.Length)" }
}
"total=$total ok=$ok bad=$bad"; $types.GetEnumerator() | ForEach-Object { "comp=$($_.Key) count=$($_.Value)" }

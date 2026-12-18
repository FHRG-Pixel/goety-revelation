param([string]$RegionPath)
Add-Type -AssemblyName System.IO.Compression
$fs = [System.IO.File]::Open($RegionPath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
$msAll = New-Object System.IO.MemoryStream
$fs.CopyTo($msAll); $fs.Dispose()
$bytes = $msAll.ToArray()
$results = @()
function Inflate([byte[]]$data) {
    $ms = New-Object System.IO.MemoryStream(,$data)
    $ms.Position = 2
    $ds = New-Object System.IO.Compression.DeflateStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
    $out = New-Object System.IO.MemoryStream
    try { $ds.CopyTo($out) } catch { }
    $ds.Dispose(); $ms.Dispose()
    return $out.ToArray()
}
for ($i = 0; $i -lt 1024; $i++) {
    $off = 4 * $i
    if ($off + 5 -gt $bytes.Length) { break }
    $val = ([int]$bytes[$off] -shl 24) -bor ([int]$bytes[$off+1] -shl 16) -bor ([int]$bytes[$off+2] -shl 8) -bor [int]$bytes[$off+3]
    $sector = $val -shr 8
    if ($sector -le 0) { continue }
    $pos = $sector * 4096
    if ($pos + 5 -gt $bytes.Length) { continue }
    $len = ([int]$bytes[$pos] -shl 24) -bor ([int]$bytes[$pos+1] -shl 16) -bor ([int]$bytes[$pos+2] -shl 8) -bor [int]$bytes[$pos+3]
    $comp = [int]$bytes[$pos+4]
    if ($len -le 0 -or $pos + 4 + $len -gt $bytes.Length) { continue }
    if ($comp -ne 2) { continue }
    $data = New-Object byte[] ($len - 1)
    [Array]::Copy($bytes, $pos + 5, $data, 0, $len - 1)
    $raw = Inflate $data
    if ($raw.Length -eq 0) { continue }
    $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($raw)
    if ($txt -match 'command_block' -or $txt -match 'scoreboard players add' -or $txt -match 'bolt') {
        $cx = $i % 32; $cz = [math]::Floor($i / 32)
        $results += ("CHUNK {0},{1} (len={2})" -f $cx, $cz, $raw.Length)
        foreach ($m in [regex]::Matches($txt, '[\x20-\x7E]{6,}')) {
            $s = $m.Value
            if ($s -match 'command_block|scoreboard|bolt|Command') { $results += ("   " + $s) }
        }
    }
}
$results

param([string]$RegionPath, [string]$Keywords = "chests/frostyard|windswept_chest|lofty_chest")
Add-Type -AssemblyName System.IO.Compression
$fs = [System.IO.File]::Open($RegionPath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
$msAll = New-Object System.IO.MemoryStream
$fs.CopyTo($msAll); $fs.Dispose()
$bytes = $msAll.ToArray()
function Inflate([byte[]]$data) {
    $ms = New-Object System.IO.MemoryStream(,$data)
    $ms.Position = 2
    $ds = New-Object System.IO.Compression.DeflateStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
    $out = New-Object System.IO.MemoryStream
    try { $ds.CopyTo($out) } catch { }
    $ds.Dispose(); $ms.Dispose()
    return $out.ToArray()
}
$reg = [System.IO.Path]::GetFileNameWithoutExtension($RegionPath)
$hits = 0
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
    if ($txt -match $Keywords) {
        $cx = $i % 32; $cz = [math]::Floor($i / 32)
        $hits++
        Write-Output ("CHUNK {0},{1} global={2},{3} len={4}" -f $cx, $cz, $cx, $cz, $raw.Length)
        foreach ($m in [regex]::Matches($txt, $Keywords)) {
            $s = [math]::Max(0, $m.Index - 90)
            $e = [math]::Min($txt.Length, $m.Index + 120)
            $ctx = $txt.Substring($s, $e - $s)
            $ctx = ($ctx -replace '[^\x20-\x7E]', '.')
            Write-Output ("   ..." + $ctx + "...")
        }
    }
}
Write-Output ("TOTAL_CHUNKS_WITH_HITS=" + $hits)

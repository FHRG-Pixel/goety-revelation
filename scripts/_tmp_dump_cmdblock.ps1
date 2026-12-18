param([string]$RegionPath, [int]$ChunkX, [int]$ChunkZ)
Add-Type -AssemblyName System.IO.Compression
$fs = [System.IO.File]::Open($RegionPath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
$msAll = New-Object System.IO.MemoryStream
$fs.CopyTo($msAll); $fs.Dispose()
$bytes = $msAll.ToArray()
$i = $ChunkZ * 32 + $ChunkX
$off = 4 * $i
$val = [uint64]$bytes[$off] * 16777216 + [uint64]$bytes[$off+1] * 65536 + [uint64]$bytes[$off+2] * 256 + [uint64]$bytes[$off+3]
$sector = [int]($val -shr 8)
"val=$val sector=$sector"
$pos = $sector * 4096
$len = ([int]$bytes[$pos] -shl 24) -bor ([int]$bytes[$pos+1] -shl 16) -bor ([int]$bytes[$pos+2] -shl 8) -bor [int]$bytes[$pos+3]
$data = New-Object byte[] ($len - 1)
[Array]::Copy($bytes, $pos + 5, $data, 0, $len - 1)
$ms = New-Object System.IO.MemoryStream(,$data); $ms.Position = 2
$ds = New-Object System.IO.Compression.DeflateStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
$out = New-Object System.IO.MemoryStream
try { $ds.CopyTo($out) } catch { }
$ds.Dispose(); $ms.Dispose()
$raw = $out.ToArray()
"rawlen=$($raw.Length)"
$latin = [System.Text.Encoding]::GetEncoding(28591).GetString($raw)
$idx = $latin.IndexOf("Command")
"Command@$idx"
if ($idx -ge 0) {
    $start = [Math]::Max(0, $idx - 600); $end = [Math]::Min($raw.Length - 8, $idx + 600)
    for ($p = $start; $p -le $end; $p++) {
        if ($raw[$p] -eq 3 -and $raw[$p+1] -eq 0 -and $raw[$p+2] -eq 1) {
            $name = [char]$raw[$p+3]
            if ($name -eq 'x' -or $name -eq 'y' -or $name -eq 'z') {
                $v = ([int]$raw[$p+4] -shl 24) -bor ([int]$raw[$p+5] -shl 16) -bor ([int]$raw[$p+6] -shl 8) -bor [int]$raw[$p+7]
                "INT $name = $v (offset $p)"
            }
        }
    }
    "--- strings near ---"
    $seg = $latin.Substring($start, $end - $start)
    ([regex]::Matches($seg, '[\x20-\x7E]{4,}') | ForEach-Object { $_.Value }) | Select-Object -First 40
}

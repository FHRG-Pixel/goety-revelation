param([string]$RegionPath)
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
function ReadInt([byte[]]$b, [int]$p) {
    return ([int]$b[$p] -shl 24) -bor ([int]$b[$p+1] -shl 16) -bor ([int]$b[$p+2] -shl 8) -bor [int]$b[$p+3]
}
$needleName = 'goety:chest'
$needle = New-Object byte[] (2 + $needleName.Length)
$needle[0] = 0; $needle[1] = $needleName.Length
for ($k = 0; $k -lt $needleName.Length; $k++) { $needle[2 + $k] = [byte][char]$needleName[$k] }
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
    $cx = ($i % 32) + 512; $cz = [math]::Floor($i / 32) + 672
    for ($p = 0; $p -lt $raw.Length - $needle.Length; $p++) {
        $match = $true
        for ($k = 0; $k -lt $needle.Length; $k++) {
            if ($raw[$p + $k] -ne $needle[$k]) { $match = $false; break }
        }
        if (-not $match) { continue }
        $start = [math]::Max(0, $p - 2000)
        for ($q = $p - 24; $q -ge $start; $q--) {
            if ($raw[$q] -eq 3 -and $raw[$q+1] -eq 0 -and $raw[$q+2] -eq 1 -and $raw[$q+3] -eq 0x78) {
                if ($q + 24 -gt $raw.Length) { continue }
                if ($raw[$q+8] -eq 3 -and $raw[$q+9] -eq 0 -and $raw[$q+10] -eq 1 -and $raw[$q+11] -eq 0x79) {
                    if ($raw[$q+16] -eq 3 -and $raw[$q+17] -eq 0 -and $raw[$q+18] -eq 1 -and $raw[$q+19] -eq 0x7A) {
                        $xv = ReadInt $raw ($q + 4); $yv = ReadInt $raw ($q + 12); $zv = ReadInt $raw ($q + 20)
                        Write-Output ("chest x={0} y={1} z={2} chunk={3},{4}" -f $xv, $yv, $zv, $cx, $cz)
                        break
                    }
                }
            }
        }
    }
}

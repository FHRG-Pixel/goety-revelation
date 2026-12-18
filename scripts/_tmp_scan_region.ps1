param(
    [Parameter(Mandatory=$true)][string]$RegionPath,
    [string[]]$Needles = @('minecraft:spawner','minecraft:chest')
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression | Out-Null
try { Add-Type -AssemblyName System.IO.Compression.FileSystem | Out-Null } catch { }

$fs = [System.IO.File]::Open($RegionPath, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
$ms = New-Object System.IO.MemoryStream
$fs.CopyTo($ms); $fs.Dispose()
$bytes = $ms.ToArray(); $ms.Dispose()
Write-Output ("file=" + $RegionPath + " size=" + $bytes.Length)

function BEInt([byte[]]$b, [int]$p) {
    return ([int]$b[$p] -shl 24) -bor ([int]$b[$p+1] -shl 16) -bor ([int]$b[$p+2] -shl 8) -bor [int]$b[$p+3]
}
function Inflate([byte[]]$data, [int]$comp) {
    try {
        if ($comp -eq 2) {
            $in = New-Object System.IO.MemoryStream(,$data)
            $in.Position = 2
            $ds = New-Object System.IO.Compression.DeflateStream($in, [System.IO.Compression.CompressionMode]::Decompress)
            $out = New-Object System.IO.MemoryStream
            $ds.CopyTo($out); $ds.Dispose(); $in.Dispose()
            return $out.ToArray()
        } elseif ($comp -eq 1) {
            $in = New-Object System.IO.MemoryStream(,$data)
            $gz = New-Object System.IO.Compression.GZipStream($in, [System.IO.Compression.CompressionMode]::Decompress)
            $out = New-Object System.IO.MemoryStream
            $gz.CopyTo($out); $gz.Dispose(); $in.Dispose()
            return $out.ToArray()
        } elseif ($comp -eq 3) {
            return $data
        }
    } catch { }
    return $null
}

$fileBase = [System.IO.Path]::GetFileName($RegionPath)
$m = [regex]::Match($fileBase, 'r\.(-?\d+)\.(-?\d+)\.mca')
$rx = [int]$m.Groups[1].Value; $rz = [int]$m.Groups[2].Value
Write-Output ("region=" + $rx + "," + $rz)

$total = 0
for ($i = 0; $i -lt 1024; $i++) {
    $off = 4 * $i
    if ($off + 4 -gt $bytes.Length) { break }
    $sector = ([int]$bytes[$off] -shl 16) -bor ([int]$bytes[$off+1] -shl 8) -bor [int]$bytes[$off+2]
    if ($sector -le 0) { continue }
    $pos = $sector * 4096
    if ($pos + 5 -gt $bytes.Length) { continue }
    $len = BEInt $bytes $pos
    $comp = [int]$bytes[$pos + 4]
    if ($len -le 1 -or ($pos + 4 + $len) -gt $bytes.Length) { continue }
    $data = New-Object byte[] ($len - 1)
    [Array]::Copy($bytes, $pos + 5, $data, 0, $len - 1)
    $raw = Inflate $data $comp
    if ($raw -eq $null -or $raw.Length -lt 100) { continue }
    $cx = ($rx * 32) + ($i % 32)
    $cz = ($rz * 32) + [math]::Floor($i / 32)
    $s = [System.Text.Encoding]::ASCII.GetString($raw)
    foreach ($needle in $Needles) {
        $idx = 0
        while (($idx = $s.IndexOf($needle, $idx, [System.StringComparison]::Ordinal)) -ge 0) {
            $start = [math]::Max(0, $idx - 400)
            $xv = $null; $yv = $null; $zv = $null
            for ($q = $idx - 12; $q -ge $start; $q--) {
                if ($raw[$q] -eq 3 -and $raw[$q+1] -eq 0 -and $raw[$q+2] -eq 1) {
                    $n = $raw[$q+3]
                    if ($n -eq 0x78 -and $xv -eq $null -and ($q + 8) -lt $raw.Length) { $xv = BEInt $raw ($q + 4) }
                    elseif ($n -eq 0x79 -and $yv -eq $null -and ($q + 8) -lt $raw.Length) { $yv = BEInt $raw ($q + 4) }
                    elseif ($n -eq 0x7A -and $zv -eq $null -and ($q + 8) -lt $raw.Length) { $zv = BEInt $raw ($q + 4) }
                }
                if ($xv -ne $null -and $yv -ne $null -and $zv -ne $null) { break }
            }
            if ($xv -ne $null -and $yv -ne $null -and $zv -ne $null) {
                $okx = [math]::Abs($xv - ($cx * 16 + 8)) -le 16
                $okz = [math]::Abs($zv - ($cz * 16 + 8)) -le 16
                if ($okx -and $okz -and $yv -ge -64 -and $yv -le 320) {
                    Write-Output ("HIT {0} x={1} y={2} z={3} chunk={4},{5}" -f $needle, $xv, $yv, $zv, $cx, $cz)
                    $total++
                }
            }
            $idx += $needle.Length
        }
    }
}
Write-Output ("hits=" + $total)

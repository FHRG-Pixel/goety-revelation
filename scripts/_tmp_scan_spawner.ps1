$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$goety = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar"
$outDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3_natural\_probe"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

function Gunzip([byte[]]$data) {
    $in = New-Object System.IO.MemoryStream(,$data)
    $gz = New-Object System.IO.Compression.GZipStream($in, [System.IO.Compression.CompressionMode]::Decompress)
    $out = New-Object System.IO.MemoryStream
    try { $gz.CopyTo($out) } catch { }
    $gz.Dispose(); $in.Dispose()
    return $out.ToArray()
}
function CountSub([byte[]]$hay, [byte[]]$needle) {
    $c = 0
    $lim = $hay.Length - $needle.Length
    for ($i = 0; $i -le $lim; $i++) {
        if ($hay[$i] -ne $needle[0]) { continue }
        $ok = $true
        for ($k = 1; $k -lt $needle.Length; $k++) { if ($hay[$i+$k] -ne $needle[$k]) { $ok = $false; break } }
        if ($ok) { $c++ }
    }
    return $c
}
function Asc([string]$s) { return [System.Text.Encoding]::ASCII.GetBytes($s) }

$spawner = Asc 'minecraft:spawner'
$chest   = Asc 'minecraft:chest'
$lines = New-Object System.Collections.Generic.List[string]

$z = [System.IO.Compression.ZipFile]::OpenRead($goety)
$entries = $z.Entries | Where-Object { $_.FullName -match '^data/goety/structures?/.*\.nbt$' } | Sort-Object FullName
Write-Output ("structure_nbt_entries=" + $entries.Count)
foreach ($e in $entries) {
    $s = $e.Open()
    $ms = New-Object System.IO.MemoryStream
    $s.CopyTo($ms); $s.Close()
    $raw = Gunzip $ms.ToArray()
    $ms.Dispose()
    $sc = CountSub $raw $spawner
    $cc = CountSub $raw $chest
    $line = ("{0}`tlen={1}`tspawner={2}`tchest={3}" -f $e.FullName, $raw.Length, $sc, $cc)
    $lines.Add($line)
    Write-Output $line
}
$z.Dispose()
$lines | Out-File -FilePath (Join-Path $outDir 'spawner_scan.txt') -Encoding UTF8

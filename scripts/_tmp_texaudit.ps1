Add-Type -AssemblyName System.IO.Compression.FileSystem
$jr = "C:\Users\1\Documents\Goety-Revelation\goety-revelation\build\libs\goety-revelation-0.1.0.jar"
$gz = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar"
function Load-Zip($p) { $z = [System.IO.Compression.ZipFile]::OpenRead($p); $h = @{}; foreach ($e in $z.Entries) { $h[$e.FullName] = $e }; return @{ Zip = $z; Map = $h } }
$A = Load-Zip $jr
$B = Load-Zip $gz
function Read-Entry($m, $n) { if ($m.Map.ContainsKey($n)) { $sr = New-Object System.IO.StreamReader($m.Map[$n].Open()); $t = $sr.ReadToEnd(); $sr.Close(); return $t } return $null }
function Has-Tex($path) { if ($A.Map.ContainsKey($path) -or $B.Map.ContainsKey($path)) { return $true } return $false }
function Has-Model($path) { if ($A.Map.ContainsKey($path) -or $B.Map.ContainsKey($path)) { return $true } return $false }
$bad = @()
foreach ($n in $A.Map.Keys) {
    if ($n -notmatch '^assets/[^/]+/models/.+\.json$') { continue }
    $t = Read-Entry $A $n
    if (-not $t) { continue }
    try { $j = $t | ConvertFrom-Json } catch { $bad += "BADJSON $n"; continue }
    if ($j.textures) {
        foreach ($p in $j.textures.PSObject.Properties) {
            $tx = $p.Value
            if ($tx -isnot [string]) { continue }
            if ($tx.StartsWith("#")) { continue }
            $tid = $tx
            if ($tid -notmatch ':') { $tid = "minecraft:$tid" }
            $ns = ($tid -split ':')[0]
            $path = ($tid -split ':')[1]
            if ($ns -eq 'goety_revelation' -or $ns -eq 'goetyrevelation' -or $ns -eq 'revelationfix') {
                if (-not (Has-Tex "assets/$ns/textures/$path.png")) { $bad += "TEX-MISSING $n -> $tx" }
            }
        }
    }
    if ($j.parent) {
        $pv = $j.parent
        if ($pv -notmatch ':') { $pv = "minecraft:$pv" }
        $pns = ($pv -split ':')[0]
        $pp = ($pv -split ':')[1]
        if (-not (Has-Model "assets/$pns/models/$pp.json")) { $bad += "PARENT-MISSING $n -> $pv" }
    }
}
$A.Zip.Dispose()
$B.Zip.Dispose()
$bad | Sort-Object -Unique
Write-Output "TOTAL=$($bad.Count)"

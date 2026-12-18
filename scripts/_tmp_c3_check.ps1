param(
    [string]$Jar = "C:\Users\1\Documents\Goety-Revelation\goety-revelation\build\libs\goety-revelation-0.1.0.jar",
    [string]$Src = "C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\java\com\goetyrevelation",
    [string]$GoetyJar = "",
    [string]$ClientJar = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\1.21.1-NeoForge_21.1.265.jar"
)
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zi = [System.IO.Compression.ZipFile]::OpenRead($Jar)
$names = New-Object 'System.Collections.Generic.HashSet[string]'
foreach ($e in $zi.Entries) { [void]$names.Add($e.FullName) }

function Read-EntryText($zip, [string]$name) {
    $e = $zip.GetEntry($name)
    if (-not $e) { return $null }
    $sr = New-Object System.IO.StreamReader($e.Open())
    $t = $sr.ReadToEnd(); $sr.Close(); return $t
}

$itemIds = New-Object 'System.Collections.Generic.SortedSet[string]'
$srcText = Get-Content "$Src\RevelationLegacyItems.java" -Raw
foreach ($m in [regex]::Matches($srcText, 'ITEMS\.registerSimpleItem\(\s*"([a-z0-9_]+)"')) { [void]$itemIds.Add($m.Groups[1].Value) }
foreach ($m in [regex]::Matches($srcText, 'ITEMS\.register\("([a-z0-9_]+)"')) { [void]$itemIds.Add($m.Groups[1].Value) }
foreach ($m in [regex]::Matches($srcText, '\b(?:spectre|spider|spiderDarkmage|spectreDarkmage|apocalyptium|unique)\("([a-z0-9_]+)"')) { [void]$itemIds.Add($m.Groups[1].Value) }
$blockText = Get-Content "$Src\block\ModBlocks.java" -Raw
foreach ($m in [regex]::Matches($blockText, 'BLOCKS\.register\("([a-z0-9_]+)"')) { [void]$itemIds.Add($m.Groups[1].Value) }

$goetyZip = $null
if ($GoetyJar -ne "" -and (Test-Path $GoetyJar)) { $goetyZip = [System.IO.Compression.ZipFile]::OpenRead($GoetyJar) }
$clientZip = $null
if (Test-Path $ClientJar) { $clientZip = [System.IO.Compression.ZipFile]::OpenRead($ClientJar) }

function Get-ZipNames($zip) {
    $set = New-Object 'System.Collections.Generic.HashSet[string]'
    if ($zip) { foreach ($e in $zip.Entries) { [void]$set.Add($e.FullName) } }
    return $set
}
$goetyNames = Get-ZipNames $goetyZip
$clientNames = Get-ZipNames $clientZip

function Test-Asset([string]$ns, [string]$rel) {
    if ($ns -eq "minecraft") { return $clientNames.Contains($rel) }
    if ($ns -eq "goety_revelation") { return $names.Contains($rel) }
    if ($ns -eq "goety") { return $goetyNames.Contains($rel) }
    return $false
}

function Resolve-Model([string]$ns, [string]$path, [ref]$visited) {
    $key = "$ns`:$path"
    if ($visited.Value.Contains($key)) { return }
    [void]$visited.Value.Add($key)
    $f = "assets/$ns/models/$path.json"
    if (-not (Test-Asset $ns $f)) { Write-Output "FAIL_MODEL_MISSING $key ($f)"; return }
    if ($ns -ne "goety_revelation") { return }
    $txt = Read-EntryText $zi $f
    if (-not $txt) { return }
    try { $j = $txt | ConvertFrom-Json } catch { Write-Output "FAIL_JSON $key"; return }
    if ($j.textures) {
        foreach ($p in $j.textures.PSObject.Properties) {
            $v = [string]$p.Value
            if ($v -match '^#') { continue }
            if ($v -match '^([a-z0-9_]+):(.+)$') { $tns = $Matches[1]; $tpath = $Matches[2] }
            else { $tns = "minecraft"; $tpath = $v }
            $tf = "assets/$tns/textures/$tpath.png"
            if (-not (Test-Asset $tns $tf)) { Write-Output "FAIL_TEXTURE $key -> $tns`:$tpath ($tf)" }
        }
    }
    if ($j.parent) {
        $par = [string]$j.parent
        if ($par -eq "builtin/entity" -or $par -eq "builtin/generated") { Write-Output "NOTE_ENTITY $key ($par)"; return }
        if ($par -match '^([a-z0-9_]+):(.+)$') { $pns = $Matches[1]; $ppath = $Matches[2] }
        else { $pns = "minecraft"; $ppath = $par }
        Resolve-Model $pns $ppath $visited
    }
}

$failCount = 0
$modelCount = 0
foreach ($id in $itemIds) {
    $modelCount++
    $mf = "assets/goety_revelation/models/item/$id.json"
    if (-not $names.Contains($mf)) { Write-Output "FAIL_ITEM_MODEL_MISSING goety_revelation:$id ($mf)"; $failCount++; continue }
    $visited = New-Object 'System.Collections.Generic.HashSet[string]'
    $out = Resolve-Model "goety_revelation" "item/$id" ([ref]$visited)
    foreach ($line in $out) { Write-Output $line; if ($line -like "FAIL*") { $failCount++ } }
}

Write-Output "ITEM_COUNT=$($itemIds.Count) MODEL_CHECKED=$modelCount FAIL_COUNT=$failCount"
Write-Output "ITEM_IDS=" + (($itemIds) -join ",")

$zi.Dispose(); if ($goetyZip) { $goetyZip.Dispose() }; if ($clientZip) { $clientZip.Dispose() }

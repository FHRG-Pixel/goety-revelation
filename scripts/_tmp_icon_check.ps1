param([string]$Jar = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-revelation-0.1.0.jar")

Add-Type -AssemblyName System.IO.Compression.FileSystem
$z = [System.IO.Compression.ZipFile]::OpenRead($Jar)
$map = @{}
foreach ($e in $z.Entries) { $map[$e.FullName] = $e }
$client = [System.IO.Compression.ZipFile]::OpenRead("C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\1.21.1-NeoForge_21.1.265.jar")
$cset = New-Object 'System.Collections.Generic.HashSet[string]'
foreach ($e in $client.Entries) { [void]$cset.Add($e.FullName) }
$goety = [System.IO.Compression.ZipFile]::OpenRead("C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar")
$gset = New-Object 'System.Collections.Generic.HashSet[string]'
foreach ($e in $goety.Entries) { [void]$gset.Add($e.FullName) }

function Read-Entry($name) {
    if (-not $map.ContainsKey($name)) { return $null }
    $sr = New-Object System.IO.StreamReader($map[$name].Open())
    $t = $sr.ReadToEnd(); $sr.Close(); return $t
}

function Test-Tex([string]$ns, [string]$path) {
    if ($ns -eq "minecraft") { return $cset.Contains("assets/minecraft/textures/$path.png") }
    if ($ns -eq "goety") { return $gset.Contains("assets/goety/textures/$path.png") }
    return $map.ContainsKey("assets/$ns/textures/$path.png")
}

$modelCache = @{}
function Resolve-Model($rid, $depth) {
    if ($depth -gt 10) { return @{ ok=$false; reason="depth"; tex=@() } }
    if ($rid -like "builtin/*") { return @{ ok=$true; reason="builtin"; tex=@() } }
    $parts = $rid.Split(":")
    if ($parts.Count -lt 2) { return @{ ok=$true; reason="vanilla"; tex=@("vanilla") } }
    $ns = $parts[0]
    $path = $parts[1]
    if ($ns -eq "minecraft") { return @{ ok=$true; reason="vanilla"; tex=@("vanilla") } }
    $cand1 = "assets/" + $ns + "/models/item/" + $path + ".json"
    $cand2 = "assets/" + $ns + "/models/" + $path + ".json"
    $modelName = $null
    if ($map.ContainsKey($cand1)) { $modelName = $cand1 }
    elseif ($map.ContainsKey($cand2)) { $modelName = $cand2 }
    elseif ($ns -eq "goety" -and $gset.Contains($cand1)) { return @{ ok=$true; reason="goety-model"; tex=@("goety") } }
    elseif ($ns -eq "goety" -and $gset.Contains($cand2)) { return @{ ok=$true; reason="goety-model"; tex=@("goety") } }
    if ($modelName -eq $null) { return @{ ok=$false; reason=("model-missing:" + $cand1); tex=@() } }
    if ($modelCache.ContainsKey($modelName)) { return $modelCache[$modelName] }
    $json = Read-Entry $modelName | ConvertFrom-Json
    $textures = @()
    $ok = $true
    $reason = ""
    if ($json.PSObject.Properties.Name -contains "textures") {
        foreach ($p in $json.textures.PSObject.Properties) {
            $v = [string]$p.Value
            if ($v.StartsWith("#")) { continue }
            $tp = $v.Split(":")
            if ($tp.Count -lt 2) { $tp = @("minecraft", $v) }
            $tns = $tp[0]
            $tpath = $tp[1]
            if ($tns -eq "minecraft") { $textures += "vanilla"; continue }
            if (Test-Tex $tns $tpath) { $textures += "$tns`:$tpath" } else { $ok = $false; $reason = ("tex-missing:" + $tns + ":" + $tpath) }
        }
    }
    if ($json.PSObject.Properties.Name -contains "parent") {
        $pr = Resolve-Model ([string]$json.parent) ($depth + 1)
        if (-not $pr.ok) { $ok = $false; if ($reason -eq "") { $reason = $pr.reason } }
        $textures += $pr.tex
    }
    $res = @{ ok=$ok; reason=$reason; tex=$textures }
    $modelCache[$modelName] = $res
    return $res
}

$entries = $map.Keys | Where-Object { $_ -match '^assets/goety/patchouli_books/black_book/zh_cn/entries/.+\.json$' } | Sort-Object
$cats = $map.Keys | Where-Object { $_ -match '^assets/goety/patchouli_books/black_book/zh_cn/categories/.+\.json$' } | Sort-Object
Write-Output ("ENTRY_COUNT=" + $entries.Count + " CATEGORY_COUNT=" + $cats.Count)

$fail = 0
$noicon = 0
foreach ($en in $entries) {
    $o = (Read-Entry $en) | ConvertFrom-Json
    $icon = [string]$o.icon
    $short = ($en -replace '^.*entries/','')
    if ([string]::IsNullOrWhiteSpace($icon)) { Write-Output ("NO_ICON " + $short); $noicon++; continue }
    $r = Resolve-Model $icon 0
    if ($r.ok) {
        $u = ($r.tex | Select-Object -Unique) -join ";"
        Write-Output ("OK   " + $short + " icon=" + $icon + " tex=" + $u)
    } else {
        Write-Output ("FAIL " + $short + " icon=" + $icon + " reason=" + $r.reason)
        $fail++
    }
}
foreach ($c in $cats) {
    $o = (Read-Entry $c) | ConvertFrom-Json
    $icon = [string]$o.icon
    $short = ($c -replace '^.*categories/','')
    if ([string]::IsNullOrWhiteSpace($icon)) { Write-Output ("CAT_NO_ICON " + $short); continue }
    $r = Resolve-Model $icon 0
    if ($r.ok) { Write-Output ("CAT_OK " + $short + " icon=" + $icon) }
    else { Write-Output ("CAT_FAIL " + $short + " icon=" + $icon + " reason=" + $r.reason); $fail++ }
}
Write-Output ("FAIL_COUNT=" + $fail + " NO_ICON_COUNT=" + $noicon)
$z.Dispose(); $client.Dispose(); $goety.Dispose()

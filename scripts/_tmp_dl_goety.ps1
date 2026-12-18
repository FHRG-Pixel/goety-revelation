$ErrorActionPreference = "Stop"
Get-Process curl -ErrorAction SilentlyContinue | Stop-Process -Force
$dir = "C:\Users\1\Documents\Goety-Revelation\_compare\goety_dl"
New-Item -ItemType Directory -Force -Path $dir | Out-Null
Get-ChildItem $dir -Filter "part_*.bin" -ErrorAction SilentlyContinue | Remove-Item -Force
$url = "https://cdn.modrinth.com/data/4ZVIxU8x/versions/9DZs33ZX/goety-3.2.3.jar"
$total = 98650609
$parts = 8
$procs = @()
for ($i = 0; $i -lt $parts; $i++) {
    $start = [math]::Floor($total * $i / $parts)
    $end = [math]::Ceiling($total * ($i + 1) / $parts) - 1
    $out = Join-Path $dir ("part_$i.bin")
    $procs += Start-Process -FilePath "curl.exe" -ArgumentList @("-s", "--ssl-no-revoke", "--max-time", "900", "-r", "$start-$end", "-o", $out, $url) -PassThru -NoNewWindow
}
$procs | Wait-Process
$sizes = 0
$list = @()
for ($i = 0; $i -lt $parts; $i++) {
    $f = Join-Path $dir ("part_$i.bin")
    if (-not (Test-Path $f)) { throw "missing $f" }
    $len = (Get-Item $f).Length
    $sizes += $len
    $list += $f
}
"parts total=$sizes expected=$total"
if ($sizes -ne $total) { throw "size mismatch" }
$dest = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.3.jar"
$tmp = Join-Path $dir "goety-3.2.3.jar"
if (Test-Path $tmp) { Remove-Item $tmp -Force }
cmd /c ("copy /b " + ($list -join "+") + " `"$tmp`"") | Out-Null
$hash = (Get-FileHash $tmp -Algorithm SHA1).Hash
"sha1=$hash"
if ($hash -ne "607DBE55A0AACA21E6632ABDF487845A228A4F48") { throw "sha1 mismatch" }
Copy-Item $tmp $dest -Force
"installed=$dest size=$((Get-Item $dest).Length)"

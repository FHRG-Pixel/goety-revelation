$goety = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar"
$client = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\1.21.1-NeoForge_21.1.265.jar"
$outDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3\_probe"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }
Add-Type -AssemblyName System.IO.Compression.FileSystem

function DumpEntry($jarPath, $entry, $outName) {
    $z = [System.IO.Compression.ZipFile]::OpenRead($jarPath)
    $e = $z.Entries | Where-Object { $_.FullName -eq $entry } | Select-Object -First 1
    if (-not $e) { Write-Output ("MISS " + $entry); $z.Dispose(); return }
    $s = $e.Open()
    $out = Join-Path $outDir $outName
    $fs = [System.IO.File]::Create($out)
    $s.CopyTo($fs)
    $fs.Close(); $s.Close(); $z.Dispose()
    Write-Output ("OK " + $outName + " " + (Get-Item $out).Length)
}

DumpEntry $goety "assets/goety/patchouli_books/black_book/zh_cn/entries/intro/cursed_infuser.json" "infuser_zh.json"
DumpEntry $client "data/minecraft/worldgen/placed_feature/monster_room.json" "monster_room_placed.json"
DumpEntry $client "data/minecraft/worldgen/configured_feature/monster_room.json" "monster_room_conf.json"
DumpEntry $client "data/minecraft/worldgen/structure/monster_room.json" "monster_room_struct.json"

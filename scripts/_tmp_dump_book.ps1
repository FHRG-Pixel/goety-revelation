$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$goety = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.1-1.21.1.jar"
$outDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3_natural\_probe\book_zh"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }
$z = [System.IO.Compression.ZipFile]::OpenRead($goety)
$n = 0
foreach ($e in $z.Entries) {
    if ($e.FullName -like 'assets/goety/patchouli_books/black_book/zh_cn/entries/*.json') {
        $rel = $e.FullName.Substring('assets/goety/patchouli_books/black_book/zh_cn/entries/'.Length)
        $dest = Join-Path $outDir ($rel -replace '/', '__')
        $s = $e.Open(); $fs = [System.IO.File]::Create($dest); $s.CopyTo($fs); $fs.Close(); $s.Close()
        $n++
    }
}
$z.Dispose()
Write-Output ("extracted=" + $n)

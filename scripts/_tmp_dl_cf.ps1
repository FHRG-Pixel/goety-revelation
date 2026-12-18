$ErrorActionPreference = "Stop"
$dest = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\mods\goety-3.2.3.jar"
if (Test-Path $dest) { Remove-Item $dest -Force }
curl.exe -L --ssl-no-revoke --max-time 600 -o $dest "https://mediafilez.forgecdn.net/files/9668/15/goety-3.2.3.jar"
$f = Get-Item $dest
"size=$($f.Length)"
"sha1=$((Get-FileHash $dest -Algorithm SHA1).Hash)"

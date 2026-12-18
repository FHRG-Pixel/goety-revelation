$ErrorActionPreference = "Stop"
$mc = "C:\Users\1\Desktop\.minecraft"; $gd = "$mc\versions\1.21.1-NeoForge_21.1.265"; $vn = "1.21.1-NeoForge_21.1.265"
$j = Get-Content "$gd\$vn.json" -Raw | ConvertFrom-Json
$lib = "$mc\libraries"; $nat = "$gd\$vn-natives"; $assets = "$mc\assets"
$sv = Get-ChildItem "$gd\saves" -Directory | Where-Object { $_.Name -ne "quicktest" } | Select-Object -First 1
if ($sv -and -not (Test-Path "$gd\saves\quicktest")) { Copy-Item $sv.FullName "$gd\saves\quicktest" -Recurse }
function OK($r) { if ($r.os) { if ($r.os.name -and $r.os.name -ne "windows") { return $false }; if ($r.os.arch -and $r.os.arch -ne "x86_64") { return $false } }; if ($r.features) { return $false }; return $true }
$cps = New-Object System.Collections.Generic.List[string]
foreach ($l in $j.libraries) { $ok = $true; if ($l.rules) { $ok = $false; foreach ($r in $l.rules) { if (OK $r) { $ok = ($r.action -eq "allow") } } }; if ($ok -and $l.downloads -and $l.downloads.artifact -and $l.downloads.artifact.path) { $cps.Add((Join-Path $lib ($l.downloads.artifact.path -replace "/", "\"))) } }
$cps.Insert(0, "$gd\$vn.jar"); $cp = (@($cps | Select-Object -Unique)) -join ";"
$v = @{ '${natives_directory}'=$nat; '${launcher_name}'='PCL'; '${launcher_version}'='2.8.5'; '${classpath}'=$cp; '${version_name}'=$vn; '${library_directory}'=$lib; '${classpath_separator}'=';'; '${game_directory}'=$gd; '${assets_root}'=$assets; '${assets_index_name}'=$j.assetIndex.id; '${auth_player_name}'='Dev'; '${auth_uuid}'='00000000-0000-0000-0000-000000000000'; '${auth_access_token}'='0'; '${clientid}'='0'; '${auth_xuid}'='0'; '${user_type}'='legacy'; '${version_type}'='release' }
function E($t) { $o = $t; foreach ($k in $v.Keys) { $o = $o.Replace($k, $v[$k]) }; return $o }
function GA($list) { $res = New-Object System.Collections.Generic.List[string]; foreach ($a in $list) { if ($a -is [string]) { $res.Add((E $a)) } else { $ok = $false; foreach ($r in $a.rules) { if (OK $r) { $ok = ($r.action -eq "allow") } }; if ($ok) { foreach ($x in @($a.value)) { $res.Add((E $x)) } } } }; return $res }
$jvm = GA $j.arguments.jvm; $g = GA $j.arguments.game; $g = @("--quickPlaySingleplayer", "quicktest") + $g
$javaw = "C:\Users\1\Documents\Goety-Revelation\tools\jdk-21.0.13+9\bin\javaw.exe"
$all = @("-Xmx4G", "-Xms1G", "-XX:-OmitStackTraceInFastThrow") + $jvm + @($j.mainClass) + $g
$p = Start-Process -FilePath $javaw -ArgumentList $all -WorkingDirectory $gd -PassThru
Write-Output "pid=$($p.Id)"; $p.WaitForExit(); Write-Output "exited=$($p.ExitCode)"

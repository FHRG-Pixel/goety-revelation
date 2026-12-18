param([string]$Version = "1.20.1-Forge_47.4.28", [string]$World = "新的世界", [switch]$Hold)
$ErrorActionPreference = "Stop"
$mc = "C:\Users\1\Desktop\.minecraft"
$v = Join-Path $mc "versions\$Version"
$jsonPath = Join-Path $v "$Version.json"
$json = Get-Content $jsonPath -Raw | ConvertFrom-Json
$natives = Join-Path $v "$Version-natives"
$libDir = Join-Path $mc "libraries"
function Test-Rules($rules) {
    if (-not $rules -or $rules.Count -eq 0) { return $true }
    $allowed = $false
    foreach ($r in $rules) {
        $m = $true
        if ($r.os) {
            if ($r.os.name -and $r.os.name -ne 'windows') { $m = $false }
            if ($r.os.arch -and $r.os.arch -ne 'x86_64') { $m = $false }
        }
        if ($r.features) { $m = $false }
        if ($m) { $allowed = ($r.action -eq 'allow') }
    }
    return $allowed
}
$libs = @()
$seen = New-Object System.Collections.Generic.HashSet[string]
foreach ($lib in $json.libraries) {
    if ($lib.rules) { if (-not (Test-Rules $lib.rules)) { continue } }
    if ($lib.downloads -and $lib.downloads.artifact -and $lib.downloads.artifact.path) {
        $p = Join-Path $libDir ($lib.downloads.artifact.path -replace '/', '\')
        if ($seen.Add($p)) { $libs += $p }
    }
}
$vj = Join-Path $v "$Version.jar"
if ($seen.Add($vj)) { $libs += $vj }
$cp = ($libs -join ";")
$jvm = @()
foreach ($a in $json.arguments.jvm) {
    $vals = @()
    if ($a -is [string]) { $vals = @($a) }
    elseif ($a.value) { if (Test-Rules $a.rules) { $vals = @($a.value) } }
    foreach ($raw in $vals) {
        $s = [string]$raw
        $s = $s.Replace('${natives_directory}', $natives)
        $s = $s.Replace('${launcher_name}', 'PCL')
        $s = $s.Replace('${launcher_version}', '408')
        $s = $s.Replace('${classpath}', $cp)
        $s = $s.Replace('${version_name}', $Version)
        $s = $s.Replace('${library_directory}', $libDir)
        $s = $s.Replace('${classpath_separator}', ';')
        $jvm += $s
    }
}
$jvm += "-Xmx4G"
$game = @()
foreach ($a in $json.arguments.game) {
    $vals = @()
    if ($a -is [string]) { $vals = @($a) }
    elseif ($a.value) { if (Test-Rules $a.rules) { $vals = @($a.value) } }
    foreach ($raw in $vals) {
        $s = [string]$raw
        $s = $s.Replace('${auth_player_name}', 'Dev')
        $s = $s.Replace('${version_name}', $Version)
        $s = $s.Replace('${game_directory}', $v)
        $s = $s.Replace('${assets_root}', (Join-Path $mc 'assets'))
        $s = $s.Replace('${assets_index_name}', $json.assetIndex.id)
        $s = $s.Replace('${auth_uuid}', '00000000-0000-0000-0000-000000000000')
        $s = $s.Replace('${auth_access_token}', '0')
        $s = $s.Replace('${user_type}', 'legacy')
        $s = $s.Replace('${version_type}', 'release')
        $s = $s.Replace('${clientid}', '')
        $s = $s.Replace('${auth_xuid}', '')
        $s = $s.Replace('${user_properties}', '{}')
        if ($s.Trim() -ne '') { $game += $s }
    }
}
$java = "C:\Users\1\AppData\Roaming\ModrinthApp\meta\java_versions\zulu21.52.203-ca-jre21.0.12.1-win_x64\bin\java.exe"
$allArgs = @()
$allArgs += $jvm
$allArgs += $json.mainClass
$allArgs += $game
$allArgs += @('--width', '854', '--height', '480')
$argFile = "C:\Users\1\Documents\Goety-Revelation\_tmp_argfile_1201.txt"
$lines = foreach ($a in $allArgs) { if ($a -match '[\s]') { '"' + $a + '"' } else { $a } }
$enc = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($argFile, [string[]]$lines, $enc)
"argcount=$($allArgs.Count) cmdlen=$(($allArgs -join ' ').Length)" | Write-Output
$log = "C:\Users\1\Documents\Goety-Revelation\_compare\launch_logs\launch1201_stdout.txt"
$errlog = "C:\Users\1\Documents\Goety-Revelation\_compare\launch_logs\launch1201_stderr.txt"
New-Item -ItemType Directory -Force -Path (Split-Path $log) | Out-Null
$p = Start-Process -FilePath $java -ArgumentList (@("@" + $argFile) + @('--quickPlaySingleplayer', $World)) -WorkingDirectory $v -RedirectStandardOutput $log -RedirectStandardError $errlog -PassThru
Write-Output ("launched pid=" + $p.Id)
Start-Sleep -Seconds 8
$alive = Get-Process -Id $p.Id -ErrorAction SilentlyContinue
if ($alive) { "alive after 8s" } else { "exited after 8s"; "--- stderr ---"; Get-Content $errlog -Tail 30; "--- stdout ---"; Get-Content $log -Tail 30 }
if ($Hold) {
    Write-Output ("holding pid=" + $p.Id)
    while (-not $p.HasExited) { Start-Sleep -Seconds 5 }
    Write-Output ("java exited code=" + $p.ExitCode)
}

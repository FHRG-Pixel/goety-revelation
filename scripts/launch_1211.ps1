$ErrorActionPreference = 'Stop'
$mc = 'C:\Users\1\Desktop\.minecraft'
$verName = '1.21.1-NeoForge_21.1.265'
$gameDir = "$mc\versions\$verName"
$jsonPath = "$gameDir\$verName.json"
$j = Get-Content $jsonPath -Raw | ConvertFrom-Json

$libDir = "$mc\libraries"
$natives = "$gameDir\$verName-natives"
$assets = "$mc\assets"

function Test-Allow($obj) {
    if (-not $obj.rules) { return $true }
    $allow = $false
    foreach ($r in $obj.rules) {
        $os = $r.os
        $match = $true
        if ($os) {
            if ($os.name -and $os.name -ne 'windows') { $match = $false }
            if ($os.arch -and $os.arch -ne 'x86_64') { $match = $false }
        }
        if ($match) { $allow = ($r.action -eq 'allow') }
    }
    return $allow
}

$cpParts = @()
foreach ($lib in $j.libraries) {
    if (-not (Test-Allow $lib)) { continue }
    if ($lib.downloads -and $lib.downloads.artifact -and $lib.downloads.artifact.path) {
        $cpParts += (Join-Path $libDir $lib.downloads.artifact.path)
    } elseif ($lib.name) {
        $parts = $lib.name.Split(':')
        if ($parts.Count -ge 3) {
            $cpParts += (Join-Path $libDir ($parts[0].Replace('.', '\') + '\' + $parts[1] + '\' + $parts[2] + '\' + $parts[1] + '-' + $parts[2] + '.jar'))
        }
    }
}
$verJar = "$gameDir\$verName.jar"
if (Test-Path $verJar) { $cpParts += $verJar }
$cp = ($cpParts | Select-Object -Unique) -join ';'

$placeholders = @{
    '${classpath}' = $cp
    '${classpath_separator}' = ';'
    '${library_directory}' = $libDir
    '${natives_directory}' = $natives
    '${launcher_name}' = 'PCL'
    '${launcher_version}' = '2'
    '${auth_player_name}' = 'Dev'
    '${version_name}' = $verName
    '${game_directory}' = $gameDir
    '${assets_root}' = $assets
    '${assets_index_name}' = $j.assetIndex.id
    '${auth_uuid}' = '00000000000000000000000000000001'
    '${auth_access_token}' = '0'
    '${clientid}' = '0'
    '${auth_xuid}' = '0'
    '${user_type}' = 'legacy'
    '${version_type}' = 'release'
    '${resolution_width}' = '1280'
    '${resolution_height}' = '720'
}
function Expand($s) {
    $out = $s
    foreach ($k in $placeholders.Keys) { $out = $out.Replace($k, $placeholders[$k]) }
    return $out
}

$argsList = New-Object System.Collections.Generic.List[string]
foreach ($a in $j.arguments.jvm) {
    if ($a -is [string]) { $argsList.Add((Expand $a)) }
    else {
        if (Test-Allow $a) { foreach ($v in $a.value) { $argsList.Add((Expand $v)) } }
    }
}
$argsList.Add('-Dfml.queryResult=confirm')
$argsList.Add($j.mainClass)
foreach ($a in $j.arguments.game) {
    if ($a -is [string]) { $argsList.Add((Expand $a)) }
    else {
        if (Test-Allow $a) { foreach ($v in $a.value) { $argsList.Add((Expand $v)) } }
    }
}

$java = 'C:\Users\1\Documents\Goety-Revelation\tools\jdk-21.0.13+9\bin\java.exe'
$final = New-Object System.Collections.Generic.List[string]
foreach ($a in $argsList) {
    if ($a -like '${quickPlay*') { continue }
    if ($a -like '--quickPlay*') { continue }
    if ($a -eq '--demo') { continue }
    $final.Add($a)
}
Write-Output ("args count: " + $final.Count)
$cmdLine = '"' + $java + '" ' + (($final | ForEach-Object { '"' + $_ + '"' }) -join ' ')
$r = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{ CommandLine = $cmdLine; CurrentDirectory = $gameDir }
Write-Output ("Win32_Process.Create returnValue=" + $r.ReturnValue + " pid=" + $r.ProcessId)



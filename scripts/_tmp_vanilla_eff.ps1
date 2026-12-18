Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Drawing
$jar = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\1.21.1-NeoForge_21.1.265.jar"
$z = [System.IO.Compression.ZipFile]::OpenRead($jar)
$out = "C:\Users\1\AppData\Local\Temp\vanilla_eff"
if (-not (Test-Path $out)) { New-Item -ItemType Directory $out -Force | Out-Null }
foreach ($n in @("assets/minecraft/textures/mob_effect/speed.png", "assets/minecraft/textures/mob_effect/strength.png")) {
    $e = $z.GetEntry($n)
    if ($e) {
        $p = Join-Path $out ((Split-Path $n -Leaf))
        $fs = [System.IO.File]::Create($p)
        $e.Open().CopyTo($fs)
        $fs.Close()
        $img = [System.Drawing.Image]::FromFile($p)
        Write-Output ("VANILLA {0} {1}x{2}" -f (Split-Path $n -Leaf), $img.Width, $img.Height)
        $img.Dispose()
    } else { Write-Output "absent: $n" }
}
$z.Dispose()

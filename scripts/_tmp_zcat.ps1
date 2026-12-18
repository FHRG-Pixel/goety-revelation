param([string]$Jar, [string]$Entry, [string]$Out)
try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $z = [System.IO.Compression.ZipFile]::OpenRead($Jar)
    $e = $z.Entries | Where-Object { $_.FullName -eq $Entry } | Select-Object -First 1
    if (-not $e) { Write-Output "NOT_FOUND"; $z.Dispose(); exit 2 }
    $s = $e.Open()
    $fs = [System.IO.File]::Create($Out)
    $s.CopyTo($fs)
    $fs.Close(); $s.Close(); $z.Dispose()
    Write-Output ("OK " + (Get-Item $Out).Length)
} catch {
    Write-Output ("ERR: " + $_.Exception.Message)
}

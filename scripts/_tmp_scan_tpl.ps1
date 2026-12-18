param([string]$Dir, [string]$Keywords = "chest|LootTable|chests/")
Add-Type -AssemblyName System.IO.Compression
Get-ChildItem $Dir -Filter *.nbt | ForEach-Object {
    $f = $_.FullName
    $b = [System.IO.File]::ReadAllBytes($f)
    $ms = New-Object System.IO.MemoryStream(,$b)
    $gs = New-Object System.IO.Compression.GZipStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
    $out = New-Object System.IO.MemoryStream
    try { $gs.CopyTo($out) } catch { }
    $gs.Dispose(); $ms.Dispose()
    $raw = $out.ToArray()
    $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($raw)
    $found = [regex]::Matches($txt, $Keywords)
    if ($found.Count -gt 0) {
        Write-Output ("FILE {0} size={1} matches={2}" -f $_.Name, $raw.Length, $found.Count)
        $seen = @{}
        foreach ($m in $found) {
            $s = [math]::Max(0, $m.Index - 45)
            $e = [math]::Min($txt.Length, $m.Index + 70)
            $ctx = $txt.Substring($s, $e - $s)
            $ctx = ($ctx -replace '[^\x20-\x7E]', '.')
            if (-not $seen.ContainsKey($ctx)) { $seen[$ctx] = 1; Write-Output ("   " + $ctx) }
        }
    }
}

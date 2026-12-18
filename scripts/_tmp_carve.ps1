$ins = "C:\Users\1\Documents\Goety-Revelation\_tools\interception\extracted\Interception\command line installer\install-interception.exe"
$out = "C:\Users\1\Documents\Goety-Revelation\_tools\interception\carved2"
New-Item -ItemType Directory -Path $out -Force | Out-Null
$b = [System.IO.File]::ReadAllBytes($ins)
$found = 0
$idx = 0
while ($idx -lt ($b.Length - 1)) {
    $idx = [Array]::IndexOf($b, [byte]0x4D, $idx)
    if ($idx -lt 0) { break }
    if ((($idx + 0x40) -lt $b.Length) -and ($b[$idx + 1] -eq 0x5A)) {
        $lf = [BitConverter]::ToInt32($b, $idx + 0x3C)
        if (($lf -gt 0) -and ($lf -lt 0x1000)) {
            $pe = $idx + $lf
            if ((($pe + 0x18) -lt $b.Length) -and ($b[$pe] -eq 0x50) -and ($b[$pe + 1] -eq 0x45) -and ($b[$pe + 2] -eq 0) -and ($b[$pe + 3] -eq 0)) {
                $nsec = [BitConverter]::ToUInt16($b, $pe + 6)
                $optSz = [BitConverter]::ToUInt16($b, $pe + 20)
                $opt = $pe + 24
                $magic = [BitConverter]::ToUInt16($b, $opt)
                $dirOff = if ($magic -eq 0x20B) { $opt + 112 } else { $opt + 96 }
                $end = 0
                for ($s = 0; $s -lt $nsec; $s++) {
                    $sh = $opt + $optSz + ($s * 40)
                    if (($sh + 40) -le $b.Length) {
                        $raw = [BitConverter]::ToUInt32($b, $sh + 20)
                        $rsz = [BitConverter]::ToUInt32($b, $sh + 16)
                        $e = [int64]$raw + [int64]$rsz
                        if ($e -gt $end) { $end = $e }
                    }
                }
                $certEnd = 0
                if (($dirOff + 40) -le $b.Length) {
                    $certVa = [BitConverter]::ToUInt32($b, $dirOff + 32)
                    $certSz = [BitConverter]::ToUInt32($b, $dirOff + 36)
                    if (($certSz -gt 0) -and (($certVa + $certSz) -le ($b.Length - $idx))) { $certEnd = [int64]$certVa + [int64]$certSz }
                }
                $total = [Math]::Max($end, $certEnd)
                if (($total -gt 512) -and ($total -le ($b.Length - $idx))) {
                    $found++
                    $dst = Join-Path $out ("pe_" + $found + ".bin")
                    [System.IO.File]::WriteAllBytes($dst, $b[$idx..([int]($idx + $total - 1))])
                    $vi = (Get-Item $dst).VersionInfo
                    Write-Output ("PE#{0} off=0x{1:X} size={2} magic=0x{3:X} certSz={4} orig='{5}' desc='{6}'" -f $found, $idx, $total, $magic, ($certEnd - [int64]$certVa), $vi.OriginalFilename, $vi.FileDescription)
                    $sg = Get-AuthenticodeSignature $dst
                    Write-Output ("   SigStatus=" + $sg.Status)
                    if ($sg.SignerCertificate) {
                        Write-Output ("   Signer=" + $sg.SignerCertificate.Subject)
                        Write-Output ("   NotAfter=" + $sg.SignerCertificate.NotAfter)
                    }
                    $idx = $idx + 2
                    continue
                }
            }
        }
    }
    $idx++
}
Write-Output ("TOTAL_PE=" + $found)

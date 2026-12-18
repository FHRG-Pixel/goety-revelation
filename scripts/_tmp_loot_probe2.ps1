$dir = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard'
$files = Get-ChildItem -Path $dir -Filter '*.nbt' | Sort-Object Name
$totalChest = 0
foreach ($f in $files) {
  $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
  $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
  $lt = [regex]::Matches($txt, 'goety_revelation:chests/[a-z0-9_/]+')
  $chestHits = ([regex]::Matches($txt, 'minecraft:chest')).Count
  $barrelHits = ([regex]::Matches($txt, 'minecraft:barrel')).Count
  $totalChest += $chestHits
  if ($lt.Count -gt 0 -or $chestHits -gt 0 -or $barrelHits -gt 0) {
    $ltv = ($lt | ForEach-Object { $_.Value } | Sort-Object -Unique) -join ','
    Write-Output ($f.Name + " chest=" + $chestHits + " barrel=" + $barrelHits + " loot=[" + $ltv + "]")
  }
}
Write-Output ("TOTAL_CHEST_BLOCKS=" + $totalChest)

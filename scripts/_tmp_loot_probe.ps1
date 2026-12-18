$base = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation'
$files = Get-ChildItem -Path (Join-Path $base 'structure') -Recurse -Filter 'frostyard*.nbt'
Write-Output ("templates: " + $files.Count)
$ids = @{}
foreach ($f in $files) {
  $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
  $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($bytes)
  $m = [regex]::Matches($txt, '[a-z0-9_]+:[a-z0-9_/\.\-]+')
  foreach ($x in $m) {
    $v = $x.Value
    if ($v -match 'chest|frostyard|loot') { $ids[$v] = 1 }
  }
  if ($txt -match 'LootTable') { Write-Output ("has-loottable: " + $f.Name) }
}
Write-Output "--- ids ---"
$ids.Keys | Sort-Object
Write-Output "--- loot table files ---"
Get-ChildItem -Path (Join-Path $base 'loot_table') -Recurse -Filter '*.json' -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName

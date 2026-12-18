$base = "d:\新建文件夹\tetra-port\tetra\src\main\java\se\mickelus\tetra\blocks"
$files = Get-ChildItem $base -Recurse -Filter *.java | Where-Object { (Get-Content $_.FullName -Raw -Encoding UTF8) -match 'appendHoverText' }
foreach ($f in $files) {
  $text = [System.IO.File]::ReadAllText($f.FullName, [System.Text.Encoding]::UTF8)
  $sig = [regex]::Matches($text, 'appendHoverText\s*\(([^)]*)\)')
  foreach ($m in $sig) {
    $params = $m.Groups[1].Value
    if ($params -match '@Nullable') {
      $new = $params -replace '@Nullable\s+(?:final\s+)?(?:BlockGetter|Level)\s+', 'Item.TooltipContext '
      if ($new -ne $params) {
        $text = $text.Replace($m.Groups[0].Value, ('appendHoverText(' + $new + ')'))
        Write-Output ("patched " + $f.Name)
      }
    }
  }
  if ($text -notmatch 'import net\.minecraft\.world\.item\.Item;') {
    $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`nimport net.minecraft.world.item.Item;`r`n"
  }
  [System.IO.File]::WriteAllText($f.FullName, $text, (New-Object System.Text.UTF8Encoding($false)))
}
Write-Output "done"

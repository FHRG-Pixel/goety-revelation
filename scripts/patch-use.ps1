$base = "d:\新建文件夹\tetra-port\tetra\src\main\java\se\mickelus\tetra\blocks"
$files = Get-ChildItem $base -Recurse -Filter *.java
foreach ($f in $files) {
  $text = [System.IO.File]::ReadAllText($f.FullName, [System.Text.Encoding]::UTF8)
  $m = [regex]::Match($text, 'public\s+InteractionResult\s+use\(([^)]*)\)\s*\{')
  if (-not $m.Success) { continue }
  $params = $m.Groups[1].Value
  $names = @()
  foreach ($p in $params -split ',') {
    $t = $p.Trim() -replace '^final\s+', ''
    $parts = $t -split '\s+'
    $names += $parts[$parts.Count - 1]
  }
  $call = 'use(' + ($names -join ', ') + ')'
  $replacement = "public ItemInteractionResult useItemOn(ItemStack itemStack, " + $params.Trim() + ") {`r`n        return TetraBlock.toItemInteraction(" + $call + ");`r`n    }`r`n`r`n    private InteractionResult use(" + $params.Trim() + ") {"
  $text = $text.Substring(0, $m.Index) + $replacement + $text.Substring($m.Index + $m.Length)
  if ($text -notmatch 'import net\.minecraft\.world\.ItemInteractionResult;') {
    $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`nimport net.minecraft.world.ItemInteractionResult;`r`n"
  }
  if ($text -notmatch 'import se\.mickelus\.tetra\.blocks\.TetraBlock;' -and $text -notmatch '(?m)^package se\.mickelus\.tetra\.blocks;') {
    $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`nimport se.mickelus.tetra.blocks.TetraBlock;`r`n"
  }
  if ($text -notmatch 'import net\.minecraft\.world\.item\.ItemStack;') {
    $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`nimport net.minecraft.world.item.ItemStack;`r`n"
  }
  [System.IO.File]::WriteAllText($f.FullName, $text, (New-Object System.Text.UTF8Encoding($false)))
  Write-Output ("patched " + $f.Name)
}
Write-Output "done"

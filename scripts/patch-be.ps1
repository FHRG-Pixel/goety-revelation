$base = "d:\新建文件夹\tetra-port\tetra\src\main\java\se\mickelus\tetra\blocks"
$files = @(
  "forged\chthonic\ChthonicExtractorTile.java",
  "forged\chthonic\FracturedBedrockTile.java",
  "forged\extractor\CoreExtractorBaseBlockEntity.java",
  "forged\hammer\HammerBaseBlockEntity.java",
  "forged\hammer\HammerHeadBlockEntity.java",
  "forged\transfer\TransferUnitBlockEntity.java",
  "holo\HolosphereBlock.java",
  "holo\HolosphereBlockEntity.java",
  "scroll\ScrollTile.java"
)
foreach ($rel in $files) {
  $p = Join-Path $base $rel
  $text = [System.IO.File]::ReadAllText($p, [System.Text.Encoding]::UTF8)
  $orig = $text
  $text = $text -replace 'public void load\(CompoundTag (\w+)\) \{', 'protected void loadAdditional(CompoundTag $1, HolderLookup.Provider registries) {'
  $text = $text -replace 'super\.load\((\w+)\);', 'super.loadAdditional($1, registries);'
  $text = $text -replace 'public void saveAdditional\(CompoundTag (\w+)\) \{', 'protected void saveAdditional(CompoundTag $1, HolderLookup.Provider registries) {'
  $text = $text -replace 'super\.saveAdditional\((\w+)\);', 'super.saveAdditional($1, registries);'
  $text = $text -replace 'public CompoundTag getUpdateTag\(\) \{', 'public CompoundTag getUpdateTag(HolderLookup.Provider registries) {'
  $text = $text -replace 'saveWithoutMetadata\(\)', 'saveWithoutMetadata(registries)'
  $text = $text -replace 'public void onDataPacket\(Connection (\w+), ClientboundBlockEntityDataPacket (\w+)\) \{', 'public void onDataPacket(Connection $1, ClientboundBlockEntityDataPacket $2, HolderLookup.Provider registries) {'
  $text = $text -replace '(?:this\.)?load\(ItemData\.getTag\((\w+)\)\);', 'loadAdditional($1.getTag(), registries);'
  if ($text -ne $orig) {
    if ($text -notmatch 'import net\.minecraft\.core\.HolderLookup;') {
      $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`nimport net.minecraft.core.HolderLookup;`r`n"
    }
    [System.IO.File]::WriteAllText($p, $text, (New-Object System.Text.UTF8Encoding($false)))
    Write-Output "patched $rel"
  } else {
    Write-Output "unchanged $rel"
  }
}

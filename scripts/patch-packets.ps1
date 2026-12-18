$base = "d:\新建文件夹\tetra-port\tetra\src\main\java\se\mickelus\tetra\blocks"
$map = @{
  "workbench\WorkbenchPacketCraft.java" = "workbench_craft"
  "workbench\WorkbenchPacketTweak.java" = "workbench_tweak"
  "workbench\WorkbenchPacketUpdate.java" = "workbench_update"
  "workbench\action\WorkbenchActionPacket.java" = "workbench_action"
  "forged\container\ChangeCompartmentPacket.java" = "change_compartment"
  "forged\extractor\CoreExtractorPistonUpdatePacket.java" = "core_extractor_piston_update"
  "multischematic\MultiblockSchematicScrollPacket.java" = "multischematic_scroll"
}
foreach ($rel in $map.Keys) {
  $p = Join-Path $base $rel
  $text = [System.IO.File]::ReadAllText($p, [System.Text.Encoding]::UTF8)
  $m = [regex]::Match($text, '(?m)^(public class (\w+)[^{]*\{[ \t]*\r?\n)')
  if (-not $m.Success) { Write-Output ("NOMATCH " + $rel); continue }
  $cls = $m.Groups[2].Value
  $ins = "`r`n    public static final CustomPacketPayload.Type<" + $cls + "> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(TetraMod.MOD_ID, `"" + $map[$rel] + "`"));`r`n`r`n    @Override`r`n    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {`r`n        return TYPE;`r`n    }`r`n"
  $text = $text.Substring(0, $m.Groups[1].Index + $m.Groups[1].Length) + $ins + $text.Substring($m.Groups[1].Index + $m.Groups[1].Length)
  foreach ($imp in @("import net.minecraft.network.protocol.common.custom.CustomPacketPayload;", "import net.minecraft.resources.ResourceLocation;", "import se.mickelus.tetra.TetraMod;")) {
    if ($text -notmatch [regex]::Escape($imp)) {
      $text = $text -replace '(?m)^(package [^\r\n]+[\r\n]+)', "`$1`r`n$imp`r`n"
    }
  }
  [System.IO.File]::WriteAllText($p, $text, (New-Object System.Text.UTF8Encoding($false)))
  Write-Output ("patched " + $cls)
}

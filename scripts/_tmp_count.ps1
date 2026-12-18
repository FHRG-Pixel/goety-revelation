param([int]$Pid_)
$sb = New-Object System.Text.StringBuilder
[void]$sb.Append("focus")
foreach ($x in 424,425,426,427,428,429) {
  foreach ($z in 348,349,350,351,352,353,354) {
    [void]$sb.Append("|pcmd:/execute if block $x 80 $z minecraft:rail run scoreboard players add RailCnt railcnt 1")
  }
}
foreach ($x in 431,432,433,434,435) {
  foreach ($y in 80,81,82) {
    [void]$sb.Append("|pcmd:/execute if block $x $y 358 minecraft:ladder run scoreboard players add LadCnt railcnt 1")
  }
}
[void]$sb.Append("|pcmd:/execute if block 433 80 357 minecraft:carved_pumpkin run scoreboard players add PmpCnt railcnt 1")
[void]$sb.Append("|pcmd:/scoreboard players get RailCnt railcnt|pcmd:/scoreboard players get LadCnt railcnt|pcmd:/scoreboard players get PmpCnt railcnt|shot:203_counts.png")
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -Steps $sb.ToString() -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3"

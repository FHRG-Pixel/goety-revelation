param([int]$Pid_)
$sb = New-Object System.Text.StringBuilder
[void]$sb.Append("focus|pcmd:/scoreboard players set LadCnt railcnt 0|pcmd:/scoreboard players set PmpCnt railcnt 0")
foreach ($z in 357,358,359,360) {
  foreach ($x in 425,426,427,428,429,430,431,432,433,434,435) {
    foreach ($y in 80,81,82) {
      [void]$sb.Append("|pcmd:/execute if block $x $y $z minecraft:ladder run scoreboard players add LadCnt railcnt 1")
    }
  }
}
foreach ($x in 425,426,427,428,429,430,431,432,433,434,435) {
  foreach ($z in 356,357,358,359) {
    foreach ($y in 79,80,81) {
      [void]$sb.Append("|pcmd:/execute if block $x $y $z minecraft:carved_pumpkin run scoreboard players add PmpCnt railcnt 1")
    }
  }
}
[void]$sb.Append("|pcmd:/scoreboard players get LadCnt railcnt|pcmd:/scoreboard players get PmpCnt railcnt|shot:205_lad_pmp.png")
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -Steps $sb.ToString() -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3"

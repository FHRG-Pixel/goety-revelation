param([int]$Pid_)
$sb = New-Object System.Text.StringBuilder
[void]$sb.Append("focus|pcmd:/scoreboard players set LadCnt railcnt 0|pcmd:/scoreboard players set RailCnt railcnt 0|pcmd:/scoreboard players set PmpCnt railcnt 0")
foreach ($x in 428,429,430,431,432) {
  foreach ($y in 80,81,82) {
    [void]$sb.Append("|pcmd:/execute if block $x $y 359 minecraft:ladder run scoreboard players add LadCnt railcnt 1")
  }
}
foreach ($x in 424,425,426,427,428) {
  foreach ($z in 356,357,358) {
    [void]$sb.Append("|pcmd:/execute if block $x 80 $z minecraft:rail run scoreboard players add RailCnt railcnt 1")
  }
}
[void]$sb.Append("|pcmd:/execute if block 432 80 352 minecraft:carved_pumpkin run scoreboard players add PmpCnt railcnt 1")
[void]$sb.Append("|pcmd:/scoreboard players get LadCnt railcnt|pcmd:/scoreboard players get RailCnt railcnt|pcmd:/scoreboard players get PmpCnt railcnt|shot:209_recount.png")
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -Steps $sb.ToString() -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3"

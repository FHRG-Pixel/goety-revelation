param([int]$Pid_)
$sb = New-Object System.Text.StringBuilder
[void]$sb.Append("focus|pkey:37|sleep:400")
foreach ($z in 350,351,352,353) {
  foreach ($x in 426,427,428,429) {
    $sx = "{0}.5" -f $x
    $sz = "{0}.5" -f ($z + 1)
    [void]$sb.Append("|pcmd:/tp @s $sx 80.0 $sz 180 55|sleep:220|rmsg:427:240|sleep:260")
  }
}
[void]$sb.Append("|pcmd:/tp @s 430.5 80.0 356.5 180 12|sleep:500|shot:200_rails_done.png")
$steps = $sb.ToString()
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -Steps $steps -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261114\batch3\c3"

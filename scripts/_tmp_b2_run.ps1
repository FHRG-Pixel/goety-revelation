param([int]$Pid_, [string]$File, [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\ingame_20261110_b2")
$steps = ((Get-Content $File -Raw) -replace "`r?`n", "").Trim()
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -Steps $steps -OutDir $OutDir

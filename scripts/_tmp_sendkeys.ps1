param([string]$Keys = "{ENTER}")
$w = New-Object -ComObject WScript.Shell
$w.SendKeys($Keys)
Start-Sleep -Milliseconds 300
Write-Output ("sendkeys: " + $Keys)

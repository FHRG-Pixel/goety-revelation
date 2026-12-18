$f = "C:\Users\1\Documents\Goety-Revelation\blocks-err.txt"
$lines = Get-Content $f -Encoding UTF8
$report = @()
for ($i = 0; $i -lt $lines.Count; $i++) {
  if ($lines[$i] -match '^(.+?\.java):(\d+): error: method does not override or implement a method from a supertype') {
    $file = $Matches[1]; $ln = [int]$Matches[2]
    $src = Get-Content $file
    $report += ("=== " + (Split-Path $file -Leaf) + ":" + $ln)
    for ($j = $ln; $j -lt [Math]::Min($ln + 3, $src.Count); $j++) { $report += ("    " + $src[$j].Trim()) }
  }
}
$report | Set-Content "C:\Users\1\Documents\Goety-Revelation\override-report.txt" -Encoding utf8
$report.Count

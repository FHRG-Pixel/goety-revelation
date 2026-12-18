$jdk = "C:\Users\1\Documents\Goety-Revelation\tools\jdk-21.0.13+9\bin"
$proj = "d:\新建文件夹\tetra-port\tetra"
$jars = @()
$jars += (Get-ChildItem "$env:USERPROFILE\.gradle\caches\modules-2\files-2.1" -Recurse -Filter *.jar | Where-Object { $_.Name -notmatch 'sources|javadoc' } | ForEach-Object { $_.FullName })
$jars += "C:\Users\1\Documents\Goety-Revelation\jars\neoforge.jar"
$jars += "d:\新建文件夹\tetra-port\maven\se\mickelus\mutil\mutil\1.21.1-7.0.0-pre.0\mutil-1.21.1-7.0.0-pre.0.jar"
$curios = "C:/Users/1/Desktop/.minecraft/versions/1.21.1-NeoForge-1.0/mods/curios-neoforge-9.5.1+1.21.1.jar"
if (Test-Path $curios) { $jars += $curios }
$env:CLASSPATH = ($jars -join ';')
$out = "C:\Users\1\Documents\Goety-Revelation\out"
New-Item -ItemType Directory -Force -Path $out | Out-Null
$files = Get-ChildItem "$proj\src\main\java\se\mickelus\tetra\blocks" -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
$argfile = "C:\Users\1\Documents\Goety-Revelation\blocks-args.txt"
$outf = $out.Replace('\','/')
$srcf = "$proj\src\main\java".Replace('\','/')
$args = @("-Xmaxerrs", "5000", "-nowarn", "-proc:none", "-encoding", "UTF-8", "-d", "`"$outf`"", "-sourcepath", "`"$srcf`"") + $files
[System.IO.File]::WriteAllText($argfile, ($args -join "`r`n"), (New-Object System.Text.UTF8Encoding($false)))
$raw = "C:\Users\1\Documents\Goety-Revelation\blocks-raw.txt"
cmd /c "`"$jdk\javac.exe`" `"-J-Duser.language=en`" `"-J-Duser.country=US`" `"@$argfile`" > `"$raw`" 2>&1"
Write-Output "EXIT=$LASTEXITCODE"
$text = [System.IO.File]::ReadAllText($raw, [System.Text.Encoding]::GetEncoding(936))
[System.IO.File]::WriteAllText("C:\Users\1\Documents\Goety-Revelation\blocks-err.txt", $text, (New-Object System.Text.UTF8Encoding($false)))
Write-Output "DONE"

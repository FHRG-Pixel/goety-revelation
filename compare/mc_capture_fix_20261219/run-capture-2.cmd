@echo off
setlocal enableextensions
rem ============================================================
rem  Goety: Revelation - SECOND test instance capture (double-click)
rem  Instance is started by "Æô¶¯ ²âÊÔ.bat" (PCL2 export, this folder).
rem  All output goes to run-capture-2.log.
rem
rem  Values below were read from that bat on 2026-12-19:
rem    line 5   cd /D "C:\Users\1\Desktop\.minecraft\versions\²âÊÔ\"
rem    line 8   --gameDir C:\Users\1\Desktop\.minecraft\versions\²âÊÔ
rem             -Djava.library.path=C:\Users\1\Desktop\.minecraft\versions\²âÊÔ\²âÊÔ-natives
rem             -Djna.tmpdir=  -Dorg.lwjgl.system.SharedLibraryExtractPath=
rem             -Dio.netty.native.workdir=   (all four point to the same folder)
rem             --username wrqe  --version ²âÊÔ  --width 854 --height 480
rem             --fml.neoForgeVersion 21.1.268
rem
rem  NOTE 1 - window title: that bat does not set a title for the game
rem  window; "title Æô¶¯ - ²âÊÔ" (line 3) is only the cmd console title
rem  and must NOT be used here (the console belongs to cmd/conhost, not
rem  to the java window that shows the game). Both clients therefore
rem  show "Minecraft 1.21.1", so TITLE2 stays Minecraft; the window is
rem  now picked by -GameDirMatch (the java command line must contain
rem  GAMEDIR2), so this entry point and run-capture.cmd can record the
rem  two clients AT THE SAME TIME without grabbing each other's window.
rem  Do NOT add -GameDirMatch yourself in the arguments - PowerShell
rem  rejects a duplicated switch.
rem  NOTE 2 - this instance runs NeoForge 21.1.268, the project target is
rem  21.1.265; keep that in mind when comparing behaviour.
rem  NOTE 3 - this file is stored as ANSI/GBK on purpose, because the
rem  gameDir contains Chinese characters and cmd parses .bat in the
rem  machine's ANSI code page. Re-save as UTF-8 only if your Windows uses
rem  the "Beta: UTF-8" option.
rem ============================================================
set "GAMEDIR2=C:\Users\1\Desktop\.minecraft\versions\²âÊÔ"
set "TITLE2=Minecraft"
rem ---- fixed defaults for this entry point (edit if you like) ----
set "INTERVAL2=5"
set "DURATION2=30"
rem ============================================================
set "SCRIPT_DIR=%~dp0"
set "PS1=%SCRIPT_DIR%mc-capture.ps1"
set "RUNLOG=%SCRIPT_DIR%run-capture-2.log"
set "PSEXE=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if exist "%PSEXE%" goto :ps_found
set "PSEXE=powershell.exe"
:ps_found
set "ARGS=%*"
pushd "%~dp0"

if exist "%GAMEDIR2%\" goto :gamedir_ok
echo [WARN] GAMEDIR2 not found: "%GAMEDIR2%"
echo        - if the path above looks garbled, this file's ANSI encoding does
echo          not match this machine; re-save it as ANSI, or pass -GameDir
echo          on the command line instead.
echo        - capture still works; only the latest.log/debug.log copy at the
echo          end of the session will be skipped.
echo.
:gamedir_ok

call :run_main > "%RUNLOG%" 2>&1
set "RC=%ERRORLEVEL%"
echo.
echo ============================================================
type "%RUNLOG%"
echo ============================================================
echo.
echo Exit code : %RC%
echo GameDir   : %GAMEDIR2%
echo TitleMatch: %TITLE2%
echo Captures  : "%SCRIPT_DIR%captures"
echo Script log: "%RUNLOG%"
echo.
pause
exit /b %RC%

:run_main
echo [%DATE% %TIME%] run-capture-2.cmd start
echo SCRIPT_DIR=%SCRIPT_DIR%
echo PS1=%PS1%
echo GAMEDIR2=%GAMEDIR2%
echo TITLE2=%TITLE2%
echo INTERVAL2=%INTERVAL2%  DURATION2=%DURATION2%
echo PSEXE=%PSEXE%
echo ARGS=%ARGS%
echo.
if not exist "%PS1%" goto :err_no_ps1
if not defined ARGS goto :run_default
echo Command line arguments found - the built-in defaults are NOT passed.
echo PowerShell: "%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" %ARGS% -GameDirMatch
echo.
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" %ARGS% -GameDirMatch
set "RCPS=%ERRORLEVEL%"
echo.
echo powershell exit code: %RCPS%
exit /b %RCPS%

:run_default
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" -GameDir "%GAMEDIR2%" -TitleMatch "%TITLE2%" -GameDirMatch -IntervalSec %INTERVAL2% -DurationMin %DURATION2%
set "RCPS=%ERRORLEVEL%"
echo.
echo powershell exit code: %RCPS%
exit /b %RCPS%

:err_no_ps1
echo [ERROR] mc-capture.ps1 not found:
echo         "%PS1%"
echo Keep run-capture-2.cmd and mc-capture.ps1 in the same folder.
exit /b 2

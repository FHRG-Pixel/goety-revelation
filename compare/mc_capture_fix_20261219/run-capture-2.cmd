@echo off
setlocal enableextensions
rem ============================================================
rem  Goety: Revelation - SECOND test instance capture (double-click)
rem  The instance is started by the second launcher bat in this
rem  folder (the Chinese-named one, "start + test"; see README.md
rem  section "Usage 4"). All output goes to run-capture-2.log.
rem
rem  #####  FILL IN THE TWO PLACEHOLDERS BELOW FIRST  #####
rem
rem  1) GAMEDIR2 = the path that follows  --gameDir  inside that
rem     launcher bat. The same folder is used for
rem     -Djava.library.path / natives, so copy it verbatim.
rem     How to read it: open the bat with Notepad, or run
rem         findstr /i "gameDir" *.bat
rem     and look for the line of the SECOND launcher.
rem
rem  2) TITLE2   = a piece of that instance's window title that is
rem     UNIQUE to it, so the script follows the right client.
rem     Both NeoForge clients normally show "Minecraft 1.21.1".
rem     If the two titles are identical, you cannot capture both
rem     at once - put TITLE2=Minecraft, keep only the test
rem     instance open, and run this entry point on its own.
rem
rem  Nothing else has to be edited. Arguments typed on the command
rem  line win over the values below, e.g.
rem      run-capture-2.cmd -SelfTest
rem      run-capture-2.cmd -GameDir "D:\mc\second" -DurationMin 5
rem ############################################################
set "GAMEDIR2=__FILL_ME_GAMEDIR_FROM_SECOND_LAUNCHER_BAT__"
set "TITLE2=__FILL_ME_TITLE_FROM_SECOND_LAUNCHER_BAT__"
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

if "%GAMEDIR2%"=="__FILL_ME_GAMEDIR_FROM_SECOND_LAUNCHER_BAT__" goto :err_placeholder
if "%TITLE2%"=="__FILL_ME_TITLE_FROM_SECOND_LAUNCHER_BAT__" goto :err_placeholder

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
echo PowerShell: "%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" %ARGS%
echo.
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" %ARGS%
set "RCPS=%ERRORLEVEL%"
echo.
echo powershell exit code: %RCPS%
exit /b %RCPS%

:run_default
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" -GameDir "%GAMEDIR2%" -TitleMatch "%TITLE2%" -IntervalSec %INTERVAL2% -DurationMin %DURATION2%
set "RCPS=%ERRORLEVEL%"
echo.
echo powershell exit code: %RCPS%
exit /b %RCPS%

:err_no_ps1
echo [ERROR] mc-capture.ps1 not found:
echo         "%PS1%"
echo Keep run-capture-2.cmd and mc-capture.ps1 in the same folder.
exit /b 2

:err_placeholder
echo.
echo [ERROR] run-capture-2.cmd is NOT configured yet.
echo.
echo Edit this file and fill in the two placeholder lines near the top:
echo   set "GAMEDIR2=..."   ^<- value after --gameDir in the second launcher bat
echo   set "TITLE2=..."     ^<- text unique to that instance's window title
echo.
echo Run "run-capture-2.cmd -SelfTest" afterwards to verify the window
echo is found before recording. Details: README.md, "Usage 4".
echo.
pause
exit /b 5

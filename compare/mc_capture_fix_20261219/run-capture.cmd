@echo off
setlocal enableextensions
rem ============================================================
rem  Goety: Revelation - Minecraft client capture (double-click)
rem  Default: GameDir 1.21.1-NeoForge_21.1.265 / 5s / 30 min
rem  All output is written to run.log next to this file.
rem
rem  v1.0.2 (2026-12-19)
rem    FIXED: command line arguments were silently dropped
rem    (call :run_main never received them, so the "if %~1=="" check
rem    was always true and every run fell back to the defaults).
rem    Now every argument given on the command line is forwarded to
rem    mc-capture.ps1 exactly as typed. Quote anything with spaces:
rem      run-capture.cmd -GameDir "D:\mc\my instance" -DurationMin 5
rem      run-capture.cmd -SelfTest
rem  v1.0.3 (2026-12-19)
rem    Always pass -GameDirMatch, so the script locks onto the client
rem    whose java/javaw command line contains this GAMEDIR. Two clients
rem    can then be recorded at the same time without grabbing the
rem    wrong window. Do NOT add -GameDirMatch yourself in the
rem    arguments (PowerShell rejects a duplicated switch).
rem ============================================================
set "SCRIPT_DIR=%~dp0"
set "PS1=%SCRIPT_DIR%mc-capture.ps1"
set "GAMEDIR=C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265"
set "RUNLOG=%SCRIPT_DIR%run.log"
set "PSEXE=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if exist "%PSEXE%" goto :ps_found
set "PSEXE=powershell.exe"
:ps_found
rem %* keeps the quotes exactly as typed, so "paths with spaces" survive
rem the round trip through this file. Empty when double-clicked.
set "ARGS=%*"
pushd "%~dp0"
call :run_main > "%RUNLOG%" 2>&1
set "RC=%ERRORLEVEL%"
echo.
echo ============================================================
type "%RUNLOG%"
echo ============================================================
echo.
echo Exit code : %RC%
echo Captures  : "%SCRIPT_DIR%captures"
echo Script log: "%RUNLOG%"
echo.
pause
exit /b %RC%

:run_main
echo [%DATE% %TIME%] run-capture.cmd start
echo SCRIPT_DIR=%SCRIPT_DIR%
echo PS1=%PS1%
echo GAMEDIR=%GAMEDIR%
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
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%PS1%" -GameDir "%GAMEDIR%" -GameDirMatch -IntervalSec 5 -DurationMin 30
set "RCPS=%ERRORLEVEL%"
echo.
echo powershell exit code: %RCPS%
exit /b %RCPS%

:err_no_ps1
echo [ERROR] mc-capture.ps1 not found:
echo         "%PS1%"
echo Extract the whole zip first, then keep run-capture.cmd and mc-capture.ps1 in one folder.
exit /b 2

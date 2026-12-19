@echo off
setlocal enableextensions
rem ============================================================
rem  Diagnose: environment + parse check for mc-capture.ps1
rem  All output is written to diagnose.log next to this file.
rem  Run this when run-capture.cmd closes immediately.
rem ============================================================
set "SCRIPT_DIR=%~dp0"
set "DIAGPS1=%SCRIPT_DIR%diagnose.ps1"
set "DIAGLOG=%SCRIPT_DIR%diagnose.log"
set "PSEXE=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if exist "%PSEXE%" goto :ps_found
set "PSEXE=powershell.exe"
:ps_found
pushd "%~dp0"
call :run_main > "%DIAGLOG%" 2>&1
set "RC=%ERRORLEVEL%"
echo.
echo ============================================================
type "%DIAGLOG%"
echo ============================================================
echo.
echo diagnose.log: "%DIAGLOG%"
echo Exit code   : %RC%
echo.
pause
exit /b %RC%

:run_main
echo === diagnose ===
echo DATE=%DATE% TIME=%TIME%
echo SCRIPT_DIR=%SCRIPT_DIR%
echo CD=%CD%
echo PSEXE=%PSEXE%
echo.
echo --- powershell version ---
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -Command "$PSVersionTable | Out-String"
echo --- execution policy list ---
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -Command "Get-ExecutionPolicy -List | Format-Table -AutoSize | Out-String"
echo --- files in script folder ---
dir /b "%SCRIPT_DIR%"
echo.
if not exist "%DIAGPS1%" goto :err_no_diagps1
"%PSEXE%" -NoProfile -ExecutionPolicy Bypass -File "%DIAGPS1%"
exit /b %ERRORLEVEL%

:err_no_diagps1
echo [ERROR] diagnose.ps1 not found:
echo         "%DIAGPS1%"
echo Extract the whole zip first, then keep diagnose.cmd and diagnose.ps1 in one folder.
exit /b 3

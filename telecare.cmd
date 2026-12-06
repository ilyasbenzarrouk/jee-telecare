@echo off
setlocal
set "ACTION=%~1"
set "STAGE=%~2"
if "%ACTION%"=="" set "ACTION=diagnostic"
if "%STAGE%"=="" set "STAGE=6"
if not exist "%~dp0jalon_%STAGE%\telecare.cmd" (
  echo Jalon inconnu. Choisir un nombre de 1 a 6.
  exit /b 2
)
call "%~dp0jalon_%STAGE%\telecare.cmd" "%ACTION%" "%~3"
exit /b %ERRORLEVEL%

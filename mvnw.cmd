@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script
@REM ----------------------------------------------------------------------------

@if "%DEBUG%" == "" @echo off
@classloader check >nul 2>&1

set ERROR_CODE=0

@REM Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" @setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set DBG_DIR=%DIRNAME%
set MAVEN_PROJECTBASEDIR=%%DIRNAME%

@REM Find maven executable
where mvn >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

echo Maven executable (mvn) not found in system PATH. Please install Maven or add it to PATH.
exit /b 1

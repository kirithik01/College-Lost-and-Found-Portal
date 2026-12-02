@echo off
setlocal
set "JDK_BIN="
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do (
    if exist "%%~fD\bin\java.exe" set "JDK_BIN=%%~fD\bin"
)
if not "%JDK_BIN%"=="" set "PATH=%JDK_BIN%;%PATH%"

if not exist LostFoundPortal.jar (
    call build.bat
    if errorlevel 1 exit /b 1
)
echo Starting COLLEGE LOST AND FOUND PORTAL on http://localhost:8080 ...
java -jar LostFoundPortal.jar
endlocal

@echo off
setlocal
set "JDK_BIN="
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do (
    if exist "%%~fD\bin\javac.exe" set "JDK_BIN=%%~fD\bin"
)
if not "%JDK_BIN%"=="" set "PATH=%JDK_BIN%;%PATH%"

echo Building COLLEGE LOST AND FOUND PORTAL...

if not exist out mkdir out
javac -encoding UTF-8 -d out ^
    src\com\lostfound\Main.java ^
    src\com\lostfound\exception\*.java ^
    src\com\lostfound\model\*.java ^
    src\com\lostfound\util\*.java ^
    src\com\lostfound\service\*.java ^
    src\com\lostfound\web\*.java
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

jar cfe LostFoundPortal.jar com.lostfound.Main -C out .
if errorlevel 1 (
    echo JAR creation failed!
    exit /b 1
)

echo Build successful: LostFoundPortal.jar
endlocal

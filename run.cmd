@echo off
rem AICLOPS launcher for Windows.
rem   run.cmd                      -> menu with ready-made tests
rem   run.cmd <log-file> [options] -> analyse a file directly (same options as the JAR)
setlocal EnableExtensions
cd /d "%~dp0"

rem Use the project's JDK 21 / Maven on E:\tools if they exist (our Windows setup); otherwise use PATH.
if exist "E:\tools\jdk-21\bin\java.exe" set "JAVA_HOME=E:\tools\jdk-21"
if exist "E:\tools\jdk-21\bin\java.exe" set "PATH=E:\tools\jdk-21\bin;E:\tools\apache-maven-3.9.16\bin;%PATH%"

if not exist "target\aiclops.jar" (
    echo Building AICLOPS for the first time...
    call mvn -q -B package
    if errorlevel 1 ( echo Build failed. & exit /b 1 )
)

if not "%~1"=="" (
    java -jar target\aiclops.jar %*
    exit /b %errorlevel%
)

:menu
echo.
echo ==============================================
echo  AICLOPS - choose a test
echo ==============================================
echo  1  Java application log   (samples\app-errors.log)
echo  2  Server log             (samples\server-issues.log)
echo  3  Healthy log            (samples\clean.log)
echo  4  Paste your own log text
echo  5  Analyse another log file
echo  6  Run the unit tests
echo  7  Rebuild the application
echo  Q  Quit
echo.
choice /c 1234567Q /n /m "Your choice: "
set "pick=%errorlevel%"
if "%pick%"=="1" java -jar target\aiclops.jar samples\app-errors.log --max-lines 2
if "%pick%"=="2" java -jar target\aiclops.jar samples\server-issues.log --max-lines 2
if "%pick%"=="3" java -jar target\aiclops.jar samples\clean.log
if "%pick%"=="4" java -jar target\aiclops.jar --paste
if "%pick%"=="5" (
    set /p "logfile=Path of the log file: "
    call java -jar target\aiclops.jar "%%logfile%%"
)
if "%pick%"=="6" call mvn -B test
if "%pick%"=="7" call mvn -q -B clean package
if "%pick%"=="8" exit /b 0
echo.
pause
goto menu

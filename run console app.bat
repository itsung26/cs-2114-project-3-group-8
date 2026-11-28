@echo off
setlocal

cd /d "%~dp0"

set "OUT=%~dp0bin"
set "SRC=%~dp0src"

if not exist "%OUT%" mkdir "%OUT%"

rem javac does not expand "*.java" on a full path; list app sources explicitly
rem (omit *Test.java so JUnit is not required to run the app).
set "SOURCES=%TEMP%\cs2114-console-sources.txt"
(
    echo %SRC%\Main.java
    echo %SRC%\Controller.java
    echo %SRC%\View.java
    echo %SRC%\Restaurant.java
    echo %SRC%\Party.java
    echo %SRC%\Table.java
    echo %SRC%\WaitlistQueue.java
) > "%SOURCES%"

echo Compiling console app...
javac -d "%OUT%" @"%SOURCES%"
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo Starting console app...
java -cp "%OUT%" Main
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo Program exited with code %EXIT_CODE%.
    pause
    exit /b %EXIT_CODE%
)

endlocal

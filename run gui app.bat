@echo off
setlocal

cd /d "%~dp0"

set "OUT=%~dp0bin"
set "SRC=%~dp0src"
set "JAVAFX=%~dp0lib\javafx-sdk-25.0.5\lib"
set "PATH=%~dp0lib\javafx-sdk-25.0.5\bin;%PATH%"

if not exist "%OUT%" mkdir "%OUT%"

rem javac does not expand "*.java" on a full path; list app sources explicitly
rem (omit *Test.java so JUnit is not required to run the app).
set "SOURCES=%TEMP%\cs2114-gui-sources.txt"
(
    echo %SRC%\GuiMain.java
    echo %SRC%\GuiController.java
    echo %SRC%\GuiView.java
    echo %SRC%\Restaurant.java
    echo %SRC%\RestaurantParser.java
    echo %SRC%\Party.java
    echo %SRC%\Table.java
    echo %SRC%\WaitlistQueue.java
) > "%SOURCES%"

echo Compiling gui app...
javac --module-path "%JAVAFX%" --add-modules javafx.controls,javafx.fxml -d "%OUT%" @"%SOURCES%"
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo Starting gui app...
java --module-path "%JAVAFX%" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp "%OUT%" GuiMain
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo Program exited with code %EXIT_CODE%.
    pause
    exit /b %EXIT_CODE%
)

endlocal

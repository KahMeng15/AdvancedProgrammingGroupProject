@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not exist "bin" mkdir "bin"

set "SOURCES=%TEMP%\smart-library-sources-%RANDOM%.txt"
for /r "src" %%F in (*.java) do (
    set "SOURCE=%%F"
    set "SOURCE=!SOURCE:\=/!"
    echo "!SOURCE!">>"%SOURCES%"
)

echo Compiling Smart Library...
javac --module-path "lib" --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -d "bin" @"%SOURCES%"
set "COMPILE_RESULT=%ERRORLEVEL%"
del "%SOURCES%" 2>nul
if not "%COMPILE_RESULT%"=="0" (
    echo Compilation failed.
    pause
    exit /b %COMPILE_RESULT%
)

xcopy "resources\*" "bin\" /E /I /Y >nul
if errorlevel 1 (
    echo Could not copy resources.
    pause
    exit /b 1
)

echo Starting Smart Library...
java --module-path "lib" --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -cp "bin;lib/*" com.smartlibrary.App
if errorlevel 1 pause

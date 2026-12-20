@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

rem =====================================================================
rem Dependency management: verify lib\ contains every jar the app needs,
rem downloading any that are missing from Maven Central.
rem =====================================================================
set "MVN=https://repo1.maven.org/maven2"
set "JFX_VERSION=25.0.1"

rem Windows jars have no arch classifier
set "MISSING_COUNT=0"

call :check "org/openjfx/javafx-base/%JFX_VERSION%/javafx-base-%JFX_VERSION%-win.jar"
call :check "org/openjfx/javafx-graphics/%JFX_VERSION%/javafx-graphics-%JFX_VERSION%-win.jar"
call :check "org/openjfx/javafx-controls/%JFX_VERSION%/javafx-controls-%JFX_VERSION%-win.jar"
call :check "org/openjfx/javafx-fxml/%JFX_VERSION%/javafx-fxml-%JFX_VERSION%-win.jar"
call :check "org/kordamp/ikonli/ikonli-core/12.3.1/ikonli-core-12.3.1.jar"
call :check "org/kordamp/ikonli/ikonli-javafx/12.3.1/ikonli-javafx-12.3.1.jar"
call :check "org/kordamp/ikonli/ikonli-fontawesome5-pack/12.3.1/ikonli-fontawesome5-pack-12.3.1.jar"
call :check "com/oracle/database/jdbc/ojdbc11/23.5.0.24.07/ojdbc11-23.5.0.24.07.jar"

if %MISSING_COUNT% GTR 0 (
    echo === Missing %MISSING_COUNT% jar^(s^) in lib\ — downloading ===
    if not exist "lib" mkdir "lib"
    for %%U in (%MISSING_URLS%) do (
        echo   Downloading %%~nxU ...
        curl -fsSL --retry 3 -o "lib\%%~nxU" "%MVN%/%%U"
        if errorlevel 1 (
            echo ERROR: failed to download %%~nxU
            echo        from %MVN%/%%U
            echo        Check your internet connection, then re-run run.bat
            pause
            exit /b 1
        )
    )
    echo === All dependencies ready ===
)

rem =====================================================================
rem Sanity check: java present?
rem =====================================================================
where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: java not found in PATH. Install a JDK 17+ ^(e.g. Temurin^) first.
    pause
    exit /b 1
)

if not exist "bin" mkdir "bin"

set "SOURCES=%TEMP%\smart-library-sources-%RANDOM%.txt"
for /r "src" %%F in (*.java) do (
    set "SOURCE=%%F"
    set "SOURCE=!SOURCE:\=/!"
    echo "!SOURCE!">>"%SOURCES%"
)

echo === Compiling Smart Library UI ===
javac --module-path "lib" --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -d "bin" @"%SOURCES%"
set "COMPILE_RESULT=%ERRORLEVEL%"
del "%SOURCES%" 2>nul
if not "%COMPILE_RESULT%"=="0" (
    echo Compilation failed.
    pause
    exit /b %COMPILE_RESULT%
)

echo === Copying Resources ===
xcopy "resources\*" "bin\" /E /I /Y >nul
if errorlevel 1 (
    echo Could not copy resources.
    pause
    exit /b 1
)

echo === Launching UI ===
java --module-path "lib" --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -cp "bin;lib/*" com.smartlibrary.App
if errorlevel 1 pause
exit /b 0

:check
if not exist "lib\%~nx1" (
    set /a MISSING_COUNT+=1
    set "MISSING_URLS=%MISSING_URLS% %~1"
)
exit /b 0

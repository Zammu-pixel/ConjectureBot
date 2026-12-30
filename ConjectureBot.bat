
@echo off
title ConjectureBot - Wordle Solver

cd /d "%~dp0"

echo.
echo ==================================
echo       CONJECTUREBOT v1.0
echo       WORDLE SOLVER
echo ==================================
echo.

if not exist "Compiled" mkdir "Compiled"

where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java JDK not found.
    echo Please install a Java JDK and add it to PATH.
    pause
    exit /b 1
)

echo Compiling ConjectureBot...
javac -encoding UTF-8 -d Compiled src\*.java

if errorlevel 1 (
    echo.
    echo COMPILATION FAILED.
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Launching ConjectureBot...
echo.

java -cp Compiled Main --no-color

echo.
echo ==================================
echo       SESSION ENDED
echo ==================================
pause

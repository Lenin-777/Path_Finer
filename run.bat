@echo off
REM Compile and run Path Finder Application

echo.
echo ===================================
echo  Shortest Path Finder - Build & Run
echo ===================================
echo.

REM Create bin directory
if not exist bin mkdir bin

echo [1/3] Compiling Java files...
javac -d bin src/main/java/com/pathfinder/*.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed!
    echo Make sure Java JDK is installed and in PATH.
    echo.
    pause
    exit /b 1
)

echo [2/3] Compilation successful!
echo.
echo [3/3] Starting server...
echo.
echo ===================================
echo  Server is running!
echo  Open: http://localhost:8080
echo ===================================
echo.

java -cp bin com.pathfinder.PathFinderServer

pause

@echo off
rem Step 2 viewer (rivers). Extra arguments are passed through, e.g.:
rem   run2.bat --seed 777 --scale 16 --out out2\s777
cd /d "%~dp0"
if not exist out\classes mkdir out\classes
javac -encoding UTF-8 -sourcepath src -d out\classes src\pochimod\tool\*.java
if errorlevel 1 (
  echo.
  echo [build failed] Please copy the error message above.
  pause
  exit /b 1
)
java -cp out\classes pochimod.tool.RiverViewer %*
if errorlevel 1 pause

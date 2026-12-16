@echo off
rem Build and run the GeoMap viewer. Extra arguments are passed through, e.g.:
rem   run.bat --seed 777 --scale 16 --out out\s777
rem Uses relative paths only, so it works even if the folder path contains spaces or Japanese.
cd /d "%~dp0"
if not exist out\classes mkdir out\classes
javac -encoding UTF-8 -sourcepath src -d out\classes src\pochimod\tool\*.java
if errorlevel 1 (
  echo.
  echo [build failed] Please copy the error message above.
  pause
  exit /b 1
)
java -cp out\classes pochimod.tool.Viewer %*
if errorlevel 1 pause

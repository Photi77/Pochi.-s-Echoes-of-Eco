@echo off
rem Build and run the GeoMap viewer. Extra arguments are passed through, e.g.:
rem   run.bat --seed 777 --scale 16 --out out\s777
cd /d "%~dp0"
if not exist build mkdir build
dir /s /b src\*.java > build\sources.txt
javac -encoding UTF-8 -d build @build\sources.txt || exit /b 1
java -cp build pochimod.tool.Viewer %*

@echo off
rem Runs the Minecraft-layer checks without Minecraft.
cd /d "%~dp0"
if not exist out\classes mkdir out\classes
javac -encoding UTF-8 -sourcepath src -d out\classes src\pochimod\tool\*.java || exit /b 1
java -Xmx4g -cp out\classes pochimod.tool.McSimTest %*
pause

@echo off
rem Runs the Minecraft-layer checks without Minecraft.
cd /d "%~dp0"
if not exist build mkdir build
javac -encoding UTF-8 -d build src\pochimod\geo\*.java src\pochimod\geo\river\*.java src\pochimod\geo\world\*.java src\pochimod\tool\*.java || exit /b 1
java -Xmx4g -cp build pochimod.tool.McSimTest %*
pause

#!/bin/sh
# Runs the Minecraft-layer checks without Minecraft (see McSimTest).
set -e
cd "$(dirname "$0")"
mkdir -p out/classes
javac -encoding UTF-8 -sourcepath src -d out/classes src/pochimod/tool/*.java
java -Xmx4g -cp out/classes pochimod.tool.McSimTest "$@"

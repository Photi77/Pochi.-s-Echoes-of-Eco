#!/bin/sh
# Runs the Minecraft-layer checks without Minecraft (region seams, timing, water, biome values, channel depth).
set -e
cd "$(dirname "$0")"
mkdir -p build
javac -d build $(find src -name "*.java")
java -Xmx4g -cp build pochimod.tool.McSimTest "$@"

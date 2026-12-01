#!/bin/sh
# Build and run the GeoMap viewer. Extra arguments are passed through, e.g.:
#   ./run.sh --seed 777 --scale 16 --out out/s777
set -e
cd "$(dirname "$0")"
mkdir -p out/classes
javac -encoding UTF-8 -sourcepath src -d out/classes src/pochimod/tool/*.java
java -cp out/classes pochimod.tool.Viewer "$@"

#!/bin/sh
# Step 2 viewer (rivers). Extra arguments are passed through, e.g.:
#   ./run2.sh --seed 777 --scale 16 --out out2/s777
set -e
cd "$(dirname "$0")"
mkdir -p out/classes
javac -encoding UTF-8 -sourcepath src -d out/classes src/pochimod/tool/*.java
java -cp out/classes pochimod.tool.RiverViewer "$@"

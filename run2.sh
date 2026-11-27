#!/bin/sh
# Step 2 viewer (rivers). Extra arguments are passed through, e.g.:
#   ./run2.sh --seed 777 --scale 16 --out out2/s777
set -e
cd "$(dirname "$0")"
mkdir -p build
javac -d build src/pochimod/geo/*.java src/pochimod/geo/river/*.java src/pochimod/tool/*.java
java -cp build pochimod.tool.RiverViewer "$@"

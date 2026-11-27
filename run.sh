#!/bin/sh
# Build and run the GeoMap viewer. Extra arguments are passed through, e.g.:
#   ./run.sh --seed 777 --scale 16 --out out/s777
set -e
cd "$(dirname "$0")"
mkdir -p build
javac -d build $(find src -name "*.java")
java -cp build pochimod.tool.Viewer "$@"

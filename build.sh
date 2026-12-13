#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src test -name '*.java' > out/sources.txt
javac -encoding UTF-8 -Xlint:all -d out @out/sources.txt
echo "Build OK"

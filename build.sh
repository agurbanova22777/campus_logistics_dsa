#!/bin/sh
# Compiles everything (source + tests) into ./out
set -e
rm -rf out && mkdir out
javac -d out $(find src test -name "*.java")
echo "Build OK"

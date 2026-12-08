#!/bin/sh
# Starts CLEDE interactively. Use ./run.sh --echo < demo.txt to replay the demo script.
[ -d out ] || ./build.sh
java -cp out clede.Main "$@"

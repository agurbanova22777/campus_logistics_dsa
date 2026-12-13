#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh ./build.sh
java -cp out clede.test.AllTests
java -cp out clede.test.TreeListTests
java -cp out clede.test.AlgorithmTests

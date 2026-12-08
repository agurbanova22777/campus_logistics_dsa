#!/bin/sh
# Runs the full test suite. Exit code 0 = every check passed.
[ -d out ] || ./build.sh
java -cp out clede.test.AllTests

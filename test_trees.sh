#!/bin/sh
# Runs only the tree / linked list / building index tests.
./build.sh || exit 1
java -cp out clede.test.TreeListTests

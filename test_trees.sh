#!/bin/sh
# Runs Person 2's tests (BST/AVL, vehicle list, building index, building console commands).
rm -rf out && mkdir out
javac -d out $(find src -name "*.java") test/clede/test/TreeListTests.java
java -cp out clede.test.TreeListTests

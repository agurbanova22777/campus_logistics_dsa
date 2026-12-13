#!/bin/sh
# Rebuilds, then runs BOTH test classes (core/integration + trees/lists/buildings).
# Exit code 0 = every check in both suites passed.
./build.sh || exit 1
FAIL=0
echo "######## AllTests (core module + integration) ########"
java -cp out clede.test.AllTests || FAIL=1
echo
echo "######## TreeListTests (BST/AVL, vehicle list, building index) ########"
java -cp out clede.test.TreeListTests || FAIL=1
exit $FAIL

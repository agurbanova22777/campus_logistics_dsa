#!/bin/sh
# Usage: ./make_submission.sh 6      ->  creates Group6-Source.zip
if [ -z "$1" ]; then echo "Usage: ./make_submission.sh <group number>"; exit 1; fi
NAME="Group$1-Source.zip"
./build.sh && ./test.sh > test-output.txt && echo "Tests passed, output saved to test-output.txt"
rm -f "$NAME"
zip -r "$NAME" src test build.sh run.sh test.sh test_trees.sh make_submission.sh README.md demo.txt demo_buildings.txt test-output.txt
echo "Created $NAME"

#!/bin/sh
set -eu
cd "$(dirname "$0")"
case "${1:-}" in ''|*[!0-9]*) echo "Usage: sh make_submission.sh <group number>"; exit 1;; esac
sh ./test.sh > test-output.txt
name="Group$1-Source.zip"
# Recreate the archive so removed source files cannot remain inside an older ZIP.
if [ -f "$name" ]; then rm -- "$name"; fi
zip -r "$name" src test build.sh run.sh test.sh test_trees.sh build.ps1 run.ps1 test.ps1 make_submission.ps1 make_submission.sh README.md demo.txt demo_buildings.txt demo_algorithms.txt test-output.txt
echo "Created $name"

#!/bin/sh
# The repo root is passed to Main, so a file given on the command line is found from the current folder.
root="$(dirname "$0")"
java "$root/tools/JavaCheck.java" || exit 3
java "-Dpreflight.root=$root" "$root/src/main/java/preflight/Main.java" "$@"

#!/bin/sh
# The repo root is passed to Main, so a file given on the command line is found from the current folder.
# The first run compiles the main sources once with javac, which comes with the JDK (no Maven, no network), into
# target/demo-classes. Later runs start from the compiled classes and compile again only when a source file is
# newer than the last compile.
root="$(dirname "$0")"
src="$root/src/main/java"
out="$root/target/demo-classes"
if [ ! -f "$out/.compiled" ] || [ -n "$(find "$src" -name '*.java' -newer "$out/.compiled")" ]; then
    java "$root/tools/JavaCheck.java" || exit 3
    rm -rf "$out"
    javac --release 21 -encoding UTF-8 -d "$out" -sourcepath "$src" "$src/preflight/Main.java" || exit 3
    touch "$out/.compiled"
fi
java "-Dpreflight.root=$root" -cp "$out" preflight.Main "$@"

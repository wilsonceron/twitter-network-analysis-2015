#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
compiler=(java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -proc:none)
root=twitter-application/java
if [[ ${1:-test} == build ]]; then
    : "${JAVA_LIBS:?Set JAVA_LIBS to the local dependency directory}"
    classpath=$(find "$JAVA_LIBS" -name '*.jar' -printf '%p:')
    for module in "$root"/*; do
        dest="build/java/${module##*/}"
        mkdir -p "$dest"
        mapfile -d '' sources < <(find "$module/src" -name '*.java' -print0)
        "${compiler[@]}" -cp "$classpath" -d "$dest" "${sources[@]}"
    done
fi
mkdir -p build/smoke
"${compiler[@]}" -d build/smoke "$root"/distance/src/App.java \
    "$root"/stream/src/Tweet.java "$root"/network-crawler/src/proxy/MyProxy.java tests/Smoke.java
java -cp build/smoke Smoke

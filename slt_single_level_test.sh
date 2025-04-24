#!/bin/bash

level="${1:-SAD1}"
strategy="${2:-astar}"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"

cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"
#javac -d "$build_path" "$src_path"/*.java
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java


java -jar server.jar \
    -l "levels/${level}.lvl" \
    -c "java -cp ${build_path}:${fastutil_jar} Main -${strategy} -test" -g

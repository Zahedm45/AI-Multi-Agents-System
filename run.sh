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
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java  # include FastUtil when compiling

java -jar server.jar \
    -l "complevels/${level}.lvl" \
    -c "java -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
    -g

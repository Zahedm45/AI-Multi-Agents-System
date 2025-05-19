#!/bin/bash

level="${1:-SAD1}"
#strategy="${2:-astar}"
#strategy="${2:-cso}"
strategy="${2:-ls}"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
#level_path="levels"
#level_path="complevels"
level_path="complevels-2"
#level_path="complevelsUnsolved"

cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java

java -jar server.jar \
    -l "${level_path}/" \
    -c "java -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
    -t 180 -o "TheGate.zip" --encrypt server.public

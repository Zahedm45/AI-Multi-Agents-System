#!/bin/bash

level="${1:-SAD1}"
strategy="${2:-astar}"
src_path="src/main/java"
build_path="build"

cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"
javac -d "$build_path" "$src_path"/*.java

java -jar server.jar \
    -l "levels/${level}.lvl" \
    -c "java -cp ${build_path} Main -${strategy} -test" -g

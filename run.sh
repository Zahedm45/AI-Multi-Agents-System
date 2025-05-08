#!/bin/bash

level="${1:-SAD1}"
strategy="${2:-astar}"
# strategy="${2:-hybrid}"
#strategy="${2:-cso}"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
# level_path="levels"
level_path="complevels"

echo "Using level file: $level"
echo "Using strategy: $strategy"

cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"
# Compile with error reporting
if ! javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java; then
    echo "Compilation failed!"
    exit 1
fi

java -jar server.jar \
    -l "${level_path}/${level}.lvl" \
    -c "java -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
    -g

#!/bin/bash

level="${1:-SAD1}"
strategy="${2:-astar}"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
debug="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005,quiet=y,suspend=y"

#level_path="levels"
level_path="complevels"


cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"
#javac -d "$build_path" "$src_path"/*.java
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java

java -jar server.jar \
    -l "${level_path}/${level}.lvl" \
    -c "java ${debug} -cp ${build_path}:${fastutil_jar} Main -${strategy} -test" -g

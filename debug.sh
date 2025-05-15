#!/bin/bash

level="${1:-SAD1}"
#strategy="${2:-cso}"
#strategy="${2:-astar}"
#strategy="${2:-ls}"
strategy="${2:-cbs}"

src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
level_path="levels"
#level_path="complevels"

cleanup() {
    rm -rf "$build_path"
}
trap cleanup EXIT

mkdir -p "$build_path"

# Compile with FastUtil on the classpath
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java

# Launch in debug mode, FastUtil included in classpath
java -jar server.jar \
    -l "${level_path}/${level}.lvl" \
    -c "java -cp ${build_path}:${fastutil_jar} \
        -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005 \
        Main -${strategy}" \
    -g

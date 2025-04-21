#!/bin/bash

level="${1:-SAD1}"
strategy="${2:-astar}"

cleanup() {
    rm -rf build
}
trap cleanup EXIT

mkdir -p build
javac -d build *.java

java -jar ../../../server.jar \
    -l "../../../levels/${level}.lvl" \
    -c "java -cp build Main -${strategy}" -g

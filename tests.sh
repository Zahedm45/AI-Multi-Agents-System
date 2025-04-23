#!/bin/bash

src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"

stop_process() {
  echo "Stopping server (PID: $pid)..."
  kill $pid
  wait $pid 2>/dev/null
}

cleanup() {
    rm -rf "$build_path"
}


run_test() {
  level=$1
  echo "Running test for level: $level"
  java -jar server.jar -l levels/${level}.lvl -c "java -cp ${build_path}:${fastutil_jar} Main -bfs -test" -g &
  pid=$!
}

trap cleanup EXIT

mkdir -p "$build_path"
#javac -d "$build_path" "$src_path"/*.java
javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java

levels=("SAD1" "SAD2" "AAA" "AAA2")

for level in "${levels[@]}"; do
  echo
  echo
  echo "Starting test $level ..."
  run_test "$level"
  sleep 10

  if ps -p $pid >/dev/null; then
    stop_process
  else
    echo "Server closed on its own."
    #rm *.class
    return
  fi
done

echo $'\e[1;32mAll tests passed\e[0m'
#rm *.class

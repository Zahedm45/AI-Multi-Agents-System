#!/bin/bash

cleanup() {
    rm -f *.class
}
trap cleanup EXIT
javac *.java
java -jar ../../../server.jar -l ../../../levels/AAA3.lvl -c "java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005,quiet=y,suspend=y Main -pop test" -g

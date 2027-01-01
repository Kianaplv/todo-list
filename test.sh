#!/bin/sh
# Compile the application and run every test.
set -e
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/todo/App.java
javac -encoding UTF-8 -d out -cp out src/test/java/todo/*.java
java -cp out todo.BehaviourTest
java -cp out todo.ServiceTest
java -cp out todo.ArchitectureTest

#!/bin/sh
# Compile and start the application.
set -e
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/todo/App.java
exec java -cp out todo.App

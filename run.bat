@echo off
rem Compile and start the application.
cd /d "%~dp0"
chcp 65001 > nul
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/todo/App.java || exit /b 1
java -cp out todo.App

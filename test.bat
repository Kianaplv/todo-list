@echo off
rem Compile the application and run every test.
cd /d "%~dp0"
chcp 65001 > nul
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/todo/App.java || exit /b 1
javac -encoding UTF-8 -d out -cp out src/test/java/todo/*.java || exit /b 1
java -cp out todo.BehaviourTest || exit /b 1
java -cp out todo.ServiceTest || exit /b 1
java -cp out todo.ArchitectureTest || exit /b 1

@echo off
if not exist out mkdir out
javac -cp "lib\*" -d out src\com\codegnan\app\cpms\Main.java
if errorlevel 1 exit /b 1
java -cp "out;lib\*" com.codegnan.app.cpms.Main

@echo off
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
javac -encoding UTF-8 -d out src\noel\*.java || exit /b 1
java -Xms8m -Xmx96m -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out noel.Main %*

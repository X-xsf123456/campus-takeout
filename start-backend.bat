@echo off
chcp 65001 >nul
cd /d "%~dp0campus-server"
echo Starting backend on http://localhost:8080 ...
java -jar campus-web\target\campus-web-1.0-SNAPSHOT.jar
pause

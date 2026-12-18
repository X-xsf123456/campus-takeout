@echo off
chcp 65001 >nul
cd /d "%~dp0campus-admin"
echo Starting admin on http://localhost:5173 ...
call npm run dev
pause

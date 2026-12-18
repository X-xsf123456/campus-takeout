@echo off
chcp 65001 >nul
cd /d "%~dp0campus-user"
echo Starting user H5 on http://localhost:5174 ...
call npm run dev
pause

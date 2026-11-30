@echo off
rem Switch the console to UTF-8 so Turkish letters and emoji show correctly.
chcp 65001 >nul
rem Run from this folder so .env next to the exe is found.
cd /d "%~dp0"
ecommerce.exe
pause

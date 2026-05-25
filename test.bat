@echo off
cd /d "%~dp0"
echo Executando testes do backend...
call mvnw.cmd test -pl backend "-Dskip.frontend.build=true" -q
if errorlevel 1 exit /b 1
echo Executando testes do frontend...
cd frontend
call npm ci
call npm test
exit /b %errorlevel%

@echo off
cd /d "%~dp0"
echo.
echo  FlowPay - build do React (frontend/dist -^> backend/target/classes/static)
echo.
call mvnw.cmd -pl backend -Pbuild-front %*

@echo off
cd /d "%~dp0"
echo.
echo  FlowPay - iniciando (API + dashboard em http://localhost:8080)
echo  Primeira execucao pode demorar: download do Node + build do React.
echo.
call mvnw.cmd spring-boot:run -pl backend %*

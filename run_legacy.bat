@echo off
setlocal

REM BASE = pasta do .bat
set "BASE=%~dp0"

REM Caminho RELATIVO do .bat -> jar
set "JAR_REL=..\..\..\..\..\out\artifacts\JME_Server\JME_Server.jar"

REM Resolve para ABSOLUTO
for %%I in ("%BASE%%JAR_REL%") do set "JAR=%%~fI"

set "JAVA=C:\Users\Ricardo\.jdks\openjdk-23\bin\java.exe"

if not exist "%JAR%" (
  echo [ERRO] Nao encontrei o JAR: "%JAR%"
  echo Verifique se o build gerou o arquivo no caminho esperado.
  pause
  exit /b 1
)

echo Executando: "%JAVA%" -jar "%JAR%" %*
echo.

REM modificar /k para /c faz o cmd fechar após finalizar execução.
start "Server" cmd /k ""%JAVA%" -jar "%JAR%" %*"

endlocal

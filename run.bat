@echo off
setlocal EnableExtensions

rem === Base: pasta onde está este .bat ===
set "BASE=%~dp0"
cd /d "%BASE%"

rem === Caminhos RELATIVOS dos JARs (a partir da raiz do repo) ===
set "JAR_SERVER=out\artifacts\game\game_server.jar"
set "JAR_CLIENT=out\artifacts\game\game_client.jar"
set "JAR_GATEWAY=out\artifacts\game\game_gateway.jar"

rem === JAVA: usa JAVA_HOME se definido; senão, 'java' do PATH ===
if defined JAVA_HOME (
  set "JAVA=%JAVA_HOME%\bin\java.exe"
) else (
  set "JAVA=C:\Users\Ricardo\.jdks\openjdk-23\bin\java.exe"
)

rem === Confere existência dos jars ===
if not exist "%JAR_SERVER%" (
  echo [ERRO] Nao encontrei o servidor: "%CD%\%JAR_SERVER%"
  goto :fail
)
if not exist "%JAR_CLIENT%" (
  echo [ERRO] Nao encontrei o cliente: "%CD%\%JAR_CLIENT%"
  goto :fail
)

set "MODE=%~1"
if not defined MODE set "MODE=all"

if /i "%MODE%"=="server" goto :server
if /i "%MODE%"=="client" goto :client
if /i "%MODE%"=="gateway" goto :gateway
if /i "%MODE%"=="all"   goto :all

echo Uso:
echo   %~n0 server   [args...]
echo   %~n0 client   [args...]
echo   %~n0 gateway  [args...]
echo   %~n0 all      [args...]
goto :end

:server
shift
echo Iniciando SERVER...
start "" cmd /k "%JAVA% -jar "%JAR_SERVER%" %*"
goto :end

:client
shift
echo Iniciando CLIENT...
start "" cmd /k "%JAVA% -jar "%JAR_CLIENT%" %*"
goto :end

:gateway
shift
echo Iniciando GATEWAY...
start "" cmd /k "%JAVA% -jar "%JAR_GATEWAY%" %*"
goto :end

:all
echo Iniciando SERVER e CLIENT...
start "Server" cmd /k "%JAVA% -jar "%JAR_SERVER%""
start "Client" cmd /k "%JAVA% -jar "%JAR_CLIENT%""
start "Client" cmd /k "%JAVA% -jar "%JAR_CLIENT%""
REM start "Gateway" cmd /k "%JAVA% -jar "%JAR_GATEWAY%""
goto :end

:fail
pause
:end
endlocal

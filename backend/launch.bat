@echo off
setlocal
REM Siempre trabaja desde la carpeta donde esta este archivo (backend)
cd /d "%~dp0"
REM Usa el Maven Wrapper incluido: no hace falta tener Maven instalado
set MVN="%~dp0mvnw.cmd"

:MENU
cls
echo.
echo ============================================
echo   Museo - MENU PRINCIPAL
echo ============================================
echo.
echo   [1] Iniciar todos los servicios (dev)
echo   [2] Iniciar todos los servicios (test)
echo   [3] Compilar microservicios
echo   [4] Reinstalar dependencias Maven
echo.
echo   --- Servicios individuales ---
echo   [5] Iniciar Eureka
echo   [6] Iniciar ms-usuarios
echo   [7] Iniciar ms-museos
echo   [8] Iniciar ms-productos
echo   [9] Iniciar ms-pedidos
echo   [10] Iniciar api-gateway
echo.
echo   [0] Salir
echo.
echo ============================================
set /p opcion="  Selecciona una opcion: "

if "%opcion%"=="1" goto RUN_ALL
if "%opcion%"=="2" goto RUN_TEST
if "%opcion%"=="3" goto COMPILE
if "%opcion%"=="4" goto INSTALL
if "%opcion%"=="5" goto RUN_EUREKA
if "%opcion%"=="6" goto RUN_USUARIOS
if "%opcion%"=="7" goto RUN_MUSEOS
if "%opcion%"=="8" goto RUN_PRODUCTOS
if "%opcion%"=="9" goto RUN_PEDIDOS
if "%opcion%"=="10" goto RUN_GATEWAY
if "%opcion%"=="0" goto SALIR

echo.
echo   Opcion invalida. Intenta de nuevo.
timeout /t 2 /nobreak > nul
goto MENU

REM ============================================

:RUN_ALL
cls
echo.
echo ===== Iniciando Eureka Server =====
start "EUREKA" %MVN% -f eureka spring-boot:run
timeout /t 15 /nobreak > nul
echo ===== Iniciando Microservicios =====
start "MS-USUARIOS" %MVN% -f ms-usuarios spring-boot:run
start "MS-MUSEOS" %MVN% -f ms-museos spring-boot:run
start "MS-PRODUCTOS" %MVN% -f ms-productos spring-boot:run
start "MS-PEDIDOS" %MVN% -f ms-pedidos spring-boot:run
timeout /t 5 /nobreak > nul
echo ===== Iniciando API Gateway (puerto 8080) =====
start "API-GATEWAY" %MVN% -f api-gateway spring-boot:run
echo Todos los servicios han sido lanzados.
pause
goto MENU

:RUN_TEST
cls
echo.
echo ===== Iniciando Eureka Server (test) =====
start "EUREKA" java -jar eureka\target\com-museodelosmuseos-eureka-1.0-SNAPSHOT.jar --spring.profiles.active=test
timeout /t 15 /nobreak > nul
echo ===== Iniciando Microservicios (test) =====
start "MS-USUARIOS" java -jar ms-usuarios\target\com-museodelosmuseos-usuarios-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-MUSEOS" java -jar ms-museos\target\com-museodelosmuseos-museos-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-PRODUCTOS" java -jar ms-productos\target\com-museodelosmuseos-productos-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-PEDIDOS" java -jar ms-pedidos\target\com-museodelosmuseos-pedidos-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
timeout /t 5 /nobreak > nul
start "API-GATEWAY" java -jar api-gateway\target\com-museodelosmuseos-gateway-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
echo Todos los servicios han sido lanzados en modo test.
pause
goto MENU

:COMPILE
cls
echo.
echo ===== Compilando todos los modulos (padre + microservicios + gateway) =====
call %MVN% clean install -U
echo Compilacion completada.
pause
goto MENU

:INSTALL
cls
echo.
echo === REINSTALACION DE DEPENDENCIAS MAVEN ===
echo.
echo Eliminando carpeta .m2 ...
rmdir /s /q %USERPROFILE%\.m2
echo Eliminando carpetas target ...
rmdir /s /q eureka\target
rmdir /s /q ms-usuarios\target
rmdir /s /q ms-museos\target
rmdir /s /q ms-productos\target
rmdir /s /q ms-pedidos\target
rmdir /s /q api-gateway\target
echo Descargando dependencias nuevamente con Maven ...
call %MVN% clean install -U -DskipTests
echo.
echo === PROCESO COMPLETADO ===
pause
goto MENU

:RUN_EUREKA
cls
echo.
echo ===== Iniciando Eureka =====
start "EUREKA" %MVN% -f eureka spring-boot:run
echo Eureka iniciado.
pause
goto MENU

:RUN_USUARIOS
cls
echo.
echo ===== Iniciando ms-usuarios =====
start "MS-USUARIOS" %MVN% -f ms-usuarios spring-boot:run
echo ms-usuarios iniciado.
pause
goto MENU

:RUN_MUSEOS
cls
echo.
echo ===== Iniciando ms-museos =====
start "MS-MUSEOS" %MVN% -f ms-museos spring-boot:run
echo ms-museos iniciado.
pause
goto MENU

:RUN_PRODUCTOS
cls
echo.
echo ===== Iniciando ms-productos =====
start "MS-PRODUCTOS" %MVN% -f ms-productos spring-boot:run
echo ms-productos iniciado.
pause
goto MENU

:RUN_PEDIDOS
cls
echo.
echo ===== Iniciando ms-pedidos =====
start "MS-PEDIDOS" %MVN% -f ms-pedidos spring-boot:run
echo ms-pedidos iniciado.
pause
goto MENU

:RUN_GATEWAY
cls
echo.
echo ===== Iniciando api-gateway (puerto 8080) =====
start "API-GATEWAY" %MVN% -f api-gateway spring-boot:run
echo api-gateway iniciado.
pause
goto MENU

:SALIR
cls
echo.
echo   Hasta luego.
echo.
endlocal
exit /b

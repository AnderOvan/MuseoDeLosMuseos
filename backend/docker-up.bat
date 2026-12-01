@echo off
REM Compila los .jar y enciende todo el backend en Docker
cd /d "%~dp0"
echo ===== 1/3 Compilando los microservicios (mvnw clean package) =====
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: la compilacion fallo. Revisa los mensajes de arriba.
    pause
    exit /b 1
)
echo ===== 2/3 Construyendo imagenes y encendiendo contenedores =====
docker compose up -d --build
echo ===== 3/3 Estado de los contenedores =====
docker compose ps
echo.
echo Eureka:   http://localhost:8761
echo Gateway:  http://localhost:8080/api/museos
echo (los microservicios tardan 1-2 minutos en registrarse en Eureka)
pause

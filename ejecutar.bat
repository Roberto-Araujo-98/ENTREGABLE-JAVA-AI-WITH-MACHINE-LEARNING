@echo off
rem Compila y ejecuta el recomendador (requiere MySQL encendido con la BD streamflix)
cd /d "%~dp0"
set CP=weka.jar;lib\mysql-connector-j-8.4.0.jar
javac -encoding UTF-8 -d bin -cp "%CP%" src\datos\*.java src\utilitarios\*.java src\presentacion\*.java || exit /b 1
rem --add-opens evita un aviso de Weka 3.8 en Java 17+
java --add-opens java.base/java.lang=ALL-UNNAMED -cp "bin;%CP%" presentacion.Ejecutable
pause

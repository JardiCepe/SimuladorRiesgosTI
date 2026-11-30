@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if exist out rmdir /s /q out
if exist dist rmdir /s /q dist
mkdir out\main
mkdir out\test
mkdir dist

echo [1/4] Compilando codigo fuente (src)...
dir /s /b src\*.java > out\sources.txt
javac -encoding UTF-8 -d out\main @out\sources.txt
if errorlevel 1 (
    del out\sources.txt
    echo Error al compilar src.
    exit /b 1
)
del out\sources.txt

echo [2/4] Compilando pruebas unitarias e integracion (test)...
dir /s /b test\*.java > out\tests.txt
javac -encoding UTF-8 -cp out\main -d out\test @out\tests.txt
if errorlevel 1 (
    del out\tests.txt
    echo Error al compilar test.
    exit /b 1
)
del out\tests.txt

echo [3/4] Ejecutando suite de pruebas...
java -cp "out\main;out\test" com.auditoria.SimuladorTestRunner
if errorlevel 1 (
    echo Fallo en la suite de pruebas.
    exit /b 1
)

echo [4/4] Empaquetando SimuladorCiberseguridad.jar...
jar cfm dist\SimuladorCiberseguridad.jar MANIFEST.MF -C out\main .
if errorlevel 1 (
    echo Error al empaquetar JAR.
    exit /b 1
)

echo Compilacion y empaquetado exitosos: dist\SimuladorCiberseguridad.jar
echo Ejecutar con: java -jar dist\SimuladorCiberseguridad.jar
endlocal

@echo off
setlocal
cd /d "%~dp0"
javac *.java
if errorlevel 1 (
    echo Compilazione non riuscita. Installa un JDK e riprova.
    pause
    exit /b 1
)
java GestioneAlbergo
pause

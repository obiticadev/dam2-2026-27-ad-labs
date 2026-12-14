@echo off
rem Uso: ejecutar.cmd [Clase] [argumentos]
rem   ejecutar.cmd                       -> programas.Main
rem   ejecutar.cmd Ejercicio1            -> programas.Ejercicio1
rem   ejecutar.cmd PrepararBase          -> herramientas.PrepararBase
rem   ejecutar.cmd PrepararBase --recrear
rem Compila con javac (sin Maven) y ejecuta desde la carpeta del proyecto.
setlocal
chcp 65001 <nul >nul
rem Se guarda antes de usar shift, que tambien desplaza %0.
set "BASE=%~dp0"
cd /d "%BASE%"

if exist "%BASE%jdk\bin\javac.exe" (
    set "JBIN=%BASE%jdk\bin\"
) else if exist "%BASE%..\..\jdk\bin\javac.exe" (
    set "JBIN=%BASE%..\..\jdk\bin\"
) else if defined JAVA_HOME (
    set "JBIN=%JAVA_HOME%\bin\"
) else (
    set "JBIN="
)
"%JBIN%javac" -version <nul >nul 2>&1
if errorlevel 1 (
    echo No se encuentra javac. Instala un JDK 21+, define JAVA_HOME o copia un JDK en la carpeta jdk\ del proyecto.
    exit /b 1
)

rem Los ejemplos usan las bibliotecas (y el JDK) del proyecto principal, dos carpetas arriba.
if exist "%BASE%lib\" (
    set "LIB=%BASE%lib"
) else if exist "%BASE%..\..\lib\" (
    set "LIB=%BASE%..\..\lib"
) else (
    echo No se encuentra la carpeta lib con las bibliotecas.
    exit /b 1
)

set "CLASE=%~1"
if "%CLASE%"=="" set "CLASE=Main"
if "%CLASE:.=%"=="%CLASE%" (
    if exist "src\main\java\herramientas\%CLASE%.java" (
        set "CLASE=herramientas.%CLASE%"
    ) else (
        set "CLASE=programas.%CLASE%"
    )
)
set "ARGS="
shift
:args
if "%~1"=="" goto compilar
set ARGS=%ARGS% %1
shift
goto args

:compilar
if not exist datos mkdir datos
if exist target\classes rmdir /s /q target\classes
mkdir target\classes
rem javac lee la lista de fuentes con rutas relativas y "/" (en el archivo, "\" es escape).
pushd src\main\java
setlocal enabledelayedexpansion
set "RAIZ=%CD%\"
(for /r %%f in (*.java) do (
    set "F=%%f"
    set "F=!F:%RAIZ%=!"
    echo !F:\=/!
)) > "%BASE%target\fuentes.txt"
endlocal
"%JBIN%javac" -encoding UTF-8 -proc:none -d "%BASE%target\classes" -cp "%LIB%\*" "@%BASE%target\fuentes.txt" <nul
set "ERR=%errorlevel%"
popd
if not "%ERR%"=="0" exit /b 1
xcopy /e /i /q /y src\main\resources target\classes <nul >nul

"%JBIN%java" -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Djava.util.logging.config.file=src\main\resources\logging.properties -cp "target\classes;%LIB%\*" %CLASE%%ARGS%
exit /b %errorlevel%

@echo off
echo ========================================
echo      FOOTBALL MANAGER
echo ========================================
echo.

REM Verifier si le JAR existe
if exist "FootballManager.jar" (
    echo Lancement via JAR...
    java -jar FootballManager.jar
    goto :end
)

REM Sinon, utiliser les fichiers .class
if exist "build\FootballManager.class" (
    echo Lancement via fichiers .class...
    java -cp build FootballManager
    goto :end
)

REM Si rien n'existe, compiler d'abord
echo Aucun fichier compile trouve. Compilation en cours...
javac src\FootballManager.java -d build
if %ERRORLEVEL% NEQ 0 (
    echo ERREUR: Compilation echouee!
    pause
    exit /b 1
)

echo Lancement de l'application...
java -cp build FootballManager

:end
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Erreur lors de l'execution!
    pause
)


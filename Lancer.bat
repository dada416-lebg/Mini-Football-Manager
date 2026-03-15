@echo off
chcp 65001 >nul
echo ========================================
echo   Mini Football Manager
echo ========================================
echo.

REM Aller dans le répertoire du script
cd /d "%~dp0"

echo [1/4] Vérification de l'environnement...
where javac >nul 2>&1
if %errorlevel% neq 0 (
    echo ERREUR: Java JDK n'est pas installé ou pas dans le PATH
    pause
    exit /b 1
)

where gcc >nul 2>&1
if %errorlevel% neq 0 (
    echo ATTENTION: GCC n'est pas trouvé. Le traitement CSV pourrait échouer.
    echo.
)

echo [2/4] Compilation Java...
if not exist "build" mkdir build
echo Compilation des fichiers Java (Player, Team, Competition, DataLoader, MatchSimulator, FootballManager)...
javac src\*.java -d build
if %errorlevel% neq 0 (
    echo ERREUR: Échec de la compilation Java
    echo Vérifiez les erreurs ci-dessus.
    pause
    exit /b 1
)
echo Compilation Java réussie.

echo [3/4] Vérification du programme C...
if not exist "data\process_csv.exe" (
    echo Compilation du programme C...
    gcc src\c\process_csv.c -o data\process_csv.exe 2>nul
    if %errorlevel% neq 0 (
        echo ATTENTION: Échec de la compilation C. Le traitement CSV pourrait échouer.
    ) else (
        echo Compilation C réussie.
    )
)

echo [4/4] Lancement de l'application...
echo.
java -cp build FootballManager

if %errorlevel% neq 0 (
    echo.
    echo ERREUR: L'application s'est terminée avec une erreur.
    pause
)


@echo off
REM ============================================================
REM  build.bat -- Taquin MVC  (version finale corrigee)
REM ============================================================

SET ROOT=%~dp0
IF "%ROOT:~-1%"=="\" SET ROOT=%ROOT:~0,-1%

SET SRC=%ROOT%\src
SET OUT=%ROOT%\out\production
SET OUT_TEST=%ROOT%\out\test

echo.
echo [INFO] Racine  : %ROOT%
echo [INFO] Sources : %SRC%
echo [INFO] Classes : %OUT%
echo.

REM Nettoyage complet
IF EXIST "%OUT%"      rmdir /S /Q "%OUT%"
IF EXIST "%OUT_TEST%" rmdir /S /Q "%OUT_TEST%"
mkdir "%OUT%"
mkdir "%OUT_TEST%"

echo ==============================
echo  1. Compilation du projet
echo ==============================

javac -encoding UTF-8 -d "%OUT%" ^
  "%SRC%\observer\IObservable.java" ^
  "%SRC%\observer\IObservateur.java" ^
  "%SRC%\model\Position.java" ^
  "%SRC%\model\Direction.java" ^
  "%SRC%\model\TaquinModel.java" ^
  "%SRC%\view\IVue.java" ^
  "%SRC%\controller\TaquinController.java" ^
  "%SRC%\view\VueConsole.java" ^
  "%SRC%\Main.java"

IF ERRORLEVEL 1 (
    echo [ERREUR] Compilation echouee.
    pause & exit /b 1
)
echo Compilation OK.

echo.
echo ==============================
echo  2. Compilation des tests
echo ==============================

javac -encoding UTF-8 -d "%OUT_TEST%" -cp "%OUT%" ^
  "%SRC%\model\TaquinModelTest.java"

IF ERRORLEVEL 1 (
    echo [ERREUR] Tests non compiles.
    pause & exit /b 1
)
echo Tests OK.

echo.
echo ==============================
echo  3. Execution des tests
echo ==============================

java -cp "%OUT%;%OUT_TEST%" TaquinModelTest

echo.
IF "%1"=="run" (
    SET TAILLE=3
    IF NOT "%2"=="" SET TAILLE=%2
    echo ==============================
    echo  Lancement du jeu ^(taille=%TAILLE%^)
    echo ==============================
    java -cp "%OUT%" Main %TAILLE%
) ELSE (
    echo Pour jouer : build.bat run
    pause
)
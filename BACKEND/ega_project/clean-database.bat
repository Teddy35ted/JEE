@echo off
REM Script batch pour nettoyer la base de données
REM Alternative au script PowerShell si vous préférez les fichiers .bat

echo ========================================
echo    NETTOYAGE DE LA BASE DE DONNEES
echo ========================================
echo.

REM Configuration (modifiez si nécessaire)
set MYSQL_USER=root
set MYSQL_PASSWORD=feiderusprime
set MYSQL_DATABASE=ega_backing
set MYSQL_HOST=localhost
set MYSQL_PORT=3306

echo Parametres de connexion:
echo   Hote: %MYSQL_HOST%
echo   Port: %MYSQL_PORT%
echo   Base de donnees: %MYSQL_DATABASE%
echo   Utilisateur: %MYSQL_USER%
echo.

echo ATTENTION: Cette operation va supprimer:
echo   - Tous les clients (sauf l'admin)
echo   - Tous leurs comptes
echo   - Toutes leurs transactions
echo.

set /p CONFIRM="Voulez-vous continuer? (oui/non): "
if not "%CONFIRM%"=="oui" (
    echo Operation annulee.
    pause
    exit /b 0
)

echo.
echo Nettoyage en cours...
echo.

REM Définir le mot de passe MySQL
set MYSQL_PWD=%MYSQL_PASSWORD%

REM Exécuter le script SQL
mysql -u %MYSQL_USER% -h %MYSQL_HOST% -P %MYSQL_PORT% %MYSQL_DATABASE% < src\main\resources\db\cleanup_test_data.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ======================================
    echo   Nettoyage termine avec succes!
    echo ======================================
    echo.
    echo Resultat:
    echo   - Seul l'admin reste dans la base
    echo   - Tous les autres clients ont ete supprimes
    echo   - Les auto_increment ont ete reinitialises
    echo.
) else (
    echo.
    echo ERREUR: Le nettoyage a echoue.
    echo Verifiez:
    echo   - MySQL est installe et accessible
    echo   - Les identifiants sont corrects
    echo   - La base de donnees existe
    echo.
)

REM Nettoyer la variable d'environnement
set MYSQL_PWD=

echo.
pause

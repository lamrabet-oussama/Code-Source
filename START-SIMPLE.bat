@echo off
echo ========================================
echo   Demarrage Simplifie du Systeme
echo ========================================
echo.

echo [1/3] Compilation du projet...
call mvn clean install -DskipTests
echo.

echo [2/3] Demarrage du serveur RMI...
cd /d "%~dp0hotel-rmi-server" & start "Serveur RMI" cmd /k "mvn exec:java -Dexec.mainClass=com.oussamalamrabet.hotel.rmi.server.RMIServer"
echo Serveur RMI demarre dans une nouvelle fenetre
timeout /t 10 /nobreak
cd /d "%~dp0"
echo.

echo [3/3] Demarrage de l'interface employe...
cd /d "%~dp0hotel-interface-employee" & start "Interface Employe" cmd /k "mvn javafx:run"
echo Interface employe demarree dans une nouvelle fenetre
cd /d "%~dp0"
echo.

echo ========================================
echo   SYSTEME DEMARRE !
echo ========================================
echo.
echo Se connecter avec: admin / admin123
echo.

pause


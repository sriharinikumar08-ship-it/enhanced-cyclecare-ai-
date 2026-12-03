@echo off
title Enhanced CycleCare AI - Backend & Tunnel Launcher
echo ============================================================
echo   Enhanced CycleCare AI - Backend & DevTunnel Manager
echo ============================================================
echo.

:: 1. Check & Start Apache
echo [1/3] Checking Apache HTTP Server (port 80)...
netstat -ano | findstr "0.0.0.0:80 " >nul
if %errorlevel% equ 0 (
    echo     Apache is already RUNNING on port 80.
) else (
    echo     Starting Apache...
    start /B "" "C:\xampp\apache\bin\httpd.exe"
    timeout /t 2 /nobreak >nul
    echo     Apache started.
)

:: 2. Check & Start MySQL
echo [2/3] Checking MySQL Server (port 3306)...
netstat -ano | findstr "0.0.0.0:3306 " >nul
if %errorlevel% equ 0 (
    echo     MySQL is already RUNNING on port 3306.
) else (
    echo     Starting MySQL...
    start /B "" "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
    timeout /t 2 /nobreak >nul
    echo     MySQL started.
)

:: 3. Check & Start DevTunnel
echo [3/3] Checking Microsoft DevTunnel (cyclecare-api.inc1)...
tasklist /FI "IMAGENAME eq devtunnel.exe" 2>nul | find /I /N "devtunnel.exe">nul
if %errorlevel% equ 0 (
    echo     DevTunnel host is already RUNNING.
) else (
    echo     Starting DevTunnel host for cyclecare-api.inc1...
    start /B "" devtunnel host cyclecare-api.inc1
    timeout /t 3 /nobreak >nul
    echo     DevTunnel started.
)

echo.
echo ============================================================
echo   Testing Public HTTPS Endpoint...
echo ============================================================
powershell -Command "try { $r = Invoke-RestMethod -Uri 'https://vtm9cvlg-80.inc1.devtunnels.ms/enhanced%%20cyclecare%%20ai_backend/health.php' -TimeoutSec 10; Write-Host '   STATUS: ' $r.status.ToUpper() ' (Apache: ' $r.apache ', Database: ' $r.database ')' -ForegroundColor Green } catch { Write-Host '   Tunnel connecting... please wait 5s and try again.' -ForegroundColor Yellow }"

echo.
echo All services are active. You can now use your Android app!
echo.
if not "%1"=="/quiet" (
    echo (You can minimize this window or close it when done)
    pause
)

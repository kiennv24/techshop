@echo off
chcp 65001 > nul
title TechShop Server Launcher

set "ROOT_DIR=%~dp0"

echo ==================================================
echo   TECHSHOP - KHOI DONG WEB API ^& WEB ADMIN
echo ==================================================
echo.

netstat -ano | findstr /R /C:":8080 .*LISTENING" > nul
if %errorlevel%==0 (
    echo [CANH BAO] Cong 8080 ^(Web API^) dang chay san!
) else (
    echo [1/2] Dang khoi dong Web API ^(springboot-backend - cong 8080^)...
    start "TechShop Web API (8080)" /D "%ROOT_DIR%springboot-backend" cmd /k "call mvnw.cmd spring-boot:run"
)

netstat -ano | findstr /R /C:":8081 .*LISTENING" > nul
if %errorlevel%==0 (
    echo [CANH BAO] Cong 8081 ^(Web Admin^) dang chay san!
) else (
    echo [2/2] Dang khoi dong Web Admin ^(Admin - cong 8081^)...
    start "TechShop Web Admin (8081)" /D "%ROOT_DIR%Admin" cmd /k "call mvnw.cmd spring-boot:run"
)

echo.
echo Dang cho Web Admin san sang o cong 8081...
set /a COUNT=0
:WAIT_LOOP
set /a COUNT+=1
netstat -ano | findstr /R /C:":8081 .*LISTENING" > nul
if %errorlevel%==0 goto READY
if %COUNT% GEQ 30 goto TIMEOUT
timeout /t 2 /nobreak > nul
goto WAIT_LOOP

:READY
echo.
echo ==================================================
echo   DA SAN SANG!
echo   - Web API   : http://localhost:8080/api/v1/products
echo   - Web Admin : http://localhost:8081/admin/login
echo   - Tai khoan Admin: admin@techshop.vn / admin123
echo   - Mobile App: Mo thu muc Fontend bang Android Studio
echo                 de chay tren may ao ^(10.0.2.2:8080^)
echo ==================================================
start "" "http://localhost:8081/admin/login"
echo.
pause
exit /b 0

:TIMEOUT
echo.
echo [THONG BAO] Server dang tiep tuc khoi dong trong 2 cua so CMD moi.
echo Hay kiem tra 2 cua so "TechShop Web API (8080)" va "TechShop Web Admin (8081)".
echo Sau khi khoi dong xong, truy cap: http://localhost:8081/admin/login
echo.
pause
exit /b 0

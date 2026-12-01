@echo off
chcp 65001 > nul
title TechShop Server Stopper

echo Dang dung cac tien trinh dang chay o cong 8080 va 8081...
for %%P in (8080 8081) do (
    for /f "tokens=5" %%A in ('netstat -ano ^| findstr /R /C:":%%P .*LISTENING"') do (
        echo - Tat tien trinh PID %%A ^(cong %%P^)...
        taskkill /F /PID %%A > nul 2>&1
    )
)
echo Hoan tat!
timeout /t 2 /nobreak > nul
exit /b 0

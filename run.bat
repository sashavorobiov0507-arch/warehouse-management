@echo off
chcp 65001 >nul
if not exist target\warehouse-management.jar (
    echo Сначала запустите build.bat для сборки проекта.
    pause
    exit /b 1
)
java -jar target\warehouse-management.jar
pause

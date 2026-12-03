@echo off
chcp 65001 >nul
mvn clean package
if errorlevel 1 (
    echo Ошибка сборки проекта.
    pause
    exit /b 1
)
echo Сборка завершена. JAR: target\warehouse-management.jar
pause

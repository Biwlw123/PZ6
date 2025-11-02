@echo off
chcp 65001 >nul
title Practical Work 6 - Producer-Consumer

echo ===============================================
echo    Практическая работа №6 - Многопоточность
echo    Система Производитель-Потребитель
echo ===============================================
echo.

mkdir out 2>nul
del /Q out\com\bulavin\*.class >nul 2>&1

echo Компилируем Java файлы...
javac -d out -encoding UTF-8 src\com\bulavin\*.java

if %errorlevel% equ 0 (
    echo ✓ Компиляция успешна!
    echo.
    echo Запускаем программу...
    echo ===============================================
    java -Dfile.encoding=UTF-8 -cp out com.bulavin.Main
) else (
    echo ✗ Ошибка компиляции!
)

echo.
pause
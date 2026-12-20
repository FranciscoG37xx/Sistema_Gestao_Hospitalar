@echo off
REM Restauro de uma copia de seguranca para uma base de teste
REM Uso:  restore.bat ficheiro_backup.sql [base]
REM ATENCAO: apaga e recria a base indicada (por omissao hospital_teste).
set HOST=localhost
set USER=root
set FILE=%1
set DB=%2
if "%DB%"=="" set DB=hospital_teste
if "%FILE%"=="" (echo Uso: restore.bat ficheiro_backup.sql [base] & exit /b 1)

echo Vai APAGAR e recriar a base %DB% em %HOST%.
set /p CONF=Escreve o nome da base para confirmar: 
if not "%CONF%"=="%DB%" (echo Cancelado. & exit /b 1)

mysql -h %HOST% -u %USER% -p --default-character-set=utf8mb4 -e "DROP DATABASE IF EXISTS `%DB%`; CREATE DATABASE `%DB%` CHARACTER SET utf8mb4; USE `%DB%`; SOURCE %FILE:\=/%;"
if errorlevel 1 (echo FALHOU o restauro) else (echo Restauro concluido em %DB%)

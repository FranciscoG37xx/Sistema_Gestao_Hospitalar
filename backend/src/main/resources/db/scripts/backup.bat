@echo off
REM Copia de seguranca da base de dados (CU012 / RNF04)
REM Uso:  backup.bat [ficheiro_saida.sql]
REM Pede a palavra-passe no terminal. mysqldump tem de estar no PATH (XAMPP: C:\xampp\mysql\bin).
set HOST=localhost
set USER=root
set DB=%DB_NAME%
if not defined DB set DB=hospital
set OUT=%1
if "%OUT%"=="" set OUT=backup_%DB%.sql

mysqldump -h %HOST% -u %USER% -p --single-transaction --routines --default-character-set=utf8mb4 --result-file=%OUT% %DB%
if errorlevel 1 (echo FALHOU o backup) else (echo Backup criado: %OUT%)

@echo off
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -jar target/finance-manager-1.0.0-jar-with-dependencies.jar
pause
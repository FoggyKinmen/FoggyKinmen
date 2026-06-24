@echo off
chcp 65001 >nul
echo 編譯中...
if not exist out mkdir out
dir /s /b src\*.java > _src.txt
javac -encoding UTF-8 -d out @_src.txt
del _src.txt
copy /y client.html out\ >nul
xcopy /y /e /i resources out\resources >nul
echo 啟動 Server...
echo.
rem Usage: run.bat [port] [--silent]
rem 預設 port: 8766 (HTTP + WebSocket 共用同一 port)
cd out
java -cp . jinmen.Main %*

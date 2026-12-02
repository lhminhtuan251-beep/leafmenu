@echo off
rem Can cai JDK 21 (https://adoptium.net) truoc khi chay file nay.
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo BUILD LOI - chup man hinh / copy noi dung o tren gui lai cho minh.
  pause
  exit /b 1
)
echo.
echo Xong! File mod nam trong thu muc build\libs\ (lay file leafmenu-1.0.0.jar, KHONG lay file -sources).
pause

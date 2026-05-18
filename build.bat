@echo off
REM ============================================
REM Spot Service 建置腳本
REM ============================================

echo.
echo ========================================
echo   Spot Service 建置腳本
echo ========================================
echo.

where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [錯誤] 找不到 Maven！
    pause
    exit /b 1
)

echo [1/3] 檢查 Maven 版本...
call mvn -version
echo.

echo [2/3] 清理舊的建置檔案...
call mvn clean
if %ERRORLEVEL% NEQ 0 (
    echo [錯誤] Maven clean 失敗！
    pause
    exit /b 1
)
echo.

echo [3/3] 建置專案並打包 WAR...
call mvn package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo [錯誤] Maven package 失敗！
    pause
    exit /b 1
)
echo.

echo ========================================
echo   建置成功！
echo ========================================
echo.
echo WAR 檔案位置：
echo   target\spot-service.war
echo.
echo 檔案大小：
dir target\spot-service.war | find "spot-service.war"
echo.
echo 下一步：
echo 1. 複製 WAR 到第二個 JBoss：
echo    copy target\spot-service.war %%JBOSS_HOME_2%%\standalone\deployments\
echo 2. 啟動第二個 JBoss（port 8081）：
echo    standalone.bat -Djboss.socket.binding.port-offset=1
echo.
pause

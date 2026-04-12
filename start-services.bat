@echo off
echo Starting AI Cloud Plus Services...
echo.

start "Gateway" cmd /k "cd /d F:\giteeProject\ai-cloud-plus\services\gateway && mvn spring-boot:run"
timeout /t 3 /nobreak >nul

start "RBAC Service" cmd /k "cd /d F:\giteeProject\ai-cloud-plus\services\rbac-service\rbac-service && mvn spring-boot:run"
timeout /t 3 /nobreak >nul

start "Workflow Service" cmd /k "cd /d F:\giteeProject\ai-cloud-plus\services\workflow-service\workflow-service && mvn spring-boot:run"
timeout /t 3 /nobreak >nul

start "WeChat OA Service" cmd /k "cd /d F:\giteeProject\ai-cloud-plus\services\wechat-oa-service\wechat-oa-service && mvn spring-boot:run"

echo.
echo All services are starting in separate windows.
echo Please wait 1-2 minutes for initialization.
pause

@echo off
chcp 65001 >nul
echo ========================================
echo   会议预约管理系统 - 启动脚本
echo ========================================
echo.

echo [1/3] 启动后端服务 (端口 8080)...
start "Backend" cmd /k "mvn spring-boot:run"

echo [2/3] 等待后端启动中...
timeout /t 10 /nobreak > nul

echo [3/3] 启动前端服务...
start "UserFrontend" cmd /k "cd frontend-user && npm run dev"
start "AdminFrontend" cmd /k "cd frontend-admin && npm run dev"

echo.
echo ========================================
echo   启动完成！访问地址：
echo   用户端:    http://localhost:3000
echo   管理后台:  http://localhost:3001
echo   后端 API:  http://localhost:8080
echo ========================================
echo.
pause

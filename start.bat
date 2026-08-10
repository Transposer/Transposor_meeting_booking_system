@echo off
chcp 65001 >nul
echo ========================================
echo   会议预约管理系统 - 本地开发启动脚本
echo   环境要求: Java 17 / Maven / Node.js / MySQL
echo ========================================
echo.

echo [1/3] 启动后端服务 (端口 8080)...
start "Backend" cmd /k "mvn spring-boot:run"

echo [2/3] 等待后端启动...
:wait
timeout /t 2 /nobreak > nul
curl -s -o nul http://localhost:8080/api/health && goto started
goto wait

:started
echo       后端已就绪!

echo [3/3] 启动前端服务...
start "UserFrontend" cmd /k "cd frontend-user && npm run dev"
start "AdminFrontend" cmd /k "cd frontend-admin && npm run dev"

echo.
echo ========================================
echo   启动完成！访问地址：
echo   用户端:    http://localhost:3200
echo   管理后台:  http://localhost:3201
echo   后端 API:  http://localhost:8080
echo ========================================
echo   注: 端口 3000/3001 被 Windows 保留, 故前端使用 3200/3201
echo ========================================
pause

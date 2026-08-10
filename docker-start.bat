@echo off
chcp 65001 >nul
echo ========================================
echo   会议预约管理系统 - Docker 一键启动
echo ========================================
echo.

echo [1/3] 检查 Docker 环境...
docker --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Docker, 请先安装 Docker Desktop
    pause
    exit /b 1
)
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 未运行, 请先启动 Docker Desktop
    pause
    exit /b 1
)
echo        Docker 已就绪

echo [2/3] 构建并启动容器 (首次构建需要数分钟)...
docker compose up -d --build
if errorlevel 1 (
    echo [错误] 启动失败, 请查看上方日志
    pause
    exit /b 1
)

echo [3/3] 等待服务就绪...
timeout /t 15 /nobreak > nul

echo.
echo ========================================
echo   Docker 部署完成！访问地址：
echo   用户端:    http://localhost:3200
echo   管理后台:  http://localhost:3201
echo   后端 API:  http://localhost:8080
echo   数据库:    localhost:3307 (root/123456, 仅容器内)
echo ========================================
echo   停止服务:  运行 docker-stop.bat
echo   查看日志:  docker compose logs -f
echo ========================================
pause
